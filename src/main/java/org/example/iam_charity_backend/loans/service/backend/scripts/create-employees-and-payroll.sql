-- ============================================
-- CREATE EMPLOYEES TABLE FIRST
-- ============================================

CREATE TABLE IF NOT EXISTS employees (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL UNIQUE,
  
  -- Employment Information
  department ENUM('finance', 'operations', 'hr', 'it', 'marketing', 'loan_operations', 'customer_service', 'risk_management', 'audit', 'legal', 'administration', 'other') NOT NULL,
  position VARCHAR(100) NOT NULL,
  employment_type ENUM('full_time', 'part_time', 'contract', 'temporary', 'intern') DEFAULT 'full_time',
  employment_start_date DATE NOT NULL,
  probation_end_date DATE NULL,
  manager_id INT NULL,
  work_location VARCHAR(100) NULL,
  
  -- Salary Information
  basic_salary DECIMAL(15,2) NOT NULL,
  pay_frequency ENUM('weekly', 'bi_weekly', 'monthly', 'quarterly', 'annually') DEFAULT 'monthly',
  currency VARCHAR(3) DEFAULT 'RWF',
  allowances DECIMAL(15,2) DEFAULT 0 COMMENT 'Transport, housing, etc.',
  overtime_rate DECIMAL(8,2) NULL COMMENT 'Per hour rate for overtime',
  
  -- Tax and Benefits
  tax_id VARCHAR(50) NULL,
  social_security_number VARCHAR(50) NULL,
  pension_scheme ENUM('yes', 'no') DEFAULT 'no',
  health_insurance ENUM('yes', 'no') DEFAULT 'no',
  
  -- Bank Information
  bank_name VARCHAR(100) NULL,
  account_number VARCHAR(50) NULL,
  account_name VARCHAR(100) NULL,
  routing_number VARCHAR(50) NULL,
  
  -- Emergency Contact
  emergency_contact_name VARCHAR(100) NULL,
  emergency_contact_relationship VARCHAR(50) NULL,
  emergency_contact_phone VARCHAR(15) NULL,
  emergency_contact_address TEXT NULL,
  
  -- Personal Information (additional to user table)
  date_of_birth DATE NULL,
  national_id VARCHAR(50) NULL,
  marital_status ENUM('single', 'married', 'divorced', 'widowed') NULL,
  next_of_kin VARCHAR(100) NULL,
  next_of_kin_phone VARCHAR(15) NULL,
  
  -- Additional Information
  notes TEXT NULL,
  employee_status ENUM('active', 'inactive', 'terminated', 'on_leave') DEFAULT 'active',
  termination_date DATE NULL,
  termination_reason TEXT NULL,
  
  -- Timestamps
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  
  -- Foreign Keys
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY (manager_id) REFERENCES users(id) ON DELETE SET NULL,
  
  -- Indexes
  INDEX idx_department (department),
  INDEX idx_employment_type (employment_type),
  INDEX idx_employee_status (employee_status),
  INDEX idx_manager_id (manager_id)
);

-- ============================================
-- PAYROLL TABLES (NOW WITH PROPER REFERENCES)
-- ============================================

-- 1. PAYROLL PERIODS TABLE
CREATE TABLE IF NOT EXISTS payroll_periods (
    id INT AUTO_INCREMENT PRIMARY KEY,
    period_name VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    pay_date DATE NOT NULL,
    frequency ENUM('weekly', 'bi_weekly', 'monthly', 'quarterly') DEFAULT 'monthly',
    status ENUM('draft', 'processed', 'paid', 'closed') DEFAULT 'draft',
    created_by INT NOT NULL,
    notes TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (created_by) REFERENCES users(id),
    INDEX idx_period_dates (start_date, end_date),
    INDEX idx_status (status),
    INDEX idx_frequency (frequency)
);

