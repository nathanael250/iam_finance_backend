const { sequelize } = require('../config/database');


// @desc    Create a client account
// @route   POST /api/client_accounts
// @access  Private
const createAccount = async (req, res) => {
    try {
        // Accept client_id from body or URL param
        const client_id = req.body.client_id || req.params.id;
        const { account_number, amount_balance } = req.body;
        if (!client_id || !account_number) {
            return res.status(400).json({ success: false, message: 'client_id and account_number are required.' });
        }
        // Check if account already exists for this client
        const [existing] = await sequelize.query(
            'SELECT * FROM client_accounts WHERE client_id = ? LIMIT 1',
            { replacements: [client_id] }
        );
        if (existing && existing.length > 0) {
            return res.status(400).json({ success: false, message: 'Account already exists for this client.' });
        }
        // Create account
        await sequelize.query(
            'INSERT INTO client_accounts (client_id, account_number, amount_balance, created_at, updated_at) VALUES (?, ?, ?, NOW(), NOW())',
            { replacements: [client_id, account_number, amount_balance || 0] }
        );
        // Fetch the created account
        const [accounts] = await sequelize.query(
            'SELECT * FROM client_accounts WHERE client_id = ? LIMIT 1',
            { replacements: [client_id] }
        );
        return res.status(201).json({ success: true, message: 'Account created successfully.', data: { account: accounts[0] } });
    } catch (error) {
        console.error('Error creating client account:', error);
        return res.status(500).json({ success: false, message: 'Failed to create account', error: error.message });
    }
}

// @desc    Get account by client_id
// @route   GET /api/client_accounts/:clientId
// @access  Private
const getAccountByClient = async (req, res) => {
    try {
        const client_id = req.params.clientId || req.query.client_id;
        if (!client_id) {
            return res.status(400).json({ success: false, message: 'client_id is required.' });
        }
        const [accounts] = await sequelize.query(
            'SELECT * FROM client_accounts WHERE client_id = ? LIMIT 1',
            { replacements: [client_id] }
        );
        if (!accounts || accounts.length === 0) {
            return res.status(404).json({ success: false, message: 'Account not found for this client.' });
        }
        return res.json({ success: true, data: { account: accounts[0] } });
    } catch (error) {
        console.error('Error fetching client account:', error);
        return res.status(500).json({ success: false, message: 'Failed to fetch account', error: error.message });
    }
}

// @desc    Get all client accounts
// @route   GET /api/client_accounts
// @access  Private
const getAllAccounts = async (req, res) => {
    try {
        const [accounts] = await sequelize.query('SELECT * FROM client_accounts');
        return res.json({ success: true, data: { accounts } });
    } catch (error) {
        console.error('Error fetching all client accounts:', error);
        return res.status(500).json({ success: false, message: 'Failed to fetch accounts', error: error.message });
    }
};

module.exports = {
    createAccount,
    getAccountByClient,
    getAllAccounts
};
