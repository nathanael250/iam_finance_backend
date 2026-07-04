// Fetch all account groups
const getAccountGroups = async (req, res) => {
    try {
        const [groups] = await sequelize.query('SELECT * FROM account_groups');
        res.status(200).json({ success: true, data: groups });
    } catch (error) {
        console.error('Error fetching account groups:', error);
        res.status(500).json({ success: false, message: 'Failed to fetch account groups', error: error.message });
    }
};

// Fetch all account types
const getAccountTypes = async (req, res) => {
    try {
        const [types] = await sequelize.query('SELECT * FROM account_types');
        res.status(200).json({ success: true, data: types });
    } catch (error) {
        console.error('Error fetching account types:', error);
        res.status(500).json({ success: false, message: 'Failed to fetch account types', error: error.message });
    }
};

// Fetch all cash flow types
const getCashFlowTypes = async (req, res) => {
    try {
        const [types] = await sequelize.query('SELECT * FROM cash_flow_types');
        res.status(200).json({ success: true, data: types });
    } catch (error) {
        console.error('Error fetching cash flow types:', error);
        res.status(500).json({ success: false, message: 'Failed to fetch cash flow types', error: error.message });
    }
};
const { sequelize } = require('../config/database');



const ChartOfAccount = require('../models/ChartOfAccount');

const getChartOfAccount = async (req, res) => {
    try {
        const { group_id } = req.query;
        let whereClause = '';
        if (group_id) {
            whereClause = `WHERE at.group_id = ${parseInt(group_id, 10)}`;
        }
        const [accounts] = await sequelize.query(`
            SELECT coa.id, coa.account_code, coa.account_name, coa.account_type, at.name AS account_type_name,
                   coa.bring_forward, coa.is_locked, coa.parent_id, coa.created_at,
                   at.group_id, ag.name AS account_group_name,
                   coa.cash_flow_type_id, cft.name AS cash_flow_type_name
            FROM chart_of_accounts coa
            LEFT JOIN account_types at ON coa.account_type = at.id
            LEFT JOIN account_groups ag ON at.group_id = ag.id
            LEFT JOIN cash_flow_types cft ON coa.cash_flow_type_id = cft.id
            ${whereClause}
            ORDER BY coa.account_code ASC
        `);
        res.status(200).json({ success: true, data: accounts });
    } catch (error) {
        console.error('Error fetching chart of accounts:', error);
        res.status(500).json({ success: false, message: 'Failed to fetch chart of accounts', error: error.message });
    }
}
const createChartOfAccount = async (req, res) => {
    try {
        const {
            account_code,
            account_name,
            account_type, // should be the account_type id
            account_group_id, // should be the group id
            cash_flow_type_id, // should be the cash flow type id
            bring_forward,
            is_locked,
            parent_id
        } = req.body;

        // Basic validation (add more as needed)
        if (!account_code || !account_name || !account_group_id) {
            return res.status(400).json({ success: false, message: 'account_code, account_name, and account_group_id are required.' });
        }

        const newAccount = await ChartOfAccount.create({
            account_code,
            account_name,
            account_type,
            account_group_id,
            cash_flow_type_id,
            bring_forward,
            is_locked,
            parent_id
        });
        res.status(201).json({ success: true, data: newAccount });
    } catch (error) {
        console.error('Error creating chart of account:', error);
        res.status(500).json({ success: false, message: 'Failed to create chart of account', error: error.message });
    }
}

module.exports = {
    getChartOfAccount,
    createChartOfAccount,
    getAccountGroups,
    getAccountTypes,
    getCashFlowTypes
};