const { DataTypes } = require('sequelize');
const { sequelize } = require('../config/database');

const ManualJournalEntry = sequelize.define('ManualJournalEntry', {
    id: {
        type: DataTypes.INTEGER,
        primaryKey: true,
        autoIncrement: true
    },
    manual_journal_id: {
        type: DataTypes.INTEGER,
        allowNull: false,
        references: {
            model: 'manual_journal',
            key: 'id'
        }
    },
    account_id: {
        type: DataTypes.INTEGER,
        allowNull: false,
        references: {
            model: 'chart_of_Accounts',
            key: 'id'
        }
    },
    debit_amount: {
        type: DataTypes.DECIMAL(15, 2),
        allowNull: true,
        defaultValue: 0.00
    },
    credit_amount: {
        type: DataTypes.DECIMAL(15, 2),
        allowNull: true,
        defaultValue: 0.00
    }
}, {
    tableName: 'manual_journal_entries',
    timestamps: false
});

module.exports = ManualJournalEntry;
