const ManualJournal = require('../models/ManualJournal');
const ManualJournalEntry = require('../models/ManualJournalEntry');
const ChartOfAccount = require('../models/ChartOfAccount');
const { sequelize } = require('../config/database');
const { Op } = require('sequelize');

const incomeStatementController = {
    // Get Income Statement (Profit & Loss) for a date range
    getIncomeStatement: async (req, res) => {
        try {
            const { from_date, to_date } = req.query;
            
            // Default date range if not provided
            const fromDate = from_date || '2024-01-01';
            const toDate = to_date || new Date().toISOString().split('T')[0];

            // Query to get revenue and expense accounts
            const incomeStatementData = await sequelize.query(`
                SELECT 
                    coa.account_code,
                    coa.account_name,
                    coa.account_type,
                    COALESCE(SUM(mje.debit_amount), 0) as total_debit,
                    COALESCE(SUM(mje.credit_amount), 0) as total_credit,
                    CASE 
                        WHEN coa.account_type IN ('Revenue', 'Income') 
                        THEN COALESCE(SUM(mje.credit_amount), 0) - COALESCE(SUM(mje.debit_amount), 0)
                        WHEN coa.account_type IN ('Expense', 'Cost of Goods Sold', 'Operating Expense') 
                        THEN COALESCE(SUM(mje.debit_amount), 0) - COALESCE(SUM(mje.credit_amount), 0)
                        ELSE 0
                    END as amount
                FROM chart_of_accounts coa
                LEFT JOIN manual_journal_entries mje ON coa.id = mje.account_id
                LEFT JOIN manual_journal mj ON mje.manual_journal_id = mj.id
                WHERE (mj.journal_date BETWEEN '${fromDate}' AND '${toDate}' OR mj.journal_date IS NULL)
                AND coa.account_type IN ('Revenue', 'Income', 'Expense', 'Cost of Goods Sold', 'Operating Expense')
                GROUP BY coa.id, coa.account_code, coa.account_name, coa.account_type
                HAVING total_debit > 0 OR total_credit > 0
                ORDER BY coa.account_type, coa.account_code
            `, {
                type: sequelize.QueryTypes.SELECT
            });

            // Separate revenue and expenses
            const revenue = incomeStatementData.filter(account => 
                ['Revenue', 'Income'].includes(account.account_type)
            );
            
            const expenses = incomeStatementData.filter(account => 
                ['Expense', 'Cost of Goods Sold', 'Operating Expense'].includes(account.account_type)
            );

            // Calculate totals
            const totalRevenue = revenue.reduce((sum, account) => sum + parseFloat(account.amount), 0);
            const totalExpenses = expenses.reduce((sum, account) => sum + parseFloat(account.amount), 0);
            const netOperatingIncome = totalRevenue - totalExpenses;

            // For now, we'll assume no taxes or subsidies unless specified
            const taxExpense = 0;
            const netIncomeAfterTaxes = netOperatingIncome - taxExpense;

            res.status(200).json({
                success: true,
                data: {
                    revenue: revenue,
                    expenses: expenses,
                    totals: {
                        total_revenue: totalRevenue,
                        total_expenses: totalExpenses,
                        net_operating_income: netOperatingIncome,
                        net_income_before_taxes: netOperatingIncome,
                        tax_expense: taxExpense,
                        net_income_after_taxes: netIncomeAfterTaxes
                    },
                    period: {
                        from_date: fromDate,
                        to_date: toDate
                    }
                }
            });

        } catch (error) {
            console.error('Error fetching income statement:', error);
            res.status(500).json({
                success: false,
                message: 'Failed to fetch income statement',
                error: error.message
            });
        }
    },

    // Get comparative income statement (current vs previous period)
    getComparativeIncomeStatement: async (req, res) => {
        try {
            const { from_date, to_date, compare_from_date, compare_to_date } = req.query;
            
            // Default date ranges
            const currentFromDate = from_date || '2024-01-01';
            const currentToDate = to_date || new Date().toISOString().split('T')[0];
            
            // Calculate previous period if not provided
            let previousFromDate = compare_from_date;
            let previousToDate = compare_to_date;
            
            if (!previousFromDate || !previousToDate) {
                const currentStart = new Date(currentFromDate);
                const currentEnd = new Date(currentToDate);
                const periodLength = currentEnd - currentStart;
                
                previousToDate = new Date(currentStart.getTime() - 1).toISOString().split('T')[0];
                previousFromDate = new Date(currentStart.getTime() - periodLength).toISOString().split('T')[0];
            }

            // Get current period data
            const currentPeriodResponse = await incomeStatementController.getIncomeStatementData(currentFromDate, currentToDate);
            
            // Get previous period data
            const previousPeriodResponse = await incomeStatementController.getIncomeStatementData(previousFromDate, previousToDate);

            res.status(200).json({
                success: true,
                data: {
                    current_period: currentPeriodResponse,
                    previous_period: previousPeriodResponse,
                    variance: {
                        revenue_variance: currentPeriodResponse.totals.total_revenue - previousPeriodResponse.totals.total_revenue,
                        expense_variance: currentPeriodResponse.totals.total_expenses - previousPeriodResponse.totals.total_expenses,
                        net_income_variance: currentPeriodResponse.totals.net_income_after_taxes - previousPeriodResponse.totals.net_income_after_taxes
                    }
                }
            });

        } catch (error) {
            console.error('Error fetching comparative income statement:', error);
            res.status(500).json({
                success: false,
                message: 'Failed to fetch comparative income statement',
                error: error.message
            });
        }
    },

    // Helper function to get income statement data for a specific period
    getIncomeStatementData: async (fromDate, toDate) => {
        const incomeStatementData = await sequelize.query(`
            SELECT 
                coa.account_code,
                coa.account_name,
                coa.account_type,
                COALESCE(SUM(mje.debit_amount), 0) as total_debit,
                COALESCE(SUM(mje.credit_amount), 0) as total_credit,
                CASE 
                    WHEN coa.account_type IN ('Revenue', 'Income') 
                    THEN COALESCE(SUM(mje.credit_amount), 0) - COALESCE(SUM(mje.debit_amount), 0)
                    WHEN coa.account_type IN ('Expense', 'Cost of Goods Sold', 'Operating Expense') 
                    THEN COALESCE(SUM(mje.debit_amount), 0) - COALESCE(SUM(mje.credit_amount), 0)
                    ELSE 0
                END as amount
            FROM chart_of_accounts coa
            LEFT JOIN manual_journal_entries mje ON coa.id = mje.account_id
            LEFT JOIN manual_journal mj ON mje.manual_journal_id = mj.id
            WHERE (mj.journal_date BETWEEN '${fromDate}' AND '${toDate}' OR mj.journal_date IS NULL)
            AND coa.account_type IN ('Revenue', 'Income', 'Expense', 'Cost of Goods Sold', 'Operating Expense')
            GROUP BY coa.id, coa.account_code, coa.account_name, coa.account_type
            HAVING total_debit > 0 OR total_credit > 0
            ORDER BY coa.account_type, coa.account_code
        `, {
            type: sequelize.QueryTypes.SELECT
        });

        const revenue = incomeStatementData.filter(account => 
            ['Revenue', 'Income'].includes(account.account_type)
        );
        
        const expenses = incomeStatementData.filter(account => 
            ['Expense', 'Cost of Goods Sold', 'Operating Expense'].includes(account.account_type)
        );

        const totalRevenue = revenue.reduce((sum, account) => sum + parseFloat(account.amount), 0);
        const totalExpenses = expenses.reduce((sum, account) => sum + parseFloat(account.amount), 0);
        const netOperatingIncome = totalRevenue - totalExpenses;
        const taxExpense = 0;
        const netIncomeAfterTaxes = netOperatingIncome - taxExpense;

        return {
            revenue: revenue,
            expenses: expenses,
            totals: {
                total_revenue: totalRevenue,
                total_expenses: totalExpenses,
                net_operating_income: netOperatingIncome,
                net_income_before_taxes: netOperatingIncome,
                tax_expense: taxExpense,
                net_income_after_taxes: netIncomeAfterTaxes
            },
            period: {
                from_date: fromDate,
                to_date: toDate
            }
        };
    }
};

module.exports = incomeStatementController;