-- 2. ALLOWANCES TABLE
CREATE TABLE IF NOT EXISTS allowances (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT NULL,
    calculation_type ENUM('fixed', 'percentage', 'variable') DEFAULT 'fixed',
    default_amount DECIMAL(10,2) DEFAULT 0,
    percentage_of_salary DECIMAL(5,2) DEFAULT 0,
    is_taxable BOOLEAN DEFAULT TRUE,
    is_active BOOLEAN DEFAULT TRUE,
    category ENUM('transport', 'housing', 'medical', 'meal', 'communication', 'education', 'other') DEFAULT 'other',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_category (category),
    INDEX idx_active (is_active)
);

-- 3. DEDUCTIONS TABLE
CREATE TABLE IF NOT EXISTS deductions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT NULL,
    calculation_type ENUM('fixed', 'percentage', 'variable') DEFAULT 'fixed',
    default_amount DECIMAL(10,2) DEFAULT 0,
    percentage_of_salary DECIMAL(5,2) DEFAULT 0,
    category ENUM('tax', 'pension', 'insurance', 'loan', 'advance', 'other') DEFAULT 'other',
    is_mandatory BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_category (category),
    INDEX idx_mandatory (is_mandatory),
    INDEX idx_active (is_active)
);

-- 4. EMPLOYEE ALLOWANCES TABLE
CREATE TABLE IF NOT EXISTS employee_allowances (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    allowance_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    effective_date DATE NOT NULL,
    end_date DATE NULL,
    is_active BOOLEAN DEFAULT TRUE,
    notes TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    FOREIGN KEY (allowance_id) REFERENCES allowances(id),
    INDEX idx_employee_allowance (employee_id, allowance_id),
    INDEX idx_effective_date (effective_date),
    INDEX idx_active (is_active)
);

-- 5. EMPLOYEE DEDUCTIONS TABLE
CREATE TABLE IF NOT EXISTS employee_deductions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    deduction_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    effective_date DATE NOT NULL,
    end_date DATE NULL,
    total_amount DECIMAL(12,2) NULL COMMENT 'Total amount for loan deductions',
    remaining_amount DECIMAL(12,2) NULL COMMENT 'Outstanding balance',
    installment_amount DECIMAL(10,2) NULL COMMENT 'Monthly deduction amount',
    is_active BOOLEAN DEFAULT TRUE,
    notes TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    FOREIGN KEY (deduction_id) REFERENCES deductions(id),
    INDEX idx_employee_deduction (employee_id, deduction_id),
    INDEX idx_effective_date (effective_date),
    INDEX idx_active (is_active)
);

-- 6. PAYSLIPS TABLE
CREATE TABLE IF NOT EXISTS payslips (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    payroll_period_id INT NOT NULL,
    payslip_number VARCHAR(50) UNIQUE NOT NULL,
    gross_salary DECIMAL(12,2) NOT NULL DEFAULT 0,
    basic_salary DECIMAL(12,2) NOT NULL DEFAULT 0,
    total_allowances DECIMAL(12,2) NOT NULL DEFAULT 0,
    total_deductions DECIMAL(12,2) NOT NULL DEFAULT 0,
    net_salary DECIMAL(12,2) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
    overtime_hours DECIMAL(5,2) DEFAULT 0,
    overtime_amount DECIMAL(10,2) DEFAULT 0,
    days_worked INT DEFAULT 0,
    days_absent INT DEFAULT 0,
    status ENUM('draft', 'approved', 'paid') DEFAULT 'draft',
    payment_date DATE NULL,
    payment_method ENUM('bank_transfer', 'cash', 'check', 'mobile_money') NULL,
    payment_reference VARCHAR(100) NULL,
    notes TEXT NULL,
    generated_by INT NOT NULL,
    approved_by INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (employee_id) REFERENCES employees(id),
    FOREIGN KEY (payroll_period_id) REFERENCES payroll_periods(id),
    FOREIGN KEY (generated_by) REFERENCES users(id),
    FOREIGN KEY (approved_by) REFERENCES users(id),
    UNIQUE KEY unique_employee_period (employee_id, payroll_period_id),
    INDEX idx_period (payroll_period_id),
    INDEX idx_status (status),
    INDEX idx_payment_date (payment_date)
);

