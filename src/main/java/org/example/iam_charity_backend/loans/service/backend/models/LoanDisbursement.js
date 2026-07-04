const { DataTypes } = require('sequelize');
const { sequelize } = require('../config/database');

const LoanDisbursement = sequelize.define('loan_disbursements', {
  id: {
    type: DataTypes.INTEGER,
    autoIncrement: true,
    primaryKey: true
  },
  loan_id: {
    type: DataTypes.INTEGER,
    allowNull: false
  },
  disbursed_amount: {
    type: DataTypes.DECIMAL(15, 2),
    allowNull: false
  },
  method: {
    type: DataTypes.ENUM('cash', 'bank_transfer', 'mobile_money'),
    allowNull: true,
    defaultValue: 'bank_transfer'
  },
  disbursed_by: {
    type: DataTypes.INTEGER,
    allowNull: true
  },
  disbursed_date: {
    type: DataTypes.DATE,
    allowNull: true,
    defaultValue: DataTypes.NOW
  },
  notes: {
    type: DataTypes.TEXT,
    allowNull: true
  }
}, {
  timestamps: false,
  tableName: 'loan_disbursements'
});

module.exports = LoanDisbursement;
