CREATE TABLE branches (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                          name VARCHAR(150) NOT NULL,
                          code VARCHAR(50) NOT NULL UNIQUE,
                          phone VARCHAR(30),
                          email VARCHAR(150),
                          address TEXT,
                          manager_name VARCHAR(150),
                          status ENUM('active','inactive') DEFAULT 'active',
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);


CREATE TABLE roles (
                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                       name VARCHAR(100) UNIQUE NOT NULL,
                       description TEXT,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);




CREATE TABLE users (
                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                       role_id BIGINT NOT NULL,
                       branch_id BIGINT NULL,
                       name VARCHAR(150) NOT NULL,
                       email VARCHAR(150) UNIQUE NOT NULL,
                       phone VARCHAR(30),
                       password VARCHAR(255) NOT NULL,
                       status ENUM('active','inactive') DEFAULT 'active',
                       last_login_at TIMESTAMP NULL,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                       FOREIGN KEY (role_id) REFERENCES roles(id),
                       FOREIGN KEY (branch_id) REFERENCES branches(id)
);



CREATE TABLE borrowers (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                           branch_id BIGINT NOT NULL,
                           client_number VARCHAR(20) NOT NULL UNIQUE,
                           title ENUM('Mr','Mrs','Miss','Dr','Prof','Chief','Alhaji','Alhaja'),
                           first_name VARCHAR(100) NOT NULL,
                           middle_name VARCHAR(100),
                           last_name VARCHAR(100) NOT NULL,
                           borrower_photo VARCHAR(500),
                           gender ENUM('male','female','other') NOT NULL,
                           marital_status ENUM('single','married','divorced','widowed','separated'),
                           date_of_birth DATE,
                           unique_number VARCHAR(50),
                           mobile VARCHAR(15) NOT NULL,
                           telephone VARCHAR(15),
                           email VARCHAR(100),
                           address TEXT,
                           city VARCHAR(100),
                           province_state VARCHAR(100),
                           country VARCHAR(100) DEFAULT 'Rwanda',
                           zipcode VARCHAR(20),
                           business_name VARCHAR(200),
                           working_status ENUM('employed','self_employed','unemployed','student','retired'),
                           occupation VARCHAR(100),
                           monthly_income DECIMAL(15,2),
                           employer_name VARCHAR(200),
                           employer_address TEXT,
                           description TEXT,
                           status ENUM('active','inactive','suspended','pending_approval')
        DEFAULT 'pending_approval',
                           assigned_officer BIGINT,
                           created_by BIGINT,
                           created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                           updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                           CONSTRAINT fk_borrowers_branch
                               FOREIGN KEY (branch_id) REFERENCES branches(id),
                           CONSTRAINT fk_borrowers_assigned_officer
                               FOREIGN KEY (assigned_officer) REFERENCES users(id),
                           CONSTRAINT fk_borrowers_created_by
                               FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE borrower_groups (
                                 id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                 branch_id BIGINT NOT NULL,
                                 group_code VARCHAR(50) UNIQUE NOT NULL,
                                 group_name VARCHAR(200) NOT NULL,
                                 meeting_day VARCHAR(20),
                                 phone VARCHAR(30),
                                 address TEXT,
                                 formation_date DATE,
                                 status ENUM('active','inactive')
    DEFAULT 'active',
                                 created_by BIGINT,
                                 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                 FOREIGN KEY(branch_id) REFERENCES branches(id),
                                 FOREIGN KEY(created_by) REFERENCES users(id)
);


CREATE TABLE borrower_group_members (
                                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                        borrower_group_id BIGINT NOT NULL,
                                        borrower_id BIGINT NOT NULL,
                                        role ENUM(
        'chairperson',
        'secretary',
        'treasurer',
        'member'
    ) DEFAULT 'member',
                                        joined_at DATE,
                                        status ENUM(
        'active',
        'left'
    ) DEFAULT 'active',
                                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                        FOREIGN KEY(borrower_group_id)
                                            REFERENCES borrower_groups(id),
                                        FOREIGN KEY(borrower_id)
                                            REFERENCES borrowers(id),
                                        UNIQUE(borrower_group_id, borrower_id)
);

CREATE TABLE document_types (
                                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                name VARCHAR(100) NOT NULL UNIQUE,
                                description TEXT,
                                status ENUM(
        'active',
        'inactive'
    ) DEFAULT 'active',
                                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE borrower_documents (
                                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                    borrower_id BIGINT NOT NULL,
                                    document_type_id BIGINT NOT NULL,
                                    document_name VARCHAR(255) NOT NULL,
                                    file_path VARCHAR(500) NOT NULL,
                                    issue_date DATE NULL,
                                    expiry_date DATE NULL,
                                    uploaded_by BIGINT NULL,
                                    status ENUM(
        'active',
        'expired',
        'rejected'
    ) DEFAULT 'active',
                                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                                        ON UPDATE CURRENT_TIMESTAMP,
                                    CONSTRAINT fk_borrower_documents_borrower
                                        FOREIGN KEY (borrower_id)
                                            REFERENCES borrowers(id),
                                    CONSTRAINT fk_borrower_documents_uploaded_by
                                        FOREIGN KEY (uploaded_by)
                                            REFERENCES users(id),

                                    CONSTRAINT fk_borrower_documents_document_type
                                        FOREIGN KEY (document_type_id)
                                            REFERENCES document_types(id)
);




CREATE TABLE loan_products (
                               id BIGINT PRIMARY KEY AUTO_INCREMENT,
                               name VARCHAR(100) NOT NULL UNIQUE,
                               code VARCHAR(20) NOT NULL UNIQUE,
                               description TEXT,
                               nominal_interest_rate DECIMAL(5,2) NOT NULL,
                                interest_calculation_method ENUM(
        'flat_rate',
        'reducing_balance_equal_installments',
        'reducing_balance_equal_principal',
        'interest_only',
        'compound_interest_accrued',
        'compound_interest_equal_installments'
    ) DEFAULT 'reducing_balance_equal_installments',
                               min_amount DECIMAL(15,2) NOT NULL,
                               max_amount DECIMAL(15,2) NOT NULL,
                               min_term INT NOT NULL,
                               max_term INT NOT NULL,
                               term_unit ENUM(
        'days',
        'weeks',
        'months',
        'years'
    ) DEFAULT 'months',
                               default_frequency ENUM(
        'daily',
        'weekly',
        'bi_weekly',
        'monthly',
        'quarterly',
        'lump_sum'
    ) DEFAULT 'monthly',
                               application_fee_type ENUM(
        'percentage',
        'fixed_amount'
    ) DEFAULT 'percentage',
                               application_fee_rate DECIMAL(5,2) NULL,
                               application_fee_fixed DECIMAL(15,2) NULL,
                               disbursement_fee_type ENUM(
        'percentage',
        'fixed_amount'
    ) DEFAULT 'percentage',
                               disbursement_fee_rate DECIMAL(5,2) NULL,
                               disbursement_fee_fixed DECIMAL(15,2) NULL,
                               requires_collateral BOOLEAN DEFAULT FALSE,
                               requires_guarantor BOOLEAN DEFAULT FALSE,
                               is_active BOOLEAN DEFAULT TRUE,
                               created_by BIGINT NULL,
                               updated_by BIGINT NULL,
                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                               updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                                   ON UPDATE CURRENT_TIMESTAMP,
                               CONSTRAINT fk_loan_products_created_by
                                   FOREIGN KEY (created_by)
                                       REFERENCES users(id),
                               CONSTRAINT fk_loan_products_updated_by
                                   FOREIGN KEY (updated_by)
                                       REFERENCES users(id)
);


CREATE TABLE disbursers (
                             id BIGINT PRIMARY KEY AUTO_INCREMENT,
                             name VARCHAR(150) NOT NULL,
                             phone VARCHAR(30),
                             email VARCHAR(150),
                             description VARCHAR(255),
                             status ENUM('active','inactive') DEFAULT 'active',
                             created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                             updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE loans (
                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                       branch_id BIGINT NOT NULL,
                       borrower_id BIGINT NOT NULL,
                       loan_product_id BIGINT NOT NULL,
                       loan_number VARCHAR(30) NOT NULL UNIQUE,
                       loan_account VARCHAR(30) NOT NULL UNIQUE,
                       loan_purpose TEXT,
                       economic_sector ENUM(
        'agriculture',
        'manufacturing',
        'trade',
        'services',
        'transport',
        'construction',
        'education',
        'health',
        'other'
    ) DEFAULT 'other',
                       applied_amount DECIMAL(15,2) NOT NULL,
                       approved_amount DECIMAL(15,2),
                       disbursed_amount DECIMAL(15,2),
                       interest_rate DECIMAL(5,2) NOT NULL,
                        interest_rate_method ENUM(
        'flat_rate',
        'reducing_balance_equal_installments',
        'reducing_balance_equal_principal',
        'interest_only',
        'compound_interest_accrued',
        'compound_interest_equal_installments'
    ) DEFAULT 'reducing_balance_equal_installments',
                       currency VARCHAR(3) DEFAULT 'RWF',
                       loan_term_months INT,
                       maturity_date DATE,
                       repayment_frequency ENUM(
        'daily',
        'weekly',
        'bi_weekly',
        'monthly',
        'quarterly',
        'lump_sum'
    ) DEFAULT 'monthly',
                       status ENUM(
        'pending',
        'under_review',
        'approved',
        'disbursed',
        'active',
        'completed',
        'defaulted',
        'rejected',
        'written_off'
    ) DEFAULT 'pending',
                       loan_officer_id BIGINT,
                       approved_by BIGINT,
                       disbursed_by BIGINT,
                       application_date DATETIME DEFAULT CURRENT_TIMESTAMP,
                       approval_date DATETIME,
                       disbursement_date DATETIME,
                       first_repayment_date DATE,
                       last_payment_date DATE,
                       notes TEXT,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                           ON UPDATE CURRENT_TIMESTAMP,
                       FOREIGN KEY (branch_id) REFERENCES branches(id),
                       FOREIGN KEY (borrower_id) REFERENCES borrowers(id),
                       FOREIGN KEY (loan_product_id) REFERENCES loan_products(id),
                       FOREIGN KEY (loan_officer_id) REFERENCES users(id),
                       FOREIGN KEY (approved_by) REFERENCES users(id),
                       FOREIGN KEY (disbursed_by) REFERENCES disbursers(id)
);


CREATE TABLE loan_approval_history (
                                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                       loan_id BIGINT NOT NULL,
                                       action ENUM(
        'submitted',
        'under_review',
        'approved',
        'rejected'
    ) NOT NULL,
                                       remarks TEXT,
                                       performed_by BIGINT NOT NULL,
                                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                       FOREIGN KEY (loan_id)
                                           REFERENCES loans(id),
                                       FOREIGN KEY (performed_by)
                                           REFERENCES users(id)
);

CREATE TABLE loan_disbursements (
                                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                    loan_id BIGINT NOT NULL,
                                    amount DECIMAL(15,2) NOT NULL,
                                    disbursement_date DATETIME NOT NULL,
                                    payment_method ENUM(
        'cash',
        'bank_transfer',
        'mobile_money',
        'cheque'
    ) DEFAULT 'cash',
                                    reference_number VARCHAR(100),
                                    notes TEXT,
                                    disbursed_by BIGINT NOT NULL,
                                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                    FOREIGN KEY (loan_id)
                                        REFERENCES loans(id),
                                    FOREIGN KEY (disbursed_by)
                                        REFERENCES users(id)
);


CREATE TABLE loan_repayment_schedules (
                                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                          loan_id BIGINT NOT NULL,
                                          installment_number INT NOT NULL,
                                          due_date DATE NOT NULL,
                                          principal_due DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                                          interest_due DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                                          fees_due DECIMAL(15,2) DEFAULT 0.00,
                                          penalty_amount DECIMAL(15,2) DEFAULT 0.00,
                                          total_due DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                                          principal_paid DECIMAL(15,2) DEFAULT 0.00,
                                          interest_paid DECIMAL(15,2) DEFAULT 0.00,
                                          fees_paid DECIMAL(15,2) DEFAULT 0.00,
                                          penalty_paid DECIMAL(15,2) DEFAULT 0.00,
                                          total_paid DECIMAL(15,2) DEFAULT 0.00,
                                          balance_after DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                                          status ENUM(
        'pending',
        'partial',
        'paid',
        'overdue',
        'follow_up_scheduled'
    ) DEFAULT 'pending',
                                          payment_date DATE,
                                          days_overdue INT DEFAULT 0,
                                          notes TEXT,
                                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                          updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                                              ON UPDATE CURRENT_TIMESTAMP,
                                          FOREIGN KEY (loan_id)
                                              REFERENCES loans(id),

                                          UNIQUE (loan_id, installment_number)
);


CREATE TABLE loan_repayments (
                                 id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                 loan_id BIGINT NOT NULL,
                                 schedule_id BIGINT NULL,
                                 receipt_number VARCHAR(30) NOT NULL UNIQUE,
                                 payment_date DATE NOT NULL,
                                 amount_paid DECIMAL(15,2) NOT NULL,
                                 principal_paid DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                                 interest_paid DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                                 penalty_paid DECIMAL(15,2) DEFAULT 0.00,
                                 payment_method ENUM(
        'cash',
        'bank_transfer',
        'mobile_money',
        'cheque',
        'card'
    ) DEFAULT 'cash',

                                 reference_number VARCHAR(100),
                                 received_by BIGINT NOT NULL,
                                 notes TEXT,
                                 status ENUM(
        'pending',
        'approved',
        'rejected',
        'reversed'
    ) DEFAULT 'pending',
                                 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                 updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                                     ON UPDATE CURRENT_TIMESTAMP,
                                 FOREIGN KEY (loan_id)
                                     REFERENCES loans(id),
                                 FOREIGN KEY (schedule_id)
                                     REFERENCES loan_repayment_schedules(id),
                                 FOREIGN KEY (received_by)
                                     REFERENCES users(id)
);


CREATE TABLE repayment_batches (
                                   id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                   batch_number VARCHAR(50) NOT NULL UNIQUE,
                                   total_records INT DEFAULT 0,
                                   total_amount DECIMAL(15,2) DEFAULT 0.00,
                                   source ENUM(
        'manual',
        'csv_upload'
    ) DEFAULT 'manual',
                                   uploaded_file VARCHAR(500),
                                   status ENUM(
        'pending',
        'approved',
        'rejected'
    ) DEFAULT 'pending',
                                   created_by BIGINT NOT NULL,
                                   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                   updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                                       ON UPDATE CURRENT_TIMESTAMP,
                                   FOREIGN KEY (created_by)
                                       REFERENCES users(id)
);


ALTER TABLE loan_repayments
    ADD COLUMN batch_id BIGINT NULL,
ADD CONSTRAINT fk_repayments_batch
    FOREIGN KEY (batch_id)
    REFERENCES repayment_batches(id);



CREATE TABLE repayment_approval_history (
                                            id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                            repayment_id BIGINT NULL,
                                            batch_id BIGINT NULL,
                                            action ENUM(
        'submitted',
        'approved',
        'rejected'
    ) NOT NULL,
                                            remarks TEXT,
                                            performed_by BIGINT NOT NULL,
                                            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                            FOREIGN KEY (repayment_id)
                                                REFERENCES loan_repayments(id),
                                            FOREIGN KEY (batch_id)
                                                REFERENCES repayment_batches(id),
                                            FOREIGN KEY (performed_by)
                                                REFERENCES users(id)
);



CREATE TABLE loan_guarantors (
                                 id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                 loan_id BIGINT NOT NULL,
                                 first_name VARCHAR(100) NOT NULL,
                                 last_name VARCHAR(100) NOT NULL,
                                 national_id VARCHAR(50),
                                 phone VARCHAR(20) NOT NULL,
                                 email VARCHAR(100),
                                 address TEXT,
                                 occupation VARCHAR(100),
                                 employer_name VARCHAR(200),
                                 monthly_income DECIMAL(15,2),
                                 relationship_to_borrower VARCHAR(100),
                                 guaranteed_amount DECIMAL(15,2),
                                 status ENUM(
        'active',
        'released'
    ) DEFAULT 'active',
                                 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                 updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                                     ON UPDATE CURRENT_TIMESTAMP,
                                 FOREIGN KEY (loan_id)
                                     REFERENCES loans(id)
);

CREATE TABLE loan_collaterals (
                                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                  loan_id BIGINT NOT NULL,
                                  product_name VARCHAR(255) NOT NULL,
                                  register_date DATE NOT NULL,
                                  collateral_type ENUM(
        'automobiles',
        'land',
        'equipment',
        'other'
    ) NOT NULL,
                                  description TEXT,
                                  estimated_value DECIMAL(15,2) NOT NULL,
                                  current_value DECIMAL(15,2),
                                  location VARCHAR(255),
                                  condition_status ENUM(
        'New',
        'Good',
        'Fair',
        'Poor',
        'Damaged'
    ) DEFAULT 'Good',
                                  insurance_details TEXT,
                                  valuation_date DATE,
                                  valuated_by VARCHAR(100),
                                  status ENUM(
        'Deposited into Branch',
        'Collateral with Borrower',
        'Returned to Borrower',
        'Repossession Initiated',
        'Repossessed',
        'Under Auction',
        'Sold',
        'Lost'
    ) DEFAULT 'Deposited into Branch',
                                  status_date DATE,
                                  notes TEXT,
                                  serial_number VARCHAR(100),
                                  model_name VARCHAR(100),
                                  model_number VARCHAR(100),
                                  colour VARCHAR(50),
                                  date_of_manufacture DATE,
                                  registration_number VARCHAR(50),
                                  mileage VARCHAR(20),
                                  engine_number VARCHAR(50),
                                  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                                      ON UPDATE CURRENT_TIMESTAMP,
                                  FOREIGN KEY (loan_id)
                                      REFERENCES loans(id)
);




CREATE TABLE collateral_documents (
                                      id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                      collateral_id BIGINT NOT NULL,
                                      document_type_id BIGINT NOT NULL,
                                      document_name VARCHAR(255) NOT NULL,
                                      file_path VARCHAR(500) NOT NULL,
                                      issue_date DATE NULL,
                                      expiry_date DATE NULL,
                                      uploaded_by BIGINT NULL,
                                      status ENUM(
        'active',
        'expired',
        'rejected'
    ) DEFAULT 'active',
                                      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                      updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                                          ON UPDATE CURRENT_TIMESTAMP,
                                      FOREIGN KEY (collateral_id)
                                          REFERENCES loan_collaterals(id),
                                      FOREIGN KEY (document_type_id)
                                          REFERENCES document_types(id),
                                      FOREIGN KEY (uploaded_by)
                                          REFERENCES users(id)
);




CREATE TABLE loan_fees (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                           loan_id BIGINT NOT NULL,
                           fee_name VARCHAR(100) NOT NULL,
                           fee_type ENUM(
        'application',
        'processing',
        'disbursement',
        'management',
        'insurance',
        'other'
    ) DEFAULT 'other',
                           amount DECIMAL(15,2) NOT NULL,
                           is_paid BOOLEAN DEFAULT FALSE,
                           paid_date DATE NULL,
                           notes TEXT,
                           created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                               ON UPDATE CURRENT_TIMESTAMP,
                           FOREIGN KEY (loan_id)
                               REFERENCES loans(id)
);

CREATE TABLE loan_penalties (
                                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                loan_id BIGINT NOT NULL,
                                schedule_id BIGINT NULL,
                                penalty_date DATE NOT NULL,
                                penalty_type ENUM(
        'late_payment',
        'default',
        'other'
    ) DEFAULT 'late_payment',
                                amount DECIMAL(15,2) NOT NULL,
                                is_paid BOOLEAN DEFAULT FALSE,
                                paid_date DATE NULL,
                                notes TEXT,
                                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                                    ON UPDATE CURRENT_TIMESTAMP,
                                FOREIGN KEY (loan_id)
                                    REFERENCES loans(id),
                                FOREIGN KEY (schedule_id)
                                    REFERENCES loan_repayment_schedules(id)
);



CREATE TABLE collection_notes (
                                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                  loan_id BIGINT NOT NULL,
                                  note TEXT NOT NULL,
                                  follow_up_date DATE,
                                  created_by BIGINT NOT NULL,
                                  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                                      ON UPDATE CURRENT_TIMESTAMP,
                                  FOREIGN KEY (loan_id)
                                      REFERENCES loans(id),
                                  FOREIGN KEY (created_by)
                                      REFERENCES users(id)
);


CREATE TABLE collection_actions (
                                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                    loan_id BIGINT NOT NULL,
                                    action_type ENUM(
        'call',
        'sms',
        'email',
        'visit',
        'promise_to_pay',
        'follow_up',
        'other'
    ) NOT NULL,
                                    action_date DATETIME NOT NULL,
                                    result ENUM(
        'successful',
        'not_reached',
        'promised_to_pay',
        'refused_to_pay',
        'rescheduled',
        'other'
    ) DEFAULT 'other',
                                    promised_payment_date DATE,
                                    promised_amount DECIMAL(15,2),
                                    notes TEXT,
                                    performed_by BIGINT NOT NULL,
                                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                    FOREIGN KEY (loan_id)
                                        REFERENCES loans(id),
                                    FOREIGN KEY (performed_by)
                                        REFERENCES users(id)
);



CREATE TABLE calendar_events (
                                 id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                 title VARCHAR(200) NOT NULL,
                                 description TEXT,
                                 event_type ENUM(
        'loan_reminder',
        'repayment_reminder',
        'collection_visit',
        'borrower_follow_up',
        'meeting',
        'other'
    ) DEFAULT 'other',
                                 loan_id BIGINT NULL,
                                 borrower_id BIGINT NULL,
                                 assigned_to BIGINT NULL,
                                 created_by BIGINT NOT NULL,
                                 start_datetime DATETIME NOT NULL,
                                 end_datetime DATETIME NULL,
                                 status ENUM(
        'scheduled',
        'completed',
        'cancelled'
    ) DEFAULT 'scheduled',
                                 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                 updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                                     ON UPDATE CURRENT_TIMESTAMP,
                                 FOREIGN KEY (loan_id)
                                     REFERENCES loans(id),
                                 FOREIGN KEY (borrower_id)
                                     REFERENCES borrowers(id),
                                 FOREIGN KEY (assigned_to)
                                     REFERENCES users(id),
                                 FOREIGN KEY (created_by)
                                     REFERENCES users(id)
);





CREATE TABLE employees (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT,
                           user_id BIGINT NULL,
                           branch_id BIGINT NULL,
                           employee_number VARCHAR(50) NOT NULL UNIQUE,
                           first_name VARCHAR(100) NOT NULL,
                           last_name VARCHAR(100) NOT NULL,
                           gender ENUM(
        'male',
        'female',
        'other'
    ),
                           date_of_birth DATE,
                           phone VARCHAR(30),
                           email VARCHAR(150),
                           address TEXT,
                           job_title VARCHAR(100),
                           department VARCHAR(100),
                           employment_type ENUM(
        'full_time',
        'part_time',
        'contract',
        'intern'
    ) DEFAULT 'full_time',
                           hire_date DATE,
                           basic_salary DECIMAL(15,2) DEFAULT 0.00,
                           status ENUM(
        'active',
        'inactive',
        'terminated'
    ) DEFAULT 'active',
                           created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                               ON UPDATE CURRENT_TIMESTAMP,
                           FOREIGN KEY (user_id)
                               REFERENCES users(id),
                           FOREIGN KEY (branch_id)
                               REFERENCES branches(id)
);



CREATE TABLE payrolls (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                          employee_id BIGINT NOT NULL,
                          payroll_month INT NOT NULL,
                          payroll_year INT NOT NULL,
                          basic_salary DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                          gross_salary DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                          total_deductions DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                          net_salary DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                          payment_date DATE NULL,
                          status ENUM(
        'draft',
        'approved',
        'paid',
        'cancelled'
    ) DEFAULT 'draft',
                          created_by BIGINT NULL,
                          approved_by BIGINT NULL,
                          paid_by BIGINT NULL,
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                              ON UPDATE CURRENT_TIMESTAMP,
                          FOREIGN KEY (employee_id)
                              REFERENCES employees(id),
                          FOREIGN KEY (created_by)
                              REFERENCES users(id),
                          FOREIGN KEY (approved_by)
                              REFERENCES users(id),
                          FOREIGN KEY (paid_by)
                              REFERENCES users(id),
                          UNIQUE(employee_id, payroll_month, payroll_year)
);


CREATE TABLE payroll_items (
                               id BIGINT PRIMARY KEY AUTO_INCREMENT,
                               payroll_id BIGINT NOT NULL,
                               item_name VARCHAR(150) NOT NULL,
                               item_type ENUM(
        'earning',
        'deduction'
    ) NOT NULL,
                               amount DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                               notes TEXT,
                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                               FOREIGN KEY (payroll_id)
                                   REFERENCES payrolls(id)
);




CREATE TABLE asset_categories (
                                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                  name VARCHAR(150) NOT NULL UNIQUE,
                                  description TEXT,
                                  depreciation_method ENUM(
        'straight_line',
        'reducing_balance',
        'none'
    ) DEFAULT 'straight_line',
                                  default_useful_life_months INT NULL,
                                  status ENUM(
        'active',
        'inactive'
    ) DEFAULT 'active',
                                  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                                      ON UPDATE CURRENT_TIMESTAMP
);


CREATE TABLE assets (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                        asset_category_id BIGINT NOT NULL,
                        branch_id BIGINT NULL,
                        asset_code VARCHAR(50) NOT NULL UNIQUE,
                        asset_name VARCHAR(200) NOT NULL,
                        purchase_date DATE NULL,
                        purchase_cost DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                        current_value DECIMAL(15,2) DEFAULT 0.00,
                        supplier_name VARCHAR(200),
                        serial_number VARCHAR(100),
                        location VARCHAR(255),
                        condition_status ENUM(
        'new',
        'good',
        'fair',
        'poor',
        'damaged'
    ) DEFAULT 'good',
                        status ENUM(
        'active',
        'disposed',
        'lost',
        'under_repair'
    ) DEFAULT 'active',
                        notes TEXT,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                            ON UPDATE CURRENT_TIMESTAMP,
                        FOREIGN KEY (asset_category_id)
                            REFERENCES asset_categories(id),
                        FOREIGN KEY (branch_id)
                            REFERENCES branches(id)
);



CREATE TABLE asset_depreciation_schedules (
                                              id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                              asset_id BIGINT NOT NULL,
                                              depreciation_date DATE NOT NULL,
                                              opening_value DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                                              depreciation_amount DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                                              accumulated_depreciation DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                                              closing_value DECIMAL(15,2) NOT NULL DEFAULT 0.00,
                                              status ENUM(
        'pending',
        'posted'
    ) DEFAULT 'pending',
                                              created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                              FOREIGN KEY (asset_id)
                                                  REFERENCES assets(id)
);

CREATE TABLE asset_disposals (
                                 id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                 asset_id BIGINT NOT NULL,
                                 disposal_date DATE NOT NULL,
                                 disposal_type ENUM(
        'sold',
        'written_off',
        'lost',
        'donated'
    ) NOT NULL,
                                 disposal_amount DECIMAL(15,2) DEFAULT 0.00,
                                 reason TEXT,
                                 disposed_by BIGINT NULL,
                                 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                 FOREIGN KEY (asset_id)
                                     REFERENCES assets(id),
                                 FOREIGN KEY (disposed_by)
                                     REFERENCES users(id)
);

CREATE TABLE account_groups (
                                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                name VARCHAR(100) NOT NULL UNIQUE,
                                description TEXT,
                                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE account_types (
                               id BIGINT PRIMARY KEY AUTO_INCREMENT,
                               group_id BIGINT NOT NULL,
                               name VARCHAR(100) NOT NULL UNIQUE,
                               description TEXT,
                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                               FOREIGN KEY (group_id)
                                   REFERENCES account_groups(id)
);

CREATE TABLE cash_flow_types (
                                 id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                 name VARCHAR(100) NOT NULL UNIQUE,
                                 description TEXT,
                                 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                 updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                                     ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE chart_of_accounts (
                                   id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                   code VARCHAR(20) NOT NULL,
                                   name VARCHAR(200) NOT NULL,
                                   account_type BIGINT NOT NULL,
                                   account_group_id BIGINT NOT NULL,
                                   bring_forward BOOLEAN DEFAULT FALSE,
                                   locked BOOLEAN DEFAULT FALSE,
                                   parent_id BIGINT NULL,
                                   cash_flow_type_id BIGINT NULL,
                                   company_name VARCHAR(150) NOT NULL DEFAULT 'Great Company Admin',
                                   ledger VARCHAR(50) NOT NULL DEFAULT 'View',
                                   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                   updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                                       ON UPDATE CURRENT_TIMESTAMP,
                                   UNIQUE KEY uk_chart_of_accounts_company_code (company_name, code),
                                   FOREIGN KEY (account_type)
                                       REFERENCES account_types(id),
                                   FOREIGN KEY (account_group_id)
                                       REFERENCES account_groups(id),
                                   FOREIGN KEY (parent_id)
                                       REFERENCES chart_of_accounts(id),
                                   FOREIGN KEY (cash_flow_type_id)
                                       REFERENCES cash_flow_types(id)
);


CREATE TABLE journal_entries (
                                 id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                 journal_date DATE NOT NULL,
                                 reference VARCHAR(100),
                                 description TEXT,
                                 created_by BIGINT NULL,
                                 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                 FOREIGN KEY (created_by)
                                     REFERENCES users(id)
);


CREATE TABLE journal_entry_lines (
                                     id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     journal_entry_id BIGINT NOT NULL,
                                     account_id BIGINT NOT NULL,
                                     debit_amount DECIMAL(15,2) DEFAULT 0.00,
                                     credit_amount DECIMAL(15,2) DEFAULT 0.00,
                                     description TEXT,
                                     FOREIGN KEY (journal_entry_id)
                                         REFERENCES journal_entries(id),
                                     FOREIGN KEY (account_id)
                                         REFERENCES chart_of_accounts(id)
);

CREATE TABLE bank_accounts (
                               id BIGINT PRIMARY KEY AUTO_INCREMENT,
                               account_name VARCHAR(150) NOT NULL,
                               account_number VARCHAR(100) NOT NULL UNIQUE,
                               bank_name VARCHAR(150) NOT NULL,
                               branch_name VARCHAR(150),
                               currency VARCHAR(3) DEFAULT 'RWF',
                               chart_account_id BIGINT NOT NULL,
                               opening_balance DECIMAL(15,2) DEFAULT 0.00,
                               current_balance DECIMAL(15,2) DEFAULT 0.00,
                               status ENUM(
        'active',
        'inactive',
        'closed'
    ) DEFAULT 'active',
                               created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                               updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                                   ON UPDATE CURRENT_TIMESTAMP,
                               FOREIGN KEY (chart_account_id)
                                   REFERENCES chart_of_accounts(id)
);



CREATE TABLE bank_transactions (
                                   id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                   bank_account_id BIGINT NOT NULL,
                                   transaction_date DATE NOT NULL,
                                   transaction_type ENUM(
        'deposit',
        'withdrawal',
        'transfer_in',
        'transfer_out',
        'charge',
        'interest'
    ) NOT NULL,
                                   amount DECIMAL(15,2) NOT NULL,
                                   reference_number VARCHAR(100),
                                   description TEXT,
                                   journal_entry_id BIGINT NULL,
                                   created_by BIGINT NULL,
                                   created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                   FOREIGN KEY (bank_account_id)
                                       REFERENCES bank_accounts(id),
                                   FOREIGN KEY (journal_entry_id)
                                       REFERENCES journal_entries(id),
                                   FOREIGN KEY (created_by)
                                       REFERENCES users(id)
);


CREATE TABLE bank_reconciliations (
                                      id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                      bank_account_id BIGINT NOT NULL,
                                      reconciliation_date DATE NOT NULL,
                                      statement_balance DECIMAL(15,2) NOT NULL,
                                      system_balance DECIMAL(15,2) NOT NULL,
                                      difference DECIMAL(15,2) DEFAULT 0.00,
                                      notes TEXT,
                                      reconciled_by BIGINT NULL,
                                      status ENUM(
        'draft',
        'completed'
    ) DEFAULT 'draft',
                                      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                      FOREIGN KEY (bank_account_id)
                                          REFERENCES bank_accounts(id),
                                      FOREIGN KEY (reconciled_by)
                                          REFERENCES users(id)
);


CREATE TABLE inter_bank_transfers (
                                      id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                      transfer_number VARCHAR(50) NOT NULL UNIQUE,
                                      from_bank_account_id BIGINT NOT NULL,
                                      to_bank_account_id BIGINT NOT NULL,
                                      amount DECIMAL(15,2) NOT NULL,
                                      transfer_date DATE NOT NULL,
                                      reference_number VARCHAR(100),
                                      description TEXT,
                                      status ENUM(
        'pending',
        'completed',
        'cancelled'
    ) DEFAULT 'pending',
                                      created_by BIGINT NULL,
                                      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                      FOREIGN KEY (from_bank_account_id)
                                          REFERENCES bank_accounts(id),
                                      FOREIGN KEY (to_bank_account_id)
                                          REFERENCES bank_accounts(id),
                                      FOREIGN KEY (created_by)
                                          REFERENCES users(id)
);


CREATE TABLE sms_logs (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                          recipient_phone VARCHAR(30) NOT NULL,
                          message TEXT NOT NULL,
                          status ENUM(
        'pending',
        'sent',
        'failed'
    ) DEFAULT 'pending',
                          related_type VARCHAR(100),
                          related_id BIGINT,
                          sent_by BIGINT NULL,
                          sent_at DATETIME NULL,
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          FOREIGN KEY (sent_by)
                              REFERENCES users(id)
);


CREATE TABLE email_logs (
                            id BIGINT PRIMARY KEY AUTO_INCREMENT,
                            recipient_email VARCHAR(150) NOT NULL,
                            subject VARCHAR(255) NOT NULL,
                            message LONGTEXT NOT NULL,
                            status ENUM(
        'pending',
        'sent',
        'failed'
    ) DEFAULT 'pending',
                            related_type VARCHAR(100),
                            related_id BIGINT,
                            sent_by BIGINT NULL,
                            sent_at DATETIME NULL,
                            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                            FOREIGN KEY (sent_by)
                                REFERENCES users(id)
);


CREATE TABLE import_batches (
                                id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                import_type VARCHAR(100) NOT NULL,
                                file_name VARCHAR(255),
                                file_path VARCHAR(500),
                                total_records INT DEFAULT 0,
                                successful_records INT DEFAULT 0,
                                failed_records INT DEFAULT 0,
                                status ENUM(
        'pending',
        'processing',
        'completed',
        'failed'
    ) DEFAULT 'pending',
                                uploaded_by BIGINT NULL,
                                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                FOREIGN KEY (uploaded_by)
                                    REFERENCES users(id)
);


CREATE TABLE settings (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                          setting_key VARCHAR(100) NOT NULL UNIQUE,
                          setting_value TEXT,
                          description TEXT,
                          updated_by BIGINT NULL,
                          updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                              ON UPDATE CURRENT_TIMESTAMP,
                          FOREIGN KEY (updated_by)
                              REFERENCES users(id)
);


CREATE TABLE number_sequences (
                                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                  sequence_name VARCHAR(100) NOT NULL,
                                  pattern VARCHAR(255) NOT NULL,
                                  current_value BIGINT NOT NULL,
                                  increment_by INT NOT NULL DEFAULT 1,
                                  reset_period ENUM('never','year','month') DEFAULT 'never',
                                  branch_id BIGINT NULL,
                                  active BOOLEAN DEFAULT TRUE,
                                  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                                      ON UPDATE CURRENT_TIMESTAMP,
                                  UNIQUE KEY uk_number_sequences_name_branch (sequence_name, branch_id),
                                  FOREIGN KEY (branch_id)
                                      REFERENCES branches(id)
);

INSERT IGNORE INTO number_sequences
(sequence_name, pattern, current_value, increment_by, reset_period, branch_id, active)
VALUES
('LOAN', '{U1000000}', 1000000, 1, 'never', NULL, TRUE);
