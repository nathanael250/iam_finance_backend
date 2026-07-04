-- ============================================
-- COMPLETE PAYROLL SYSTEM DATABASE SCRIPT
-- For Isoko Finance - Loan Management System
-- ============================================

-- Drop existing tables if they exist (in correct order due to foreign keys)
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS payroll_audit_log;
DROP TABLE IF EXISTS payroll_reports;
DROP TABLE IF EXISTS payslip_deductions;
DROP TABLE IF EXISTS payslip_allowances;
DROP TABLE IF EXISTS payslips;
DROP TABLE IF EXISTS salary_advances;
DROP TABLE IF EXISTS leave_records;
DROP TABLE IF EXISTS attendance;
DROP TABLE IF EXISTS employee_deductions;
DROP TABLE IF EXISTS employee_allowances;
DROP TABLE IF EXISTS tax_brackets;
DROP TABLE IF EXISTS deductions;
DROP TABLE IF EXISTS allowances;
DROP TABLE IF EXISTS payroll_periods;
DROP TABLE IF EXISTS payroll_settings;
DROP TABLE IF EXISTS employees;

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- 1. EMPLOYEES TABLE (Core table)
-- ============================================

CREATE TABLE employees (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NULL, -- NULLABLE - Employee may not be a system user
  
  -- Basic Employee Information
  employee_number VARCHAR(20) UNIQUE NOT NULL,
  first_name VARCHAR(100) NOT NULL,
  last_name VARCHAR(100) NOT NULL,
  middle_name VARCHAR(100) NULL,
  email VARCHAR(100) NULL,
  mobile VARCHAR(15) NULL,
  
  -- Employment Information
  department ENUM(
    'finance', 
    'operations', 
    'hr', 
    'it', 
    'marketing', 
    'loan_operations', 
    'customer_service', 
    'risk_management', 
    'audit', 
    'legal', 
    'administration', 
    'other'
  ) NOT NULL,
  position VARCHAR(100) NOT NULL,
  employment_type ENUM(
    'full_time', 
    'part_time', 
    'contract', 
    'temporary', 
    'intern'
  ) DEFAULT 'full_time',
  employment_start_date DATE NOT NULL,
  probation_end_date DATE NULL,
  work_location VARCHAR(100) NULL,
  
  -- Salary Information
  basic_salary DECIMAL(15,2) NOT NULL,
  pay_frequency ENUM(
    'weekly', 
    'bi_weekly', 
    'monthly', 
    'quarterly', 
    'annually'
  ) DEFAULT 'monthly',
  currency VARCHAR(3) DEFAULT 'RWF',
  allowances DECIMAL(15,2) DEFAULT 0 COMMENT 'Base allowances amount',
  overtime_rate DECIMAL(8,2) NULL COMMENT 'Per hour rate for overtime',
  
  -- Tax and Benefits
  tax_id VARCHAR(50) NULL,
  social_security_number VARCHAR(50) NULL,
  pension_scheme ENUM('yes', 'no') DEFAULT 'no',
  health_insurance ENUM('yes', 'no') DEFAULT 'no',
  
  -- Bank Information for Salary Payment
  bank_name VARCHAR(100) NULL,
  account_number VARCHAR(50) NULL,
  account_name VARCHAR(100) NULL,
  routing_number VARCHAR(50) NULL,
  
  -- Emergency Contact
  emergency_contact_name VARCHAR(100) NULL,
  emergency_contact_relationship VARCHAR(50) NULL,
  emergency_contact_phone VARCHAR(15) NULL,
  emergency_contact_address TEXT NULL,
  
  -- Personal Information
  date_of_birth DATE NULL,
  national_id VARCHAR(50) NULL,
  marital_status ENUM('single', 'married', 'divorced', 'widowed') NULL,
  next_of_kin VARCHAR(100) NULL,
  next_of_kin_phone VARCHAR(15) NULL,
  
  -- Additional Information
  notes TEXT NULL,
  employee_status ENUM(
    'active', 
    'inactive', 
    'terminated', 
    'on_leave'
  ) DEFAULT 'active',
  termination_date DATE NULL,
  termination_reason TEXT NULL,
  
  -- Timestamps
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  
  -- Foreign Keys
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
  
  -- Indexes for Performance
  INDEX idx_employee_number (employee_number),
  INDEX idx_user_id (user_id),
  INDEX idx_department (department),
  INDEX idx_employment_type (employment_type),
  INDEX idx_employee_status (employee_status),
  INDEX idx_email (email),
  INDEX idx_mobile (mobile),
  INDEX idx_employment_dates (employment_start_date, termination_date),
  INDEX idx_name_search (first_name, last_name)
);

