import { Router } from 'express';
import { getWords, getWordById, getDailyWords } from '../controllers/wordController';
import { authenticate } from '../middleware/auth';

const router = Router();

router.get('/', authenticate, getWords);
router.get('/daily', authenticate, getDailyWords);
router.get('/:id', authenticate, getWordById);

export default router;
