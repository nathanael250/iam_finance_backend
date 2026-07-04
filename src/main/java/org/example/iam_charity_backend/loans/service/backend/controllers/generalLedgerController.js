const ManualJournal = require('../models/ManualJournal');
const ManualJournalEntry = require('../models/ManualJournalEntry');
const ChartOfAccount = require('../models/ChartOfAccount');
const { sequelize } = require('../config/database');
const { Op } = require('sequelize');

const generalLedgerController = {
    // Get general ledger summary for all accounts
    getGeneralLedgerSummary: async (req, res) => {
        try {
            const { from_date, to_date, account_id } = req.query;
            
            let whereClause = {};
            
            // Add date filter if provided
            if (from_date && to_date) {
                whereClause.journal_date = {
                    [Op.between]: [from_date, to_date]
                };
            }

            // Build the query to get general ledger data
            const generalLedgerData = await sequelize.query(`
                SELECT 
                    coa.account_code as code,
                    coa.account_name as account,
                    COALESCE(SUM(mje.debit_amount), 0) as total_debit,
                    COALESCE(SUM(mje.credit_amount), 0) as total_credit,
                    COALESCE(SUM(mje.debit_amount), 0) - COALESCE(SUM(mje.credit_amount), 0) as balance
                FROM chart_of_accounts coa
                LEFT JOIN manual_journal_entries mje ON coa.id = mje.account_id
                LEFT JOIN manual_journal mj ON mje.manual_journal_id = mj.id
                ${from_date && to_date ? 
                    `WHERE mj.journal_date BETWEEN '${from_date}' AND '${to_date}'` : 
                    ''
                }
                GROUP BY coa.id, coa.account_code, coa.account_name
                HAVING total_debit > 0 OR total_credit > 0
                ORDER BY coa.account_code
            `, {
                type: sequelize.QueryTypes.SELECT
            });

            res.status(200).json({
                success: true,
                data: generalLedgerData
            });

        } catch (error) {
            console.error('Error fetching general ledger summary:', error);
            res.status(500).json({
                success: false,
                message: 'Failed to fetch general ledger summary',
                error: error.message
            });
        }
    },

    // Get detailed general ledger for a specific account
    getAccountLedger: async (req, res) => {
        try {
            const { account_id } = req.params;
            const { from_date, to_date } = req.query;

            let whereClause = {
                account_id: account_id
            };

            // Add date filter if provided
            if (from_date && to_date) {
                whereClause['$journal.journal_date$'] = {
                    [Op.between]: [from_date, to_date]
                };
            }

            const accountEntries = await ManualJournalEntry.findAll({
                where: whereClause,
                include: [
                    {
                        model: ManualJournal,
                        as: 'journal',
                        attributes: ['id', 'journal_date', 'reference', 'description']
                    },
                    {
                        model: ChartOfAccount,
                        as: 'account',
                        attributes: ['account_code', 'account_name']
                    }
                ],
                order: [
                    [{ model: ManualJournal, as: 'journal' }, 'journal_date', 'ASC']
                ]
            });

            // Calculate running balance
            let runningBalance = 0;
            const entriesWithBalance = accountEntries.map(entry => {
                const debit = parseFloat(entry.debit_amount) || 0;
                const credit = parseFloat(entry.credit_amount) || 0;
                runningBalance += (debit - credit);
                
                return {
                    ...entry.toJSON(),
                    running_balance: runningBalance
                };
            });

            res.status(200).json({
                success: true,
                data: entriesWithBalance
            });

        } catch (error) {
            console.error('Error fetching account ledger:', error);
            res.status(500).json({
                success: false,
                message: 'Failed to fetch account ledger',
                error: error.message
            });
        }
    }
};

module.exports = generalLedgerController;
