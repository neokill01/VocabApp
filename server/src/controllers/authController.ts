import { Request, Response } from 'express';
import User from '../models/User';
import { generateToken } from '../utils/jwt';

// 注册
export const register = async (req: Request, res: Response): Promise<void> => {
  try {
    const { username, email, password } = req.body;

    // 参数校验
    if (!username || !email || !password) {
      res.status(400).json({ error: '用户名、邮箱和密码为必填项' });
      return;
    }

    if (password.length < 6) {
      res.status(400).json({ error: '密码长度至少为 6 位' });
      return;
    }

    // 检查用户是否已存在
    const existingUser = await User.findOne({
      where: { email },
    });

    if (existingUser) {
      res.status(409).json({ error: '该邮箱已被注册' });
      return;
    }

    const existingUsername = await User.findOne({
      where: { username },
    });

    if (existingUsername) {
      res.status(409).json({ error: '该用户名已被使用' });
      return;
    }

    // 创建用户（密码会在 hook 中自动加密）
    const user = await User.create({
      username,
      email,
      password_hash: password,  // 传入明密码，hook 会加密
    });

    const token = generateToken(user.id);

    res.status(201).json({
      message: '注册成功',
      user: user.toJSON(),
      token,
    });
  } catch (error) {
    console.error('注册失败:', error);
    res.status(500).json({ error: '服务器内部错误' });
  }
};

// 登录
export const login = async (req: Request, res: Response): Promise<void> => {
  try {
    const { email, password } = req.body;

    if (!email || !password) {
      res.status(400).json({ error: '邮箱和密码为必填项' });
      return;
    }

    // 查找用户
    const user = await User.findOne({ where: { email } });

    if (!user) {
      res.status(401).json({ error: '邮箱或密码错误' });
      return;
    }

    // 验证密码
    const isValid = await user.validatePassword(password);

    if (!isValid) {
      res.status(401).json({ error: '邮箱或密码错误' });
      return;
    }

    const token = generateToken(user.id);

    res.json({
      message: '登录成功',
      user: user.toJSON(),
      token,
    });
  } catch (error) {
    console.error('登录失败:', error);
    res.status(500).json({ error: '服务器内部错误' });
  }
};

// 获取当前用户信息
export const getProfile = async (req: Request, res: Response): Promise<void> => {
  try {
    const user = (req as any).user;
    res.json({ user: user.toJSON() });
  } catch (error) {
    res.status(500).json({ error: '服务器内部错误' });
  }
};