-- ============================================
-- 2. PAYROLL PERIODS TABLE
-- ============================================

CREATE TABLE payroll_periods (
    id INT AUTO_INCREMENT PRIMARY KEY,
    period_name VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    pay_date DATE NOT NULL,
    frequency ENUM('weekly', 'bi_weekly', 'monthly', 'quarterly') DEFAULT 'monthly',
    status ENUM('draft', 'processing', 'processed', 'paid', 'closed') DEFAULT 'draft',
    total_employees INT DEFAULT 0,
    total_gross_amount DECIMAL(15,2) DEFAULT 0,
    total_deductions DECIMAL(15,2) DEFAULT 0,
    total_net_amount DECIMAL(15,2) DEFAULT 0,
    created_by INT NOT NULL,
    processed_by INT NULL,
    processed_at TIMESTAMP NULL,
    notes TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (created_by) REFERENCES users(id),
    FOREIGN KEY (processed_by) REFERENCES users(id),
    INDEX idx_period_dates (start_date, end_date),
    INDEX idx_status (status),
    INDEX idx_frequency (frequency),
    INDEX idx_pay_date (pay_date)
);

-- ============================================
-- 3. ALLOWANCES TABLE
-- ============================================

CREATE TABLE allowances (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(20) UNIQUE NOT NULL,
    description TEXT NULL,
    calculation_type ENUM('fixed', 'percentage', 'variable') DEFAULT 'fixed',
    default_amount DECIMAL(10,2) DEFAULT 0,
    percentage_of_salary DECIMAL(5,2) DEFAULT 0,
    is_taxable BOOLEAN DEFAULT TRUE,
    is_active BOOLEAN DEFAULT TRUE,
    category ENUM(
        'transport', 
        'housing', 
        'medical', 
        'meal', 
        'communication', 
        'education',
        'performance',
        'other'
    ) DEFAULT 'other',
    created_by INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (created_by) REFERENCES users(id),
    INDEX idx_category (category),
    INDEX idx_active (is_active),
    INDEX idx_code (code)
);

-- ============================================
-- 4. DEDUCTIONS TABLE
-- ============================================

CREATE TABLE deductions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(20) UNIQUE NOT NULL,
    description TEXT NULL,
    calculation_type ENUM('fixed', 'percentage', 'variable') DEFAULT 'fixed',
    default_amount DECIMAL(10,2) DEFAULT 0,
    percentage_of_salary DECIMAL(5,2) DEFAULT 0,
    category ENUM(
        'tax', 
        'pension', 
        'insurance', 
        'loan', 
        'advance', 
        'disciplinary',
        'other'
    ) DEFAULT 'other',
    is_mandatory BOOLEAN DEFAULT FALSE,
    is_active BOOLEAN DEFAULT TRUE,
    created_by INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (created_by) REFERENCES users(id),
    INDEX idx_category (category),
    INDEX idx_mandatory (is_mandatory),
    INDEX idx_active (is_active),
    INDEX idx_code (code)
);

-- ============================================
-- 5. TAX BRACKETS TABLE
-- ============================================

CREATE TABLE tax_brackets (
    id INT AUTO_INCREMENT PRIMARY KEY,
    bracket_name VARCHAR(50) NOT NULL,
    min_income DECIMAL(12,2) NOT NULL,
    max_income DECIMAL(12,2) NULL,
    tax_rate DECIMAL(5,2) NOT NULL,
    fixed_amount DECIMAL(10,2) DEFAULT 0,
    country VARCHAR(50) DEFAULT 'Rwanda',
    effective_date DATE NOT NULL,
    end_date DATE NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_by INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (created_by) REFERENCES users(id),
    INDEX idx_income_range (min_income, max_income),
    INDEX idx_effective_date (effective_date),
    INDEX idx_active (is_active),
    INDEX idx_country (country)
);

