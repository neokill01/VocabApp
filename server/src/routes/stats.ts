import { Router } from 'express';
import { getSummary, getWeeklyStats, getStreak } from '../controllers/statsController';
import { authenticate } from '../middleware/auth';

const router = Router();

router.get('/summary', authenticate, getSummary);
router.get('/weekly', authenticate, getWeeklyStats);
router.get('/streak', authenticate, getStreak);

export default router;
