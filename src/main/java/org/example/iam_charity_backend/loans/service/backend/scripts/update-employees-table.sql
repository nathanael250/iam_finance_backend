-- ============================================
-- UPDATED EMPLOYEES TABLE STRUCTURE
-- ============================================

-- Drop existing employees table if it exists
DROP TABLE IF EXISTS employees;

-- Create improved employees table
CREATE TABLE IF NOT EXISTS employees (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NULL, -- NULLABLE - Employee may not be a system user
  
  -- Basic Employee Information
  employee_number VARCHAR(20) UNIQUE NOT NULL, -- Unique employee identifier
  first_name VARCHAR(100) NOT NULL,
  last_name VARCHAR(100) NOT NULL,
  middle_name VARCHAR(100) NULL,
  email VARCHAR(100) NULL,
  mobile VARCHAR(15) NULL,
  
  -- Employment Information
  department ENUM('finance', 'operations', 'hr', 'it', 'marketing', 'loan_operations', 'customer_service', 'risk_management', 'audit', 'legal', 'administration', 'other') NOT NULL,
  position VARCHAR(100) NOT NULL,
  employment_type ENUM('full_time', 'part_time', 'contract', 'temporary', 'intern') DEFAULT 'full_time',
  employment_start_date DATE NOT NULL,
  probation_end_date DATE NULL,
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
  
  -- Personal Information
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
  
  -- Foreign Keys (user_id is optional)
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
  
  -- Indexes
  INDEX idx_employee_number (employee_number),
  INDEX idx_user_id (user_id),
  INDEX idx_department (department),
  INDEX idx_employment_type (employment_type),
  INDEX idx_employee_status (employee_status),
  INDEX idx_email (email),
  INDEX idx_mobile (mobile)
);

-- ============================================
-- UPDATE EMPLOYEE MODEL AND RELATIONSHIPS
-- ============================================

-- Now recreate payroll tables that depend on employees
-- (Only the tables that have foreign key references)

-- Drop tables with FK dependencies first
DROP TABLE IF EXISTS payslip_deductions;
DROP TABLE IF EXISTS payslip_allowances;
DROP TABLE IF EXISTS payslips;
DROP TABLE IF EXISTS salary_advances;
DROP TABLE IF EXISTS leave_records;
DROP TABLE IF EXISTS attendance;
DROP TABLE IF EXISTS employee_deductions;
DROP TABLE IF EXISTS employee_allowances;

-- Recreate employee-dependent tables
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
