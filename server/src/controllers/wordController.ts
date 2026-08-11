import { Request, Response } from 'express';
import { Op, WhereOptions } from 'sequelize';
import Word from '../models/Word';
import UserWord from '../models/UserWord';
import { AuthRequest } from '../middleware/auth';

interface WordAttributes {
  id?: number;
  word?: string;
  category?: string;
  difficulty?: number;
}

interface DailyWordItem {
  user_word: {
    status: string;
    ease_factor?: number;
    interval_days?: number;
    review_count?: number;
  };
  [key: string]: unknown;
}

// 获取单词列表（分页、筛选）
export const getWords = async (req: Request, res: Response): Promise<void> => {
  try {
    const { page = 1, limit = 20, category, difficulty, search } = req.query;
    const offset = (Number(page) - 1) * Number(limit);

    const where: WhereOptions<WordAttributes> = {};

    if (category) where.category = category as string;
    if (difficulty) where.difficulty = Number(difficulty);
    if (search) where.word = { [Op.like]: `%${search}%` };

    const { count, rows } = await Word.findAndCountAll({
      where,
      limit: Number(limit),
      offset,
      order: [['id', 'ASC']],
    });

    res.json({
      words: rows,
      pagination: {
        total: count,
        page: Number(page),
        limit: Number(limit),
        totalPages: Math.ceil(count / Number(limit)),
      },
    });
  } catch (error) {
    console.error('获取单词列表失败:', error);
    res.status(500).json({ error: '服务器内部错误' });
  }
};

// 获取单词详情
export const getWordById = async (req: Request, res: Response): Promise<void> => {
  try {
    const { id } = req.params;
    const word = await Word.findByPk(id);

    if (!word) {
      res.status(404).json({ error: '单词不存在' });
      return;
    }

    res.json({ word });
  } catch (error) {
    res.status(500).json({ error: '服务器内部错误' });
  }
};

// 获取今日待学/待复习单词
export const getDailyWords = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const user = req.user!;
    const { limit = 20, type = 'all' } = req.query;
    const now = new Date();

    let words: DailyWordItem[] = [];

    // 获取待复习单词（到期的）
    if (type === 'review' || type === 'all') {
      const reviewWords = await UserWord.findAll({
        where: {
          user_id: user.id,
          next_review_at: { [Op.lte]: now },
          status: { [Op.in]: ['learning', 'review'] },
        },
        include: [Word],
        limit: Number(limit),
        order: [['next_review_at', 'ASC']],
      });
      words = [
        ...words,
        ...reviewWords.map((uw) => ({
          ...(uw as unknown as { Word: Word }).toJSON(),
          user_word: {
            status: uw.status,
            ease_factor: uw.ease_factor,
            interval_days: uw.interval_days,
            review_count: uw.review_count,
          },
        })),
      ];
    }

    // 获取新单词（用户还没学过的）
    if (type === 'new' || type === 'all') {
      const learnedWordIds = await UserWord.findAll({
        where: { user_id: user.id },
        attributes: ['word_id'],
      });
      const ids = learnedWordIds.map((uw) => uw.word_id);

      const newWords = await Word.findAll({
        where: ids.length > 0 ? { id: { [Op.notIn]: ids } } : {},
        limit: Number(limit) - words.length,
        order: [
          ['difficulty', 'ASC'],
          ['id', 'ASC'],
        ],
      });

      words = [
        ...words,
        ...newWords.map((w) => ({
          ...w.toJSON(),
          user_word: { status: 'new' },
        })),
      ];
    }

    res.json({ words, total: words.length });
  } catch (error) {
    console.error('获取每日单词失败:', error);
    res.status(500).json({ error: '服务器内部错误' });
  }
};
