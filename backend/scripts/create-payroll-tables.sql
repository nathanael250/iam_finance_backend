-- ============================================
-- PAYROLL DATABASE TABLES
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

-- 13. PAYROLL REPORTS TABLE
CREATE TABLE IF NOT EXISTS payroll_reports (
    id INT AUTO_INCREMENT PRIMARY KEY,
    report_type ENUM('payroll_summary', 'tax_report', 'bank_transfer_list', 'allowance_report', 'deduction_report', 'attendance_report') NOT NULL,
    payroll_period_id INT NULL,
    report_title VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NULL,
    file_size INT NULL,
    parameters JSON NULL,
    generated_by INT NOT NULL,
    generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NULL,
    
    FOREIGN KEY (payroll_period_id) REFERENCES payroll_periods(id),
    FOREIGN KEY (generated_by) REFERENCES users(id),
    INDEX idx_report_type (report_type),
    INDEX idx_period (payroll_period_id),
    INDEX idx_generated_date (generated_at)
);

-- 14. PAYROLL SETTINGS TABLE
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

-- 15. PAYROLL AUDIT LOG TABLE
CREATE TABLE IF NOT EXISTS payroll_audit_log (
    id INT AUTO_INCREMENT PRIMARY KEY,
    table_name VARCHAR(50) NOT NULL,
    record_id INT NOT NULL,
    action ENUM('CREATE', 'UPDATE', 'DELETE') NOT NULL,
    old_values JSON NULL,
    new_values JSON NULL,
    changed_by INT NOT NULL,
    ip_address VARCHAR(45) NULL,
    user_agent TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (changed_by) REFERENCES users(id),
    INDEX idx_table_record (table_name, record_id),
    INDEX idx_action (action),
    INDEX idx_date (created_at)
);

-- ============================================
-- INSERT SAMPLE DATA
-- ============================================

-- Sample Allowances
INSERT INTO allowances (name, description, calculation_type, default_amount, category, is_taxable) VALUES
('Transport Allowance', 'Monthly transport allowance', 'fixed', 50000.00, 'transport', TRUE),
('Housing Allowance', 'Monthly housing allowance', 'percentage', 0, 'housing', TRUE),
('Medical Allowance', 'Monthly medical allowance', 'fixed', 25000.00, 'medical', FALSE),
('Meal Allowance', 'Daily meal allowance', 'fixed', 5000.00, 'meal', FALSE),
('Communication Allowance', 'Mobile phone and internet allowance', 'fixed', 15000.00, 'communication', TRUE);

-- Sample Deductions
INSERT INTO deductions (name, description, calculation_type, percentage_of_salary, category, is_mandatory) VALUES
('Income Tax', 'Rwanda Income Tax (PAYE)', 'percentage', 0, 'tax', TRUE),
('Pension Contribution', 'Pension fund contribution', 'percentage', 6.00, 'pension', TRUE),
('Health Insurance', 'Community Health Insurance', 'percentage', 2.50, 'insurance', TRUE),
('Professional Tax', 'Professional membership fee', 'fixed', 0, 'tax', FALSE),
('Loan Repayment', 'Staff loan repayment', 'fixed', 0, 'loan', FALSE);

-- Sample Tax Brackets (Rwanda PAYE)
INSERT INTO tax_brackets (min_income, max_income, tax_rate, fixed_amount, country, effective_date) VALUES
(0, 30000, 0.00, 0, 'Rwanda', '2024-01-01'),
(30001, 100000, 20.00, 0, 'Rwanda', '2024-01-01'),
(100001, 300000, 30.00, 14000, 'Rwanda', '2024-01-01'),
(300001, NULL, 40.00, 74000, 'Rwanda', '2024-01-01');

-- Sample Payroll Settings
INSERT INTO payroll_settings (setting_key, setting_value, data_type, description, category, created_by) VALUES
('company_name', 'Isoko Finance', 'string', 'Company name for payroll reports', 'general', 1),
('default_currency', 'RWF', 'string', 'Default currency for payroll', 'general', 1),
('working_days_per_month', '22', 'number', 'Standard working days per month', 'attendance', 1),
('working_hours_per_day', '8', 'number', 'Standard working hours per day', 'attendance', 1),
('overtime_rate_multiplier', '1.5', 'number', 'Overtime rate multiplier', 'general', 1),
('max_annual_leave_days', '21', 'number', 'Maximum annual leave days', 'leave', 1),
('payroll_approval_required', 'true', 'boolean', 'Require approval before payroll processing', 'general', 1);

-- ============================================
-- CREATE INDEXES FOR PERFORMANCE
-- ============================================

-- Additional performance indexes
CREATE INDEX idx_payslip_employee_period ON payslips(employee_id, payroll_period_id);
CREATE INDEX idx_attendance_employee_month ON attendance(employee_id, date);
CREATE INDEX idx_leave_employee_year ON leave_records(employee_id, YEAR(start_date));
CREATE INDEX idx_allowance_employee_active ON employee_allowances(employee_id, is_active);
CREATE INDEX idx_deduction_employee_active ON employee_deductions(employee_id, is_active);

-- ============================================
-- STORED PROCEDURES (Optional)
-- ============================================

DELIMITER //

-- Procedure to generate payslip number
CREATE PROCEDURE GeneratePayslipNumber(
    IN emp_id INT,
    IN period_id INT,
    OUT payslip_num VARCHAR(50)
)
BEGIN
    DECLARE period_name VARCHAR(100);
    DECLARE emp_code VARCHAR(20);
    
    SELECT period_name INTO period_name FROM payroll_periods WHERE id = period_id;
    SELECT employee_id INTO emp_code FROM employees WHERE id = emp_id;
    
    SET payslip_num = CONCAT('PAY-', emp_code, '-', DATE_FORMAT(NOW(), '%Y%m'), '-', LPAD(period_id, 3, '0'));
END //

DELIMITER ;
