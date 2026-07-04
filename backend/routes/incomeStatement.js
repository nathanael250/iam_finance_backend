const express = require('express');
const router = express.Router();
const incomeStatementController = require('../controllers/incomeStatementController');
const { authenticateToken } = require('../middleware/auth');

// All routes require authentication
router.use(authenticateToken);

// GET /api/income-statement - Get income statement for date range
router.get('/', incomeStatementController.getIncomeStatement);

// GET /api/income-statement/comparative - Get comparative income statement
router.get('/comparative', incomeStatementController.getComparativeIncomeStatement);

module.exports = router;
