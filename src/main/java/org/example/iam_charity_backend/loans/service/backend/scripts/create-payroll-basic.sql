-- Basic Payroll Tables (Core ones first)

-- 1. PAYROLL PERIODS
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
    INDEX idx_status (status)
);

-- 2. ALLOWANCES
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

-- 3. DEDUCTIONS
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
    INDEX idx_active (is_active)
);

-- 4. EMPLOYEE ALLOWANCES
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
    INDEX idx_active (is_active)
);

-- 5. EMPLOYEE DEDUCTIONS
CREATE TABLE IF NOT EXISTS employee_deductions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    deduction_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    effective_date DATE NOT NULL,
    end_date DATE NULL,
    total_amount DECIMAL(12,2) NULL,
    remaining_amount DECIMAL(12,2) NULL,
    installment_amount DECIMAL(10,2) NULL,
    is_active BOOLEAN DEFAULT TRUE,
    notes TEXT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    FOREIGN KEY (deduction_id) REFERENCES deductions(id),
    INDEX idx_employee_deduction (employee_id, deduction_id),
    INDEX idx_active (is_active)
);

-- 6. PAYSLIPS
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
    INDEX idx_status (status)
);

-- Sample Data
INSERT IGNORE INTO allowances (name, description, calculation_type, default_amount, category, is_taxable) VALUES
('Transport Allowance', 'Monthly transport allowance', 'fixed', 50000.00, 'transport', TRUE),
('Housing Allowance', 'Monthly housing allowance', 'percentage', 0, 'housing', TRUE),
('Medical Allowance', 'Monthly medical allowance', 'fixed', 25000.00, 'medical', FALSE),
('Meal Allowance', 'Daily meal allowance', 'fixed', 5000.00, 'meal', FALSE);

INSERT IGNORE INTO deductions (name, description, calculation_type, percentage_of_salary, category, is_mandatory) VALUES
('Income Tax', 'Rwanda Income Tax (PAYE)', 'percentage', 0, 'tax', TRUE),
('Pension Contribution', 'Pension fund contribution', 'percentage', 6.00, 'pension', TRUE),
('Health Insurance', 'Community Health Insurance', 'percentage', 2.50, 'insurance', TRUE);
