const ManualJournal = require('../models/ManualJournal');
const ManualJournalEntry = require('../models/ManualJournalEntry');
const ChartOfAccount = require('../models/ChartOfAccount');
const { sequelize } = require('../config/database');
const { Op } = require('sequelize');

const trialBalanceController = {
    // Get trial balance for a specific date
    getTrialBalance: async (req, res) => {
        try {
            const { as_of_date } = req.query;
            
            // Default to current date if not provided
            const asOfDate = as_of_date || new Date().toISOString().split('T')[0];

            // Build the query to get trial balance data
            const trialBalanceData = await sequelize.query(`
                SELECT 
                    coa.account_code,
                    coa.account_name,
                    COALESCE(SUM(mje.debit_amount), 0) as total_debit,
                    COALESCE(SUM(mje.credit_amount), 0) as total_credit,
                    CASE 
                        WHEN COALESCE(SUM(mje.debit_amount), 0) - COALESCE(SUM(mje.credit_amount), 0) > 0 
                        THEN COALESCE(SUM(mje.debit_amount), 0) - COALESCE(SUM(mje.credit_amount), 0)
                        ELSE 0 
                    END as debit_balance,
                    CASE 
                        WHEN COALESCE(SUM(mje.credit_amount), 0) - COALESCE(SUM(mje.debit_amount), 0) > 0 
                        THEN COALESCE(SUM(mje.credit_amount), 0) - COALESCE(SUM(mje.debit_amount), 0)
                        ELSE 0 
                    END as credit_balance
                FROM chart_of_accounts coa
                LEFT JOIN manual_journal_entries mje ON coa.id = mje.account_id
                LEFT JOIN manual_journal mj ON mje.manual_journal_id = mj.id
                WHERE mj.journal_date <= '${asOfDate}' OR mj.journal_date IS NULL
                GROUP BY coa.id, coa.account_code, coa.account_name
                HAVING total_debit > 0 OR total_credit > 0
                ORDER BY coa.account_code
            `, {
                type: sequelize.QueryTypes.SELECT
            });

            // Calculate totals
            const totalDebits = trialBalanceData.reduce((sum, account) => sum + parseFloat(account.debit_balance), 0);
            const totalCredits = trialBalanceData.reduce((sum, account) => sum + parseFloat(account.credit_balance), 0);

            res.status(200).json({
                success: true,
                data: {
                    accounts: trialBalanceData,
                    totals: {
                        total_debits: totalDebits,
                        total_credits: totalCredits,
                        is_balanced: Math.abs(totalDebits - totalCredits) < 0.01
                    },
                    as_of_date: asOfDate
                }
            });

        } catch (error) {
            console.error('Error fetching trial balance:', error);
            res.status(500).json({
                success: false,
                message: 'Failed to fetch trial balance',
                error: error.message
            });
        }
    },

    // Get detailed trial balance with account types
    getDetailedTrialBalance: async (req, res) => {
        try {
            const { as_of_date } = req.query;
            const asOfDate = as_of_date || new Date().toISOString().split('T')[0];

            // Query with account type information (if available)
            const detailedTrialBalance = await sequelize.query(`
                SELECT 
                    coa.account_code,
                    coa.account_name,
                    coa.account_type,
                    COALESCE(SUM(mje.debit_amount), 0) as total_debit,
                    COALESCE(SUM(mje.credit_amount), 0) as total_credit,
                    CASE 
                        WHEN COALESCE(SUM(mje.debit_amount), 0) - COALESCE(SUM(mje.credit_amount), 0) > 0 
                        THEN COALESCE(SUM(mje.debit_amount), 0) - COALESCE(SUM(mje.credit_amount), 0)
                        ELSE 0 
                    END as debit_balance,
                    CASE 
                        WHEN COALESCE(SUM(mje.credit_amount), 0) - COALESCE(SUM(mje.debit_amount), 0) > 0 
                        THEN COALESCE(SUM(mje.credit_amount), 0) - COALESCE(SUM(mje.debit_amount), 0)
                        ELSE 0 
                    END as credit_balance
                FROM chart_of_accounts coa
                LEFT JOIN manual_journal_entries mje ON coa.id = mje.account_id
                LEFT JOIN manual_journal mj ON mje.manual_journal_id = mj.id
                WHERE mj.journal_date <= '${asOfDate}' OR mj.journal_date IS NULL
                GROUP BY coa.id, coa.account_code, coa.account_name, coa.account_type
                HAVING total_debit > 0 OR total_credit > 0
                ORDER BY coa.account_code
            `, {
                type: sequelize.QueryTypes.SELECT
            });

            // Group by account type
            const groupedByType = detailedTrialBalance.reduce((acc, account) => {
                const type = account.account_type || 'Unclassified';
                if (!acc[type]) {
                    acc[type] = [];
                }
                acc[type].push(account);
                return acc;
            }, {});

            // Calculate totals
            const totalDebits = detailedTrialBalance.reduce((sum, account) => sum + parseFloat(account.debit_balance), 0);
            const totalCredits = detailedTrialBalance.reduce((sum, account) => sum + parseFloat(account.credit_balance), 0);

            res.status(200).json({
                success: true,
                data: {
                    accounts: detailedTrialBalance,
                    grouped_accounts: groupedByType,
                    totals: {
                        total_debits: totalDebits,
                        total_credits: totalCredits,
                        is_balanced: Math.abs(totalDebits - totalCredits) < 0.01
                    },
                    as_of_date: asOfDate
                }
            });

        } catch (error) {
            console.error('Error fetching detailed trial balance:', error);
            res.status(500).json({
                success: false,
                message: 'Failed to fetch detailed trial balance',
                error: error.message
            });
        }
    }
};

module.exports = trialBalanceController;
