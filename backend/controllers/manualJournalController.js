const ManualJournal = require('../models/ManualJournal');
const ManualJournalEntry = require('../models/ManualJournalEntry');
const ChartOfAccount = require('../models/ChartOfAccount');
const { sequelize } = require('../config/database');

// Set up associations
ManualJournal.hasMany(ManualJournalEntry, { 
    foreignKey: 'manual_journal_id', 
    as: 'entries' 
});
ManualJournalEntry.belongsTo(ManualJournal, { 
    foreignKey: 'manual_journal_id', 
    as: 'journal' 
});
ManualJournalEntry.belongsTo(ChartOfAccount, { 
    foreignKey: 'account_id', 
    as: 'account' 
});
ChartOfAccount.hasMany(ManualJournalEntry, { 
    foreignKey: 'account_id', 
    as: 'journalEntries' 
});

const manualJournalController = {
    // Create a new manual journal with entries
    createManualJournal: async (req, res) => {
        const transaction = await sequelize.transaction();
        
        try {
            const { journal_date, reference, description, entries } = req.body;

            // Validate required fields
            if (!journal_date || !entries || entries.length === 0) {
                return res.status(400).json({
                    success: false,
                    message: 'Journal date and entries are required'
                });
            }

            // Validate that debits equal credits
            const totalDebits = entries.reduce((sum, entry) => sum + (parseFloat(entry.debit_amount) || 0), 0);
            const totalCredits = entries.reduce((sum, entry) => sum + (parseFloat(entry.credit_amount) || 0), 0);
            
            if (Math.abs(totalDebits - totalCredits) > 0.01) { // Allow for small rounding differences
                return res.status(400).json({
                    success: false,
                    message: `Journal entry is not balanced. Debits: ${totalDebits}, Credits: ${totalCredits}`
                });
            }

            // Create the main journal entry
            const manualJournal = await ManualJournal.create({
                journal_date,
                reference,
                description
            }, { transaction });

            // Create journal entries
            const journalEntries = [];
            for (const entry of entries) {
                if (entry.account_id && (entry.debit_amount > 0 || entry.credit_amount > 0)) {
                    const journalEntry = await ManualJournalEntry.create({
                        manual_journal_id: manualJournal.id,
                        account_id: entry.account_id,
                        debit_amount: entry.debit_amount || 0,
                        credit_amount: entry.credit_amount || 0
                    }, { transaction });
                    journalEntries.push(journalEntry);
                }
            }

            await transaction.commit();

            res.status(201).json({
                success: true,
                message: 'Manual journal created successfully',
                data: {
                    journal: manualJournal,
                    entries: journalEntries
                }
            });

        } catch (error) {
            await transaction.rollback();
            console.error('Error creating manual journal:', error);
            res.status(500).json({
                success: false,
                message: 'Failed to create manual journal',
                error: error.message
            });
        }
    },

    // Get all manual journals
    getManualJournals: async (req, res) => {
        try {
            const manualJournals = await ManualJournal.findAll({
                include: [{
                    model: ManualJournalEntry,
                    as: 'entries'
                }],
                order: [['created_at', 'DESC']]
            });

            res.status(200).json({
                success: true,
                data: manualJournals
            });

        } catch (error) {
            console.error('Error fetching manual journals:', error);
            res.status(500).json({
                success: false,
                message: 'Failed to fetch manual journals',
                error: error.message
            });
        }
    },

    // Get a specific manual journal by ID
    getManualJournalById: async (req, res) => {
        try {
            const { id } = req.params;
            
            const manualJournal = await ManualJournal.findByPk(id, {
                include: [{
                    model: ManualJournalEntry,
                    as: 'entries'
                }]
            });

            if (!manualJournal) {
                return res.status(404).json({
                    success: false,
                    message: 'Manual journal not found'
                });
            }

            res.status(200).json({
                success: true,
                data: manualJournal
            });

        } catch (error) {
            console.error('Error fetching manual journal:', error);
            res.status(500).json({
                success: false,
                message: 'Failed to fetch manual journal',
                error: error.message
            });
        }
    },

    // Update a manual journal
    updateManualJournal: async (req, res) => {
        const transaction = await sequelize.transaction();
        
        try {
            const { id } = req.params;
            const { journal_date, reference, description, entries } = req.body;

            // Check if journal exists
            const existingJournal = await ManualJournal.findByPk(id);
            if (!existingJournal) {
                return res.status(404).json({
                    success: false,
                    message: 'Manual journal not found'
                });
            }

            // Validate required fields
            if (!journal_date || !entries || entries.length === 0) {
                return res.status(400).json({
                    success: false,
                    message: 'Journal date and entries are required'
                });
            }

            // Validate that debits equal credits
            const totalDebits = entries.reduce((sum, entry) => sum + (parseFloat(entry.debit_amount) || 0), 0);
            const totalCredits = entries.reduce((sum, entry) => sum + (parseFloat(entry.credit_amount) || 0), 0);
            
            if (Math.abs(totalDebits - totalCredits) > 0.01) {
                return res.status(400).json({
                    success: false,
                    message: `Journal entry is not balanced. Debits: ${totalDebits}, Credits: ${totalCredits}`
                });
            }

            // Update the main journal entry
            await existingJournal.update({
                journal_date,
                reference,
                description
            }, { transaction });

            // Delete existing entries
            await ManualJournalEntry.destroy({
                where: { manual_journal_id: id },
                transaction
            });

            // Create new entries
            const journalEntries = [];
            for (const entry of entries) {
                if (entry.account_id && (entry.debit_amount > 0 || entry.credit_amount > 0)) {
                    const journalEntry = await ManualJournalEntry.create({
                        manual_journal_id: id,
                        account_id: entry.account_id,
                        debit_amount: entry.debit_amount || 0,
                        credit_amount: entry.credit_amount || 0
                    }, { transaction });
                    journalEntries.push(journalEntry);
                }
            }

            await transaction.commit();

            res.status(200).json({
                success: true,
                message: 'Manual journal updated successfully',
                data: {
                    journal: existingJournal,
                    entries: journalEntries
                }
            });

        } catch (error) {
            await transaction.rollback();
            console.error('Error updating manual journal:', error);
            res.status(500).json({
                success: false,
                message: 'Failed to update manual journal',
                error: error.message
            });
        }
    },

    // Delete a manual journal
    deleteManualJournal: async (req, res) => {
        const transaction = await sequelize.transaction();
        
        try {
            const { id } = req.params;

            // Check if journal exists
            const existingJournal = await ManualJournal.findByPk(id);
            if (!existingJournal) {
                return res.status(404).json({
                    success: false,
                    message: 'Manual journal not found'
                });
            }

            // Delete entries first (due to foreign key constraint)
            await ManualJournalEntry.destroy({
                where: { manual_journal_id: id },
                transaction
            });

            // Delete the journal
            await existingJournal.destroy({ transaction });

            await transaction.commit();

            res.status(200).json({
                success: true,
                message: 'Manual journal deleted successfully'
            });

        } catch (error) {
            await transaction.rollback();
            console.error('Error deleting manual journal:', error);
            res.status(500).json({
                success: false,
                message: 'Failed to delete manual journal',
                error: error.message
            });
        }
    }
};

module.exports = manualJournalController;
