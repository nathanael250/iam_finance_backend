const express = require('express');
const router = express.Router();
const manualJournalController = require('../controllers/manualJournalController');
const { authenticateToken } = require('../middleware/auth');

// All routes require authentication
router.use(authenticateToken);

// POST /api/manual-journals - Create a new manual journal
router.post('/', manualJournalController.createManualJournal);

// GET /api/manual-journals - Get all manual journals
router.get('/', manualJournalController.getManualJournals);

// GET /api/manual-journals/:id - Get a specific manual journal
router.get('/:id', manualJournalController.getManualJournalById);

// PUT /api/manual-journals/:id - Update a manual journal
router.put('/:id', manualJournalController.updateManualJournal);

// DELETE /api/manual-journals/:id - Delete a manual journal
router.delete('/:id', manualJournalController.deleteManualJournal);

module.exports = router;
