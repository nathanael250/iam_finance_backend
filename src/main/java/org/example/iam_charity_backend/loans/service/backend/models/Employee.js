const { DataTypes } = require('sequelize');
const { sequelize } = require('../config/database');

const Employee = sequelize.define('Employee', {
  id: {
    type: DataTypes.INTEGER,
    primaryKey: true,
    autoIncrement: true
  },
  user_id: {
    type: DataTypes.INTEGER,
    allowNull: true, // NULLABLE - Employee may not be a system user
    unique: true,
    references: {
      model: 'users',
      key: 'id'
    }
  },
  employee_number: {
    type: DataTypes.STRING(20),
    allowNull: false,
    unique: true
  },
  first_name: {
    type: DataTypes.STRING(100),
    allowNull: false
  },
  last_name: {
    type: DataTypes.STRING(100),
    allowNull: false
  },
  middle_name: {
    type: DataTypes.STRING(100),
    allowNull: true
  },
  email: {
    type: DataTypes.STRING(100),
    allowNull: true,
    validate: {
      isEmail: true
    }
  },
  mobile: {
    type: DataTypes.STRING(15),
    allowNull: true
  },
  
  // Employment Information
  department: {
    type: DataTypes.ENUM('finance', 'operations', 'hr', 'it', 'marketing', 'loan_operations', 'customer_service', 'risk_management', 'audit', 'legal', 'administration', 'other'),
    allowNull: false
  },
  position: {
    type: DataTypes.STRING(100),
    allowNull: false
  },
  employment_type: {
    type: DataTypes.ENUM('full_time', 'part_time', 'contract', 'temporary', 'intern'),
    defaultValue: 'full_time'
  },
  employment_start_date: {
    type: DataTypes.DATEONLY,
    allowNull: false
  },
  probation_end_date: {
    type: DataTypes.DATEONLY,
    allowNull: true
  },
  work_location: {
    type: DataTypes.STRING(100),
    allowNull: true
  },
  
  // Salary Information
  basic_salary: {
    type: DataTypes.DECIMAL(15, 2),
    allowNull: false
  },
  pay_frequency: {
    type: DataTypes.ENUM('weekly', 'bi_weekly', 'monthly', 'quarterly', 'annually'),
    defaultValue: 'monthly'
  },
  currency: {
    type: DataTypes.STRING(3),
    defaultValue: 'RWF'
  },
  allowances: {
    type: DataTypes.DECIMAL(15, 2),
    defaultValue: 0,
    comment: 'Transport, housing, etc.'
  },
  overtime_rate: {
    type: DataTypes.DECIMAL(8, 2),
    allowNull: true,
    comment: 'Per hour rate for overtime'
  },
  
  // Tax and Benefits
  tax_id: {
    type: DataTypes.STRING(50),
    allowNull: true
  },
  social_security_number: {
    type: DataTypes.STRING(50),
    allowNull: true
  },
  pension_scheme: {
    type: DataTypes.ENUM('yes', 'no'),
    defaultValue: 'no'
  },
  health_insurance: {
    type: DataTypes.ENUM('yes', 'no'),
    defaultValue: 'no'
  },
  
  // Bank Information
  bank_name: {
    type: DataTypes.STRING(100),
    allowNull: true
  },
  account_number: {
    type: DataTypes.STRING(50),
    allowNull: true
  },
  account_name: {
    type: DataTypes.STRING(100),
    allowNull: true
  },
  routing_number: {
    type: DataTypes.STRING(50),
    allowNull: true
  },
  
  // Emergency Contact
  emergency_contact_name: {
    type: DataTypes.STRING(100),
    allowNull: true
  },
  emergency_contact_relationship: {
    type: DataTypes.STRING(50),
    allowNull: true
  },
  emergency_contact_phone: {
    type: DataTypes.STRING(15),
    allowNull: true
  },
  emergency_contact_address: {
    type: DataTypes.TEXT,
    allowNull: true
  },
  
  // Personal Information (additional to user table)
  date_of_birth: {
    type: DataTypes.DATEONLY,
    allowNull: true
  },
  national_id: {
    type: DataTypes.STRING(50),
    allowNull: true
  },
  marital_status: {
    type: DataTypes.ENUM('single', 'married', 'divorced', 'widowed'),
    allowNull: true
  },
  next_of_kin: {
    type: DataTypes.STRING(100),
    allowNull: true
  },
  next_of_kin_phone: {
    type: DataTypes.STRING(15),
    allowNull: true
  },
  
  // Additional Information
  notes: {
    type: DataTypes.TEXT,
    allowNull: true
  },
  employee_status: {
    type: DataTypes.ENUM('active', 'inactive', 'terminated', 'on_leave'),
    defaultValue: 'active'
  },
  termination_date: {
    type: DataTypes.DATEONLY,
    allowNull: true
  },
  termination_reason: {
    type: DataTypes.TEXT,
    allowNull: true
  }
}, {
  tableName: 'employees',
  timestamps: true,
  underscored: true,
  indexes: [
    {
      unique: true,
      fields: ['employee_number']
    },
    {
      fields: ['user_id']
    },
    {
      fields: ['department']
    },
    {
      fields: ['employment_type']
    },
    {
      fields: ['employee_status']
    },
    {
      fields: ['email']
    },
    {
      fields: ['mobile']
    }
  ]
});

// Define associations
Employee.associate = (models) => {
  // Employee optionally belongs to User (nullable relationship)
  Employee.belongsTo(models.User, {
    foreignKey: 'user_id',
    as: 'user'
  });
};

// Helper method to generate employee number
Employee.generateEmployeeNumber = async function () {
  try {
    const [results] = await sequelize.query(
      'SELECT employee_number FROM employees ORDER BY id DESC LIMIT 1'
    );

    if (results.length === 0) {
      return 'EMP001';
    }

    const lastNumber = results[0].employee_number;
    const numberPart = parseInt(lastNumber.replace('EMP', ''));
    const newNumber = numberPart + 1;

    return `EMP${newNumber.toString().padStart(3, '0')}`;
  } catch (error) {
    console.error('Error generating employee number:', error);
    return `EMP${Date.now().toString().slice(-6)}`;
  }
};

module.exports = Employee;
