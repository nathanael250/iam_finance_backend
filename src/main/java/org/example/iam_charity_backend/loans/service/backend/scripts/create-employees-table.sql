-- Create employees table for payroll management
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
