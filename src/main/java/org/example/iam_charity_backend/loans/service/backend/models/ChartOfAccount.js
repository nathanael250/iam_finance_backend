const { DataTypes } = require('sequelize');
const { sequelize } = require('../config/database');

const ChartOfAccount = sequelize.define('chart_of_accounts', {
    id: {
        type: DataTypes.INTEGER,
        primaryKey: true,
        autoIncrement: true
    },
    account_code: {
        type: DataTypes.STRING(20),
        allowNull: false,
        unique: true
    },
    account_name: {
        type: DataTypes.STRING(255),
        allowNull: false
    },
    account_type: {
        type: DataTypes.INTEGER,
        allowNull: true
    },
    account_group_id: {
        type: DataTypes.INTEGER,
        allowNull: false
    },
    cash_flow_type_id: {
        type: DataTypes.INTEGER,
        allowNull: true
    },
    bring_forward: {
        type: DataTypes.BOOLEAN,
        allowNull: true,
        defaultValue: false
    },
    is_locked: {
        type: DataTypes.BOOLEAN,
        allowNull: true,
        defaultValue: false
    },
    parent_id: {
        type: DataTypes.INTEGER,
        allowNull: true
    },
    created_at: {
        type: DataTypes.DATE,
        allowNull: false,
        defaultValue: DataTypes.NOW
    }
}, {
    timestamps: false,
    freezeTableName: true
});

module.exports = ChartOfAccount;