-- ============================================
-- 6. EMPLOYEE ALLOWANCES TABLE
-- ============================================

CREATE TABLE employee_allowances (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    allowance_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    effective_date DATE NOT NULL,
    end_date DATE NULL,
    is_active BOOLEAN DEFAULT TRUE,
    assigned_by INT NOT NULL,
    notes TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    FOREIGN KEY (allowance_id) REFERENCES allowances(id),
    FOREIGN KEY (assigned_by) REFERENCES users(id),
    UNIQUE KEY unique_employee_allowance_active (employee_id, allowance_id, is_active),
    INDEX idx_employee_allowance (employee_id, allowance_id),
    INDEX idx_effective_date (effective_date),
    INDEX idx_active (is_active)
);

-- ============================================
-- 7. EMPLOYEE DEDUCTIONS TABLE
-- ============================================

CREATE TABLE employee_deductions (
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
    assigned_by INT NOT NULL,
    notes TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    FOREIGN KEY (deduction_id) REFERENCES deductions(id),
    FOREIGN KEY (assigned_by) REFERENCES users(id),
    INDEX idx_employee_deduction (employee_id, deduction_id),
    INDEX idx_effective_date (effective_date),
    INDEX idx_active (is_active)
);

-- ============================================
-- 8. PAYSLIPS TABLE
-- ============================================

CREATE TABLE payslips (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    payroll_period_id INT NOT NULL,
    payslip_number VARCHAR(50) UNIQUE NOT NULL,
    
    -- Salary Calculations
    gross_salary DECIMAL(12,2) NOT NULL DEFAULT 0,
    basic_salary DECIMAL(12,2) NOT NULL DEFAULT 0,
    total_allowances DECIMAL(12,2) NOT NULL DEFAULT 0,
    total_deductions DECIMAL(12,2) NOT NULL DEFAULT 0,
    taxable_income DECIMAL(12,2) NOT NULL DEFAULT 0,
    tax_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
    net_salary DECIMAL(12,2) NOT NULL DEFAULT 0,
    
    -- Attendance Data
    days_worked INT DEFAULT 0,
    days_absent INT DEFAULT 0,
    overtime_hours DECIMAL(5,2) DEFAULT 0,
    overtime_amount DECIMAL(10,2) DEFAULT 0,
    
    -- Payment Information
    status ENUM('draft', 'approved', 'paid', 'cancelled') DEFAULT 'draft',
    payment_date DATE NULL,
    payment_method ENUM('bank_transfer', 'cash', 'check', 'mobile_money') NULL,
    payment_reference VARCHAR(100) NULL,
    bank_transaction_id VARCHAR(100) NULL,
    
    -- Workflow
    generated_by INT NOT NULL,
    approved_by INT NULL,
    approved_at TIMESTAMP NULL,
    paid_by INT NULL,
    paid_at TIMESTAMP NULL,
    
    notes TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (employee_id) REFERENCES employees(id),
    FOREIGN KEY (payroll_period_id) REFERENCES payroll_periods(id),
    FOREIGN KEY (generated_by) REFERENCES users(id),
    FOREIGN KEY (approved_by) REFERENCES users(id),
    FOREIGN KEY (paid_by) REFERENCES users(id),
    UNIQUE KEY unique_employee_period (employee_id, payroll_period_id),
    INDEX idx_period (payroll_period_id),
    INDEX idx_status (status),
    INDEX idx_payment_date (payment_date),
    INDEX idx_payslip_number (payslip_number)
);

-- ============================================
-- 9. PAYSLIP ALLOWANCES TABLE
-- ============================================

CREATE TABLE payslip_allowances (
    id INT AUTO_INCREMENT PRIMARY KEY,
    payslip_id INT NOT NULL,
    allowance_id INT NOT NULL,
    allowance_name VARCHAR(100) NOT NULL,
    allowance_code VARCHAR(20) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    is_taxable BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (payslip_id) REFERENCES payslips(id) ON DELETE CASCADE,
    FOREIGN KEY (allowance_id) REFERENCES allowances(id),
    INDEX idx_payslip (payslip_id),
    INDEX idx_allowance (allowance_id)
);

-- ============================================
-- 10. PAYSLIP DEDUCTIONS TABLE
-- ============================================

