import { Router } from 'express';
import { submitReview, getStatus, getTodayProgress } from '../controllers/progressController';
import { authenticate } from '../middleware/auth';

const router = Router();

router.post('/review', authenticate, submitReview);
router.get('/status', authenticate, getStatus);
router.get('/today', authenticate, getTodayProgress);

export default router;
