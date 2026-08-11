import { Request, Response } from 'express';
import { Op, fn, col, literal } from 'sequelize';
import User from '../models/User';
import StudyRecord from '../models/StudyRecord';
import UserWord from '../models/UserWord';
import Word from '../models/Word';
import sequelize from '../config/database';

// 学习汇总
export const getSummary = async (req: Request, res: Response): Promise<void> => {
  try {
    const user = (req as any).user as User;

    const totalWords = await Word.count();

    const mastered = await UserWord.count({
      where: { user_id: user.id, status: 'mastered' },
    });

    const totalReviews =
      (await UserWord.sum('review_count', {
        where: { user_id: user.id },
      })) || 0;

    const totalCorrect =
      (await UserWord.sum('correct_count', {
        where: { user_id: user.id },
      })) || 0;

    const totalStudyDays = await StudyRecord.count({
      where: { user_id: user.id },
    });

    const totalStudySeconds =
      (await StudyRecord.sum('study_seconds', {
        where: { user_id: user.id },
      })) || 0;

    res.json({
      total_words: totalWords,
      mastered,
      mastery_rate: totalWords > 0 ? Math.round((mastered / totalWords) * 100) : 0,
      total_reviews: totalReviews,
      accuracy: totalReviews > 0 ? Math.round((totalCorrect / totalReviews) * 100) : 0,
      study_days: totalStudyDays,
      study_hours: Math.round((totalStudySeconds / 3600) * 10) / 10,
    });
  } catch (error) {
    console.error('获取统计失败:', error);
    res.status(500).json({ error: '服务器内部错误' });
  }
};

// 近 7 天学习趋势
export const getWeeklyStats = async (req: Request, res: Response): Promise<void> => {
  try {
    const user = (req as any).user as User;

    const sevenDaysAgo = new Date();
    sevenDaysAgo.setDate(sevenDaysAgo.getDate() - 6);
    const startDate = sevenDaysAgo.toISOString().split('T')[0];

    const records = await StudyRecord.findAll({
      where: {
        user_id: user.id,
        study_date: { [Op.gte]: startDate },
      },
      order: [['study_date', 'ASC']],
      raw: true,
    });

    // 填充缺失日期
    const result: any[] = [];
    for (let i = 6; i >= 0; i--) {
      const date = new Date();
      date.setDate(date.getDate() - i);
      const dateStr = date.toISOString().split('T')[0];
      const record = (records as any[]).find((r: any) => r.study_date === dateStr);

      result.push({
        date: dateStr,
        new_words: record?.new_words || 0,
        reviewed_words: record?.reviewed_words || 0,
        correct_rate: record?.correct_rate || 0,
        study_seconds: record?.study_seconds || 0,
      });
    }

    res.json({ weekly: result });
  } catch (error) {
    res.status(500).json({ error: '服务器内部错误' });
  }
};

// 连续学习天数
export const getStreak = async (req: Request, res: Response): Promise<void> => {
  try {
    const user = (req as any).user as User;

    const records = await StudyRecord.findAll({
      where: { user_id: user.id },
      attributes: ['study_date'],
      order: [['study_date', 'DESC']],
      raw: true,
    });

    if (records.length === 0) {
      res.json({ streak: 0, max_streak: 0 });
      return;
    }

    let streak = 0;
    let maxStreak = 0;
    let currentStreak = 0;
    const expectedDate = new Date();

    // 检查今天是否已学习
    const today = expectedDate.toISOString().split('T')[0];
    const todayRecord = (records as any[]).find((r: any) => r.study_date === today);

    if (!todayRecord) {
      // 如果今天还没学习，从昨天开始算
      expectedDate.setDate(expectedDate.getDate() - 1);
    }

    for (const record of records) {
      const expected = expectedDate.toISOString().split('T')[0];
      if ((record as any).study_date === expected) {
        currentStreak++;
        streak = currentStreak;
        expectedDate.setDate(expectedDate.getDate() - 1);
      } else {
        maxStreak = Math.max(maxStreak, currentStreak);
        currentStreak = 0;
        break;
      }
    }

    maxStreak = Math.max(maxStreak, currentStreak);

    res.json({ streak, max_streak: maxStreak });
  } catch (error) {
    res.status(500).json({ error: '服务器内部错误' });
  }
};