CREATE TABLE payslip_deductions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    payslip_id INT NOT NULL,
    deduction_id INT NOT NULL,
    deduction_name VARCHAR(100) NOT NULL,
    deduction_code VARCHAR(20) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    category VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (payslip_id) REFERENCES payslips(id) ON DELETE CASCADE,
    FOREIGN KEY (deduction_id) REFERENCES deductions(id),
    INDEX idx_payslip (payslip_id),
    INDEX idx_deduction (deduction_id)
);

-- ============================================
-- 11. ATTENDANCE TABLE
-- ============================================

CREATE TABLE attendance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    date DATE NOT NULL,
    check_in_time TIME NULL,
    check_out_time TIME NULL,
    break_start_time TIME NULL,
    break_end_time TIME NULL,
    hours_worked DECIMAL(4,2) DEFAULT 0,
    overtime_hours DECIMAL(4,2) DEFAULT 0,
    break_hours DECIMAL(4,2) DEFAULT 0,
    status ENUM(
        'present', 
        'absent', 
        'late', 
        'half_day', 
        'holiday', 
        'weekend',
        'sick_leave',
        'annual_leave'
    ) DEFAULT 'present',
    notes TEXT NULL,
    recorded_by INT NULL,
    approved_by INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    FOREIGN KEY (recorded_by) REFERENCES users(id),
    FOREIGN KEY (approved_by) REFERENCES users(id),
    UNIQUE KEY unique_employee_date (employee_id, date),
    INDEX idx_date (date),
    INDEX idx_status (status),
    INDEX idx_employee_month (employee_id, date)
);

-- ============================================
-- 12. LEAVE RECORDS TABLE
-- ============================================

CREATE TABLE leave_records (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    leave_type ENUM(
        'annual', 
        'sick', 
        'maternity', 
        'paternity', 
        'emergency', 
        'unpaid', 
        'study', 
        'compassionate',
        'bereavement'
    ) NOT NULL,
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

-- ============================================
-- 13. SALARY ADVANCES TABLE
-- ============================================

CREATE TABLE salary_advances (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    advance_number VARCHAR(50) UNIQUE NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    reason TEXT NULL,
    request_date DATE NOT NULL,
    approved_date DATE NULL,
    repayment_months INT DEFAULT 1,
    monthly_deduction DECIMAL(10,2) NOT NULL,
    total_repaid DECIMAL(12,2) DEFAULT 0,
    remaining_balance DECIMAL(12,2) NOT NULL,
    status ENUM(
        'pending', 
        'approved', 
        'rejected', 
        'repaying', 
        'completed', 
        'cancelled'
    ) DEFAULT 'pending',
    requested_by INT NOT NULL,
    approved_by INT NULL,
    notes TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    FOREIGN KEY (requested_by) REFERENCES users(id),
    FOREIGN KEY (approved_by) REFERENCES users(id),
    INDEX idx_employee_status (employee_id, status),
    INDEX idx_status (status),
    INDEX idx_advance_number (advance_number)
);

-- ============================================
-- 14. PAYROLL SETTINGS TABLE
-- ============================================

CREATE TABLE payroll_settings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    setting_key VARCHAR(100) UNIQUE NOT NULL,
    setting_value TEXT NOT NULL,
    data_type ENUM('string', 'number', 'boolean', 'json') DEFAULT 'string',
    description TEXT NULL,
    category ENUM(
        'tax', 
        'allowance', 
        'deduction', 
        'general', 
        'attendance', 
        'leave',
        'currency'
    ) DEFAULT 'general',
    is_active BOOLEAN DEFAULT TRUE,
    created_by INT NOT NULL,
    updated_by INT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (created_by) REFERENCES users(id),
    FOREIGN KEY (updated_by) REFERENCES users(id),
    INDEX idx_category (category),
    INDEX idx_active (is_active),
    INDEX idx_setting_key (setting_key)
);

-- ============================================
-- 15. PAYROLL REPORTS TABLE
-- ============================================

