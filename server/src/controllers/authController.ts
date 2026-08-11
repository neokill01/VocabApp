import { Request, Response } from 'express';
import User from '../models/User';
import { generateToken } from '../utils/jwt';
import { sendCode, verifyCode } from '../services/smsService';
import { AuthRequest } from '../middleware/auth';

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
      password_hash: password, // 传入明密码，hook 会加密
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
export const getProfile = async (req: AuthRequest, res: Response): Promise<void> => {
  try {
    const user = req.user!;
    res.json({ user: user.toJSON() });
  } catch (error) {
    res.status(500).json({ error: '服务器内部错误' });
  }
};

// 发送短信验证码
export const sendSmsCode = async (req: Request, res: Response): Promise<void> => {
  try {
    const { phone } = req.body;

    if (!phone || !/^1[3-9]\d{9}$/.test(phone)) {
      res.status(400).json({ error: '请输入有效的手机号' });
      return;
    }

    const result = await sendCode(phone);

    res.json({
      message: '验证码已发送',
      expiresIn: result.expiresIn,
    });
  } catch (error: unknown) {
    if (error instanceof Error && error.message === '请等待60秒后再重新发送') {
      res.status(429).json({ error: error.message });
      return;
    }
    console.error('发送验证码失败:', error);
    res.status(500).json({ error: '服务器内部错误' });
  }
};

// 手机号 + 验证码登录/注册
export const phoneLogin = async (req: Request, res: Response): Promise<void> => {
  try {
    const { phone, code } = req.body;

    if (!phone || !/^1[3-9]\d{9}$/.test(phone)) {
      res.status(400).json({ error: '请输入有效的手机号' });
      return;
    }

    if (!code || code.length !== 6) {
      res.status(400).json({ error: '请输入6位验证码' });
      return;
    }

    // 校验验证码
    const isValid = await verifyCode(phone, code);
    if (!isValid) {
      res.status(401).json({ error: '验证码无效或已过期' });
      return;
    }

    // 查找或创建用户
    let user = await User.findOne({ where: { phone } });

    if (!user) {
      // 自动注册：生成唯一用户名
      const baseUsername = `user_${phone.slice(-4)}`;
      let username = baseUsername;
      let suffix = 1;
      while (await User.findOne({ where: { username } })) {
        username = `${baseUsername}_${suffix}`;
        suffix++;
      }

      user = await User.create({
        username,
        phone,
        email: null,
        password_hash: '', // 手机号用户无密码，设为空（bcrypt会处理）
      });
    }

    const token = generateToken(user.id);

    res.json({
      message: '登录成功',
      user: user.toJSON(),
      token,
    });
  } catch (error) {
    console.error('手机号登录失败:', error);
    res.status(500).json({ error: '服务器内部错误' });
  }
};
