import VerificationCode from '../models/VerificationCode';
import { Op } from 'sequelize';

const CODE_LENGTH = 6;
const CODE_EXPIRE_MINUTES = 5;
const RESEND_COOLDOWN_SECONDS = 60;

/**
 * 生成6位随机验证码
 */
function generateCode(): string {
  let code = '';
  for (let i = 0; i < CODE_LENGTH; i++) {
    code += Math.floor(Math.random() * 10).toString();
  }
  return code;
}

/**
 * 检查是否在发送冷却期内（60秒）
 */
async function checkCooldown(phone: string): Promise<boolean> {
  const cooldownTime = new Date(Date.now() - RESEND_COOLDOWN_SECONDS * 1000);
  const recentCode = await VerificationCode.findOne({
    where: {
      phone,
      created_at: { [Op.gt]: cooldownTime },
    },
    order: [['created_at', 'DESC']],
  });
  return recentCode !== null;
}

/**
 * 发送验证码（开发模式：打印到控制台）
 * TODO: 生产环境替换为真实 SMS 服务商（阿里云 SMS / Twilio 等）
 */
export async function sendCode(phone: string): Promise<{ code: string; expiresIn: number }> {
  // 检查60秒冷却
  const inCooldown = await checkCooldown(phone);
  if (inCooldown) {
    throw new Error('请等待60秒后再重新发送');
  }

  const code = generateCode();
  const expiresAt = new Date(Date.now() + CODE_EXPIRE_MINUTES * 60 * 1000);

  // 存储验证码
  await VerificationCode.create({
    phone,
    code,
    expires_at: expiresAt,
  });

  // ===== 开发模式：打印到控制台 =====
  console.log('========================================');
  console.log(`📱 短信验证码 [开发模式]`);
  console.log(`手机号: ${phone}`);
  console.log(`验证码: ${code}`);
  console.log(`有效期: ${CODE_EXPIRE_MINUTES} 分钟`);
  console.log('========================================');

  // TODO: 生产环境接入真实 SMS 服务
  // if (process.env.SMS_PROVIDER === 'aliyun') {
  //   await sendAliyunSMS(phone, code);
  // } else if (process.env.SMS_PROVIDER === 'twilio') {
  //   await sendTwilioSMS(phone, code);
  // }

  return { code, expiresIn: CODE_EXPIRE_MINUTES * 60 };
}

/**
 * 校验验证码
 */
export async function verifyCode(phone: string, code: string): Promise<boolean> {
  const record = await VerificationCode.findOne({
    where: {
      phone,
      code,
      used: false,
      expires_at: { [Op.gt]: new Date() },
    },
    order: [['created_at', 'DESC']],
  });

  if (!record) {
    return false;
  }

  // 标记为已用
  await record.update({ used: true });
  return true;
}