CREATE TABLE payroll_reports (
    id INT AUTO_INCREMENT PRIMARY KEY,
    report_type ENUM(
        'payroll_summary', 
        'tax_report', 
        'bank_transfer_list', 
        'allowance_report', 
        'deduction_report', 
        'attendance_report',
        'employee_report',
        'period_comparison'
    ) NOT NULL,
    payroll_period_id INT NULL,
    report_title VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NULL,
    file_name VARCHAR(255) NULL,
    file_size INT NULL,
    file_type ENUM('pdf', 'excel', 'csv') DEFAULT 'pdf',
    parameters JSON NULL,
    generated_by INT NOT NULL,
    generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NULL,
    download_count INT DEFAULT 0,
    
    FOREIGN KEY (payroll_period_id) REFERENCES payroll_periods(id),
    FOREIGN KEY (generated_by) REFERENCES users(id),
    INDEX idx_report_type (report_type),
    INDEX idx_period (payroll_period_id),
    INDEX idx_generated_date (generated_at)
);

-- ============================================
-- 16. PAYROLL AUDIT LOG TABLE
-- ============================================

CREATE TABLE payroll_audit_log (
    id INT AUTO_INCREMENT PRIMARY KEY,
    table_name VARCHAR(50) NOT NULL,
    record_id INT NOT NULL,
    action ENUM('CREATE', 'UPDATE', 'DELETE', 'APPROVE', 'REJECT', 'PAY') NOT NULL,
    old_values JSON NULL,
    new_values JSON NULL,
    changed_by INT NOT NULL,
    ip_address VARCHAR(45) NULL,
    user_agent TEXT NULL,
    reason TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (changed_by) REFERENCES users(id),
    INDEX idx_table_record (table_name, record_id),
    INDEX idx_action (action),
    INDEX idx_date (created_at),
    INDEX idx_changed_by (changed_by)
);

-- ============================================
-- INSERT SAMPLE DATA
-- ============================================

-- Sample Allowances (using user ID 1 - update if needed)
INSERT INTO allowances (name, code, description, calculation_type, default_amount, category, is_taxable, created_by) VALUES
('Transport Allowance', 'TRANS', 'Monthly transport allowance', 'fixed', 50000.00, 'transport', TRUE, 1),
('Housing Allowance', 'HOUSE', 'Monthly housing allowance', 'percentage', 0, 'housing', TRUE, 1),
('Medical Allowance', 'MED', 'Monthly medical allowance', 'fixed', 25000.00, 'medical', FALSE, 1),
('Meal Allowance', 'MEAL', 'Daily meal allowance', 'fixed', 5000.00, 'meal', FALSE, 1),
('Communication Allowance', 'COMM', 'Mobile phone and internet allowance', 'fixed', 15000.00, 'communication', TRUE, 1),
('Performance Bonus', 'PERF', 'Monthly performance bonus', 'variable', 0, 'performance', TRUE, 1),
('Education Allowance', 'EDU', 'Education and training allowance', 'fixed', 20000.00, 'education', FALSE, 1);

-- Sample Deductions
INSERT INTO deductions (name, code, description, calculation_type, percentage_of_salary, category, is_mandatory, created_by) VALUES
('Income Tax', 'PAYE', 'Rwanda Income Tax (PAYE)', 'percentage', 0, 'tax', TRUE, 1),
('Pension Contribution', 'PENSION', 'Pension fund contribution', 'percentage', 6.00, 'pension', TRUE, 1),
('Health Insurance', 'HEALTH', 'Community Health Insurance', 'percentage', 2.50, 'insurance', TRUE, 1),
('Professional Tax', 'PROF', 'Professional membership fee', 'fixed', 5000, 'tax', FALSE, 1),
('Loan Repayment', 'LOAN', 'Staff loan repayment', 'fixed', 0, 'loan', FALSE, 1),
('Salary Advance', 'ADVANCE', 'Salary advance repayment', 'fixed', 0, 'advance', FALSE, 1),
('Disciplinary Deduction', 'DISC', 'Disciplinary action deduction', 'fixed', 0, 'disciplinary', FALSE, 1);

-- Sample Tax Brackets (Rwanda PAYE 2024)
INSERT INTO tax_brackets (bracket_name, min_income, max_income, tax_rate, fixed_amount, country, effective_date, created_by) VALUES
('Tax Free', 0, 30000, 0.00, 0, 'Rwanda', '2024-01-01', 1),
('Lower Rate', 30001, 100000, 20.00, 0, 'Rwanda', '2024-01-01', 1),
('Standard Rate', 100001, 300000, 30.00, 14000, 'Rwanda', '2024-01-01', 1),
('Higher Rate', 300001, NULL, 40.00, 74000, 'Rwanda', '2024-01-01', 1);

