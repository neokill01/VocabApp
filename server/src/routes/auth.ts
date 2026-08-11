import { Router } from 'express';
import {
  register,
  login,
  getProfile,
  sendSmsCode,
  phoneLogin,
} from '../controllers/authController';
import { authenticate } from '../middleware/auth';

const router = Router();

router.post('/register', register);
router.post('/login', login);
router.post('/send-code', sendSmsCode);
router.post('/phone-login', phoneLogin);
router.get('/profile', authenticate, getProfile);

export default router;