-- 7. PAYSLIP ALLOWANCES TABLE
CREATE TABLE IF NOT EXISTS payslip_allowances (
    id INT AUTO_INCREMENT PRIMARY KEY,
    payslip_id INT NOT NULL,
    allowance_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    description VARCHAR(255) NOT NULL,
    is_taxable BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (payslip_id) REFERENCES payslips(id) ON DELETE CASCADE,
    FOREIGN KEY (allowance_id) REFERENCES allowances(id),
    INDEX idx_payslip (payslip_id)
);

-- 8. PAYSLIP DEDUCTIONS TABLE
CREATE TABLE IF NOT EXISTS payslip_deductions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    payslip_id INT NOT NULL,
    deduction_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    description VARCHAR(255) NOT NULL,
    category VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (payslip_id) REFERENCES payslips(id) ON DELETE CASCADE,
    FOREIGN KEY (deduction_id) REFERENCES deductions(id),
    INDEX idx_payslip (payslip_id)
);

-- 9. ATTENDANCE TABLE
CREATE TABLE IF NOT EXISTS attendance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    date DATE NOT NULL,
    check_in_time TIME NULL,
    check_out_time TIME NULL,
    hours_worked DECIMAL(4,2) DEFAULT 0,
    overtime_hours DECIMAL(4,2) DEFAULT 0,
    break_hours DECIMAL(4,2) DEFAULT 0,
    status ENUM('present', 'absent', 'late', 'half_day', 'holiday', 'weekend') DEFAULT 'present',
    notes TEXT NULL,
    recorded_by INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    FOREIGN KEY (recorded_by) REFERENCES users(id),
    UNIQUE KEY unique_employee_date (employee_id, date),
    INDEX idx_date (date),
    INDEX idx_status (status)
);

-- 10. LEAVE RECORDS TABLE
CREATE TABLE IF NOT EXISTS leave_records (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    leave_type ENUM('annual', 'sick', 'maternity', 'paternity', 'emergency', 'unpaid', 'study', 'compassionate') NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    days_requested INT NOT NULL,
    days_approved INT NULL,
    is_paid BOOLEAN DEFAULT TRUE,
    reason TEXT NULL,
    status ENUM('pending', 'approved', 'rejected', 'cancelled') DEFAULT 'pending',
    applied_date DATE NOT NULL,
    approved_by INT NULL,
    approved_date DATE NULL,
    rejection_reason TEXT NULL,
    notes TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    FOREIGN KEY (approved_by) REFERENCES users(id),
    INDEX idx_employee_leave (employee_id, leave_type),
    INDEX idx_dates (start_date, end_date),
    INDEX idx_status (status)
);

-- 11. TAX BRACKETS TABLE
CREATE TABLE IF NOT EXISTS tax_brackets (
    id INT AUTO_INCREMENT PRIMARY KEY,
    min_income DECIMAL(12,2) NOT NULL,
    max_income DECIMAL(12,2) NULL,
    tax_rate DECIMAL(5,2) NOT NULL,
    fixed_amount DECIMAL(10,2) DEFAULT 0,
    country VARCHAR(50) DEFAULT 'Rwanda',
    effective_date DATE NOT NULL,
    end_date DATE NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_income_range (min_income, max_income),
    INDEX idx_effective_date (effective_date),
    INDEX idx_active (is_active)
);

-- 12. SALARY ADVANCES TABLE
CREATE TABLE IF NOT EXISTS salary_advances (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    reason TEXT NULL,
    request_date DATE NOT NULL,
    approved_date DATE NULL,
    repayment_months INT DEFAULT 1,
    monthly_deduction DECIMAL(10,2) NOT NULL,
    total_repaid DECIMAL(12,2) DEFAULT 0,
    remaining_balance DECIMAL(12,2) NOT NULL,
    status ENUM('pending', 'approved', 'rejected', 'repaying', 'completed', 'cancelled') DEFAULT 'pending',
    requested_by INT NOT NULL,
    approved_by INT NULL,
    notes TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    FOREIGN KEY (requested_by) REFERENCES users(id),
    FOREIGN KEY (approved_by) REFERENCES users(id),
    INDEX idx_employee_status (employee_id, status),
    INDEX idx_status (status)
);

