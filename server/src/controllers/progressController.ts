import { Request, Response } from 'express';
import { Op } from 'sequelize';
import UserWord from '../models/UserWord';
import Word from '../models/Word';
import StudyRecord from '../models/StudyRecord';
import User from '../models/User';
import sequelize from '../config/database';

// SM-2 间隔重复算法
function calculateNextReview(
  quality: number, // 0-5 用户评价
  easeFactor: number,
  interval: number,
  reviewCount: number
): { newEaseFactor: number; newInterval: number; newStatus: string } {
  let newEaseFactor = easeFactor;
  let newInterval = interval;
  let newStatus = 'learning';

  if (quality < 3) {
    // 答错了，重置间隔
    newInterval = 1;
    newStatus = 'learning';
  } else {
    // 答对了，增加间隔
    if (reviewCount === 0) {
      newInterval = 1;
    } else if (reviewCount === 1) {
      newInterval = 3;
    } else if (reviewCount === 2) {
      newInterval = 7;
    } else {
      newInterval = Math.round(interval * easeFactor);
    }

    // 更新难度因子
    newEaseFactor = Math.max(
      1.3,
      easeFactor + 0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02)
    );

    // 判断是否已掌握
    if (newInterval >= 30) {
      newStatus = 'mastered';
    } else {
      newStatus = 'review';
    }
  }

  return { newEaseFactor, newInterval, newStatus };
}

// 提交复习结果
export const submitReview = async (req: Request, res: Response): Promise<void> => {
  const t = await sequelize.transaction();

  try {
    const user = (req as any).user as User;
    const { word_id, quality } = req.body; // quality: 0-5

    if (quality === undefined || quality < 0 || quality > 5) {
      res.status(400).json({ error: 'quality 必须在 0-5 之间' });
      return;
    }

    // 查找或创建用户单词记录
    let userWord = await UserWord.findOne({
      where: { user_id: user.id, word_id },
      transaction: t,
    });

    if (!userWord) {
      userWord = await UserWord.create(
        {
          user_id: user.id,
          word_id,
          status: 'learning',
          ease_factor: 2.5,
          interval_days: 0,
          review_count: 0,
          correct_count: 0,
        },
        { transaction: t }
      );
    }

    // 计算下次复习时间
    const { newEaseFactor, newInterval, newStatus } = calculateNextReview(
      quality,
      userWord.ease_factor,
      userWord.interval_days,
      userWord.review_count
    );

    const nextReviewAt = new Date();
    nextReviewAt.setDate(nextReviewAt.getDate() + newInterval);

    // 更新用户单词记录
    await userWord.update(
      {
        status: newStatus,
        ease_factor: newEaseFactor,
        interval_days: newInterval,
        next_review_at: nextReviewAt,
        review_count: userWord.review_count + 1,
        correct_count: quality >= 3 ? userWord.correct_count + 1 : userWord.correct_count,
        last_reviewed_at: new Date(),
      },
      { transaction: t }
    );

    // 更新今日学习记录
    const today = new Date().toISOString().split('T')[0];
    const [studyRecord] = await StudyRecord.findOrCreate({
      where: { user_id: user.id, study_date: today },
      defaults: {
        user_id: user.id,
        study_date: today,
        new_words: 0,
        reviewed_words: 0,
        study_seconds: 0,
      },
      transaction: t,
    });

    const isCorrect = quality >= 3;
    const prevRate = studyRecord.getDataValue('correct_rate');
    const prevReviewed = studyRecord.getDataValue('reviewed_words') ?? 0;
    const prevCorrectCount = prevRate != null
      ? Math.round(prevRate * prevReviewed)
      : 0;
    const newCorrectCount = prevCorrectCount + (isCorrect ? 1 : 0);
    const newReviewedWords = prevReviewed + 1;
    await studyRecord.update(
      {
        reviewed_words: newReviewedWords,
        correct_rate: newCorrectCount / newReviewedWords,
      },
      { transaction: t }
    );

    await t.commit();

    res.json({
      message: '复习结果已提交',
      user_word: {
        status: newStatus,
        ease_factor: newEaseFactor,
        interval_days: newInterval,
        next_review_at: nextReviewAt,
        review_count: userWord.review_count + 1,
      },
    });
  } catch (error) {
    await t.rollback();
    console.error('提交复习结果失败:', error);
    res.status(500).json({ error: '服务器内部错误' });
  }
};

// 获取用户整体进度
export const getStatus = async (req: Request, res: Response): Promise<void> => {
  try {
    const user = (req as any).user as User;

    const totalWords = await Word.count();

    const statusCounts = await UserWord.findAll({
      where: { user_id: user.id },
      attributes: [
        'status',
        [sequelize.fn('COUNT', sequelize.col('id')), 'count'],
      ],
      group: ['status'],
      raw: true,
    });

    const statusMap: Record<string, number> = {
      new: 0,
      learning: 0,
      review: 0,
      mastered: 0,
    };

    (statusCounts as any[]).forEach((item: any) => {
      statusMap[item.status] = parseInt(item.count);
    });

    const learned = statusMap.learning + statusMap.review + statusMap.mastered;

    res.json({
      total_words: totalWords,
      learned,
      mastered: statusMap.mastered,
      learning: statusMap.learning,
      review: statusMap.review,
      new: totalWords - learned,
      progress: totalWords > 0 ? Math.round((statusMap.mastered / totalWords) * 100) : 0,
    });
  } catch (error) {
    console.error('获取进度失败:', error);
    res.status(500).json({ error: '服务器内部错误' });
  }
};

// 获取今日学习情况
export const getTodayProgress = async (req: Request, res: Response): Promise<void> => {
  try {
    const user = (req as any).user as User;
    const today = new Date().toISOString().split('T')[0];

    const record = await StudyRecord.findOne({
      where: { user_id: user.id, study_date: today },
    });

    // 今日待复习数量
    const pendingReview = await UserWord.count({
      where: {
        user_id: user.id,
        next_review_at: { [Op.lte]: new Date() },
        status: { [Op.in]: ['learning', 'review'] },
      },
    });

    res.json({
      today: record || {
        new_words: 0,
        reviewed_words: 0,
        correct_rate: null,
        study_seconds: 0,
      },
      pending_review: pendingReview,
    });
  } catch (error) {
    res.status(500).json({ error: '服务器内部错误' });
  }
};