-- Sample Payroll Settings
INSERT INTO payroll_settings (setting_key, setting_value, data_type, description, category, created_by) VALUES
('company_name', 'Isoko Finance', 'string', 'Company name for payroll reports', 'general', 1),
('company_address', 'Kigali, Rwanda', 'string', 'Company address for reports', 'general', 1),
('default_currency', 'RWF', 'string', 'Default currency for payroll', 'currency', 1),
('working_days_per_month', '22', 'number', 'Standard working days per month', 'attendance', 1),
('working_hours_per_day', '8', 'number', 'Standard working hours per day', 'attendance', 1),
('overtime_rate_multiplier', '1.5', 'number', 'Overtime rate multiplier', 'general', 1),
('max_annual_leave_days', '21', 'number', 'Maximum annual leave days per year', 'leave', 1),
('payroll_approval_required', 'true', 'boolean', 'Require approval before payroll processing', 'general', 1),
('auto_generate_payslips', 'true', 'boolean', 'Auto-generate payslips for periods', 'general', 1),
('pension_rate', '6.0', 'number', 'Default pension contribution rate (%)', 'deduction', 1),
('health_insurance_rate', '2.5', 'number', 'Default health insurance rate (%)', 'deduction', 1),
('tax_calculation_method', 'progressive', 'string', 'Tax calculation method', 'tax', 1);

-- ============================================
-- CREATE ADDITIONAL PERFORMANCE INDEXES
-- ============================================

-- Composite indexes for common queries
CREATE INDEX idx_employee_period_salary ON payslips(employee_id, payroll_period_id, net_salary);
CREATE INDEX idx_attendance_monthly ON attendance(employee_id, YEAR(date), MONTH(date));
CREATE INDEX idx_leave_annual ON leave_records(employee_id, leave_type, YEAR(start_date));
CREATE INDEX idx_payslip_status_period ON payslips(status, payroll_period_id);
CREATE INDEX idx_employee_active_salary ON employees(employee_status, basic_salary);

-- Full-text search indexes
ALTER TABLE employees ADD FULLTEXT(first_name, last_name, employee_number);
ALTER TABLE allowances ADD FULLTEXT(name, description);
ALTER TABLE deductions ADD FULLTEXT(name, description);

-- ============================================
-- CREATE STORED PROCEDURES
-- ============================================

DELIMITER //

-- Procedure to generate employee number
CREATE PROCEDURE GenerateEmployeeNumber(
    OUT emp_number VARCHAR(20)
)
BEGIN
    DECLARE last_num INT DEFAULT 0;
    
    SELECT COALESCE(
        MAX(CAST(SUBSTRING(employee_number, 4) AS UNSIGNED)), 
        0
    ) INTO last_num 
    FROM employees 
    WHERE employee_number REGEXP '^EMP[0-9]+$';
    
    SET emp_number = CONCAT('EMP', LPAD(last_num + 1, 3, '0'));
END //

-- Procedure to generate payslip number
CREATE PROCEDURE GeneratePayslipNumber(
    IN emp_id INT,
    IN period_id INT,
    OUT payslip_num VARCHAR(50)
)
BEGIN
    DECLARE emp_num VARCHAR(20);
    DECLARE period_year INT;
    DECLARE period_month INT;
    
    SELECT employee_number INTO emp_num FROM employees WHERE id = emp_id;
    SELECT YEAR(start_date), MONTH(start_date) INTO period_year, period_month 
    FROM payroll_periods WHERE id = period_id;
    
    SET payslip_num = CONCAT(
        'PAY-', 
        emp_num, 
        '-', 
        period_year, 
        LPAD(period_month, 2, '0')
    );
END //