-- 13. PAYROLL SETTINGS TABLE
CREATE TABLE IF NOT EXISTS payroll_settings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    setting_key VARCHAR(100) UNIQUE NOT NULL,
    setting_value TEXT NOT NULL,
    data_type ENUM('string', 'number', 'boolean', 'json') DEFAULT 'string',
    description TEXT NULL,
    category ENUM('tax', 'allowance', 'deduction', 'general', 'attendance', 'leave') DEFAULT 'general',
    is_active BOOLEAN DEFAULT TRUE,
    created_by INT NOT NULL,
    updated_by INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (created_by) REFERENCES users(id),
    FOREIGN KEY (updated_by) REFERENCES users(id),
    INDEX idx_category (category),
    INDEX idx_active (is_active)
);

-- ============================================
-- INSERT SAMPLE DATA
-- ============================================

-- Sample Allowances
INSERT IGNORE INTO allowances (name, description, calculation_type, default_amount, category, is_taxable) VALUES
('Transport Allowance', 'Monthly transport allowance', 'fixed', 50000.00, 'transport', TRUE),
('Housing Allowance', 'Monthly housing allowance', 'percentage', 0, 'housing', TRUE),
('Medical Allowance', 'Monthly medical allowance', 'fixed', 25000.00, 'medical', FALSE),
('Meal Allowance', 'Daily meal allowance', 'fixed', 5000.00, 'meal', FALSE),
('Communication Allowance', 'Mobile phone and internet allowance', 'fixed', 15000.00, 'communication', TRUE);

-- Sample Deductions
INSERT IGNORE INTO deductions (name, description, calculation_type, percentage_of_salary, category, is_mandatory) VALUES
('Income Tax', 'Rwanda Income Tax (PAYE)', 'percentage', 0, 'tax', TRUE),
('Pension Contribution', 'Pension fund contribution', 'percentage', 6.00, 'pension', TRUE),
('Health Insurance', 'Community Health Insurance', 'percentage', 2.50, 'insurance', TRUE),
('Professional Tax', 'Professional membership fee', 'fixed', 0, 'tax', FALSE),
('Loan Repayment', 'Staff loan repayment', 'fixed', 0, 'loan', FALSE);

-- Sample Tax Brackets (Rwanda PAYE)
INSERT IGNORE INTO tax_brackets (min_income, max_income, tax_rate, fixed_amount, country, effective_date) VALUES
(0, 30000, 0.00, 0, 'Rwanda', '2024-01-01'),
(30001, 100000, 20.00, 0, 'Rwanda', '2024-01-01'),
(100001, 300000, 30.00, 14000, 'Rwanda', '2024-01-01'),
(300001, NULL, 40.00, 74000, 'Rwanda', '2024-01-01');

-- Sample Payroll Settings (using user ID 1, update if needed)
INSERT IGNORE INTO payroll_settings (setting_key, setting_value, data_type, description, category, created_by) VALUES
('company_name', 'Isoko Finance', 'string', 'Company name for payroll reports', 'general', 1),
('default_currency', 'RWF', 'string', 'Default currency for payroll', 'general', 1),
('working_days_per_month', '22', 'number', 'Standard working days per month', 'attendance', 1),
('working_hours_per_day', '8', 'number', 'Standard working hours per day', 'attendance', 1),
('overtime_rate_multiplier', '1.5', 'number', 'Overtime rate multiplier', 'general', 1),
('max_annual_leave_days', '21', 'number', 'Maximum annual leave days', 'leave', 1),
('payroll_approval_required', 'true', 'boolean', 'Require approval before payroll processing', 'general', 1);
