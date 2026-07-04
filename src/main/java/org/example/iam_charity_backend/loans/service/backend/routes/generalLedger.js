const express = require('express');
const router = express.Router();
const generalLedgerController = require('../controllers/generalLedgerController');
const { authenticateToken } = require('../middleware/auth');

// All routes require authentication
router.use(authenticateToken);

// GET /api/general-ledger - Get general ledger summary
router.get('/', generalLedgerController.getGeneralLedgerSummary);

// GET /api/general-ledger/account/:account_id - Get detailed ledger for specific account
router.get('/account/:account_id', generalLedgerController.getAccountLedger);

module.exports = router;