-- Procedure to calculate tax amount
CREATE PROCEDURE CalculateTax(
    IN taxable_income DECIMAL(12,2),
    OUT tax_amount DECIMAL(10,2)
)
BEGIN
    DECLARE done INT DEFAULT FALSE;
    DECLARE bracket_min DECIMAL(12,2);
    DECLARE bracket_max DECIMAL(12,2);
    DECLARE bracket_rate DECIMAL(5,2);
    DECLARE bracket_fixed DECIMAL(10,2);
    DECLARE calculated_tax DECIMAL(10,2) DEFAULT 0;
    
    DECLARE tax_cursor CURSOR FOR 
        SELECT min_income, max_income, tax_rate, fixed_amount
        FROM tax_brackets 
        WHERE is_active = TRUE 
        ORDER BY min_income;
    
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = TRUE;
    
    OPEN tax_cursor;
    
    tax_loop: LOOP
        FETCH tax_cursor INTO bracket_min, bracket_max, bracket_rate, bracket_fixed;
        IF done THEN
            LEAVE tax_loop;
        END IF;
        
        IF taxable_income >= bracket_min THEN
            IF bracket_max IS NULL OR taxable_income <= bracket_max THEN
                -- Income falls in this bracket
                SET calculated_tax = bracket_fixed + 
                    ((taxable_income - bracket_min) * bracket_rate / 100);
                LEAVE tax_loop;
            END IF;
        END IF;
    END LOOP;
    
    CLOSE tax_cursor;
    SET tax_amount = COALESCE(calculated_tax, 0);
END //

DELIMITER ;

-- ============================================
-- CREATE VIEWS FOR COMMON QUERIES
-- ============================================

-- Employee summary view
CREATE VIEW v_employee_summary AS
SELECT 
    e.id,
    e.employee_number,
    CONCAT(e.first_name, ' ', e.last_name) as full_name,
    e.email,
    e.mobile,
    e.department,
    e.position,
    e.employment_type,
    e.basic_salary,
    e.employee_status,
    u.role as system_role,
    e.employment_start_date,
    DATEDIFF(CURDATE(), e.employment_start_date) as days_employed
FROM employees e
LEFT JOIN users u ON e.user_id = u.id;

-- Current payroll period view
CREATE VIEW v_current_payroll_period AS
SELECT *
FROM payroll_periods
WHERE status IN ('draft', 'processing')
ORDER BY start_date DESC
LIMIT 1;

-- Active employee allowances view
CREATE VIEW v_employee_allowances_active AS
SELECT 
    ea.employee_id,
    e.employee_number,
    CONCAT(e.first_name, ' ', e.last_name) as employee_name,
    a.name as allowance_name,
    a.code as allowance_code,
    ea.amount,
    a.is_taxable,
    ea.effective_date
FROM employee_allowances ea
JOIN employees e ON ea.employee_id = e.id
JOIN allowances a ON ea.allowance_id = a.id
WHERE ea.is_active = TRUE 
    AND (ea.end_date IS NULL OR ea.end_date >= CURDATE())
    AND a.is_active = TRUE;

-- Active employee deductions view
CREATE VIEW v_employee_deductions_active AS
SELECT 
    ed.employee_id,
    e.employee_number,
    CONCAT(e.first_name, ' ', e.last_name) as employee_name,
    d.name as deduction_name,
    d.code as deduction_code,
    ed.amount,
    d.category,
    ed.effective_date,
    ed.remaining_amount
FROM employee_deductions ed
JOIN employees e ON ed.employee_id = e.id
JOIN deductions d ON ed.deduction_id = d.id
WHERE ed.is_active = TRUE 
    AND (ed.end_date IS NULL OR ed.end_date >= CURDATE())
    AND d.is_active = TRUE;

-- ============================================
-- FINAL CONFIRMATION MESSAGE
-- ============================================

SELECT 'Payroll database setup completed successfully!' as Status,
       (SELECT COUNT(*) FROM employees) as Employees,
       (SELECT COUNT(*) FROM allowances) as Allowances,
       (SELECT COUNT(*) FROM deductions) as Deductions,
       (SELECT COUNT(*) FROM tax_brackets) as TaxBrackets,
       (SELECT COUNT(*) FROM payroll_settings) as Settings;

-- Show created tables
SHOW TABLES LIKE '%employee%' OR SHOW TABLES LIKE '%payroll%' OR SHOW TABLES LIKE '%allowance%' OR SHOW TABLES LIKE '%deduction%';
