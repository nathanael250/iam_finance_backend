const { DataTypes } = require('sequelize');
const { sequelize } = require('../config/database');

const ManualJournal = sequelize.define('ManualJournal', {
    id: {
        type: DataTypes.INTEGER,
        primaryKey: true,
        autoIncrement: true
    },
    journal_date: {
        type: DataTypes.DATEONLY,
        allowNull: false
    },
    reference: {
        type: DataTypes.STRING(100),
        allowNull: true
    },
    description: {
        type: DataTypes.TEXT,
        allowNull: true
    },
    created_at: {
        type: DataTypes.DATE,
        defaultValue: DataTypes.NOW
    }
}, {
    tableName: 'manual_journal',
    timestamps: false
});

module.exports = ManualJournal;
