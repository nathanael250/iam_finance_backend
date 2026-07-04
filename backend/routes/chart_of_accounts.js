const express = require('express');
const router = express.Router();
const { 
    getChartOfAccount, 
    createChartOfAccount, 
    getAccountGroups, 
    getAccountTypes, 
    getCashFlowTypes 
} = require('../controllers/chartOfAccountController');

// GET all chart of accounts
router.get('/', getChartOfAccount);
// POST create chart of account
router.post('/create_chart_of_account', createChartOfAccount);
// GET all account groups
router.get('/groups', getAccountGroups);
// GET all account types
router.get('/types', getAccountTypes);
// GET all cash flow types
router.get('/cashflow-types', getCashFlowTypes);

module.exports = router;
