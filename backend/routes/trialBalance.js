const express = require('express');
const router = express.Router();
const trialBalanceController = require('../controllers/trialBalanceController');
const { authenticateToken } = require('../middleware/auth');

// All routes require authentication
router.use(authenticateToken);

// GET /api/trial-balance - Get trial balance as of specific date
router.get('/', trialBalanceController.getTrialBalance);

// GET /api/trial-balance/detailed - Get detailed trial balance with account types
router.get('/detailed', trialBalanceController.getDetailedTrialBalance);

module.exports = router;
