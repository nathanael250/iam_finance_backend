const express = require('express');
const router = express.Router();

// Import controller functions
const {
    getPendingDues
} = require('../controllers/pendingDuesController');

// Import middleware
const { protect } = require('../middleware/auth');

// Test router
router.get('/test', (req, res) => {
    res.json({
        success: true,
        message: 'Pending dues routes working',
        timestamp: new Date().toISOString()
    });
});

// @route   GET /api/pending-dues/:loanId
// @desc    Get pending dues for a specific loan
// @access  Private
router.get('/:loanId', protect, getPendingDues);

module.exports = router;