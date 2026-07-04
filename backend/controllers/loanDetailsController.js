const { sequelize } = require('../config/database');
const { deleteUploadedFiles } = require('../middleware/upload');

// Get comprehensive loan details
const getLoanDetails = async (req, res) => {
    try {
        const { id } = req.params;

        console.log(`Fetching loan details for ID: ${id}`);

        // First, let's see what columns exist in the loans table
        const [columns] = await sequelize.query(`
            SHOW COLUMNS FROM loans
        `);
        console.log('Loans table columns:', columns.map(col => col.Field));

        // Check loan_types table columns
        try {
            const [ltColumns] = await sequelize.query(`
                SHOW COLUMNS FROM loan_types
            `);
            console.log('Loan_types table columns:', ltColumns.map(col => col.Field));
        } catch (error) {
            console.log('loan_types table might not exist:', error.message);
        }

        // Fetch loan with all related data (without loan_types for now)
        const [loanResults] = await sequelize.query(`
            SELECT 
                l.*,
                c.first_name as client_first_name, 
                c.last_name as client_last_name,   
                c.client_number,
                c.gender as client_gender,
                c.mobile as client_mobile,
                c.email as client_email,
                c.address as client_address,       
                c.city as client_city,
                c.province_state as client_state,  
                u1.first_name as officer_first_name,
                u1.last_name as officer_last_name, 
                u1.employee_id as officer_employee_id,
                u2.first_name as approved_by_first_name,
                u2.last_name as approved_by_last_name,
                u3.first_name as disbursed_by_first_name,
                u3.last_name as disbursed_by_last_name
            FROM loans l
            JOIN clients c ON l.client_id = c.id               
            LEFT JOIN users u1 ON l.loan_officer_id = u1.id
            LEFT JOIN users u2 ON l.approved_by = u2.id
            LEFT JOIN users u3 ON l.disbursed_by = u3.id
            WHERE l.id = ?
        `, { replacements: [id] });

        if (!loanResults || loanResults.length === 0) {
            return res.status(404).json({
                success: false,
                message: 'Loan not found'
            });
        }

        const loan = loanResults[0];
        console.log('Loan data fetched:', {
            id: loan.id,
            loan_number: loan.loan_number,
            approval_date: loan.approval_date,
            disbursement_date: loan.disbursement_date,
            application_date: loan.application_date,
            created_at: loan.created_at
        });

        // Fetch loan schedule
        const [schedule] = await sequelize.query(`
            SELECT 
                ls.*,
                l.loan_number,
                l.loan_account,
                CONCAT(c.first_name, ' ', c.last_name) as client_name,
                CASE 
                    WHEN ls.due_date < CURDATE() AND (ls.status != 'paid' OR ls.status IS NULL) THEN 'overdue'
                    WHEN ls.due_date = CURDATE() AND (ls.status != 'paid' OR ls.status IS NULL) THEN 'due_today'
                    WHEN ls.status = 'paid' THEN 'paid'
                    ELSE 'pending'
                END as payment_status
            FROM loan_schedules ls
            JOIN loans l ON ls.loan_id = l.id                  
            JOIN clients c ON l.client_id = c.id               
            WHERE ls.loan_id = ?
            ORDER BY ls.installment_number ASC
        `, { replacements: [id] });

        console.log(`Found ${schedule.length} schedule entries for loan ${id}`);

        // Fetch repayments
        const [repayments] = await sequelize.query(`
            SELECT 
                r.id,
                r.loan_id,
                r.schedule_id,
                r.receipt_number,
                r.payment_date,
                r.amount_paid,
                r.principal_paid,
                r.interest_paid,
                r.penalty_paid,
                r.payment_method,
                r.reference_number,
                r.notes,
                r.status,
                r.created_at,
                r.updated_at,
                u.first_name as received_by_first_name,
                u.last_name as received_by_last_name,
                u.employee_id as received_by_employee_id
            FROM repayments r
            LEFT JOIN users u ON r.received_by = u.id
            WHERE r.loan_id = ?
            ORDER BY r.payment_date DESC, r.created_at DESC
        `, { replacements: [id] });

        console.log(`Found ${repayments.length} repayments for loan ${id}`);

        // Fetch documents
        const [documents] = await sequelize.query(`
            SELECT 
                lf.*,
                u.first_name as uploaded_by_name,
                u.last_name as uploaded_by_lastname
            FROM loan_files lf
            LEFT JOIN users u ON lf.uploaded_by = u.id
            WHERE lf.loan_id = ?
            ORDER BY lf.created_at DESC
        `, { replacements: [id] });

        console.log(`Found ${documents.length} documents for loan ${id}`);

        // Fetch comments (create table if not exists)
        let comments = [];
        try {
            await sequelize.query(`
                CREATE TABLE IF NOT EXISTS loan_comments (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    loan_id INT NOT NULL,
                    comment TEXT NOT NULL,
                    comment_type ENUM('general', 'loan_officer_note', 'client_interaction', 'approval_decision') DEFAULT 'general',
                    is_internal BOOLEAN DEFAULT TRUE,
                    priority ENUM('low', 'medium', 'high') DEFAULT 'medium',
                    created_by INT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    FOREIGN KEY (loan_id) REFERENCES loans(id) ON DELETE CASCADE,
                    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL,
                    INDEX idx_loan_comments_loan_id (loan_id),
                    INDEX idx_loan_comments_type (comment_type),
                    INDEX idx_loan_comments_created_at (created_at)
                )
            `);

            const [fetchedComments] = await sequelize.query(`
                SELECT 
                    lc.*,
                    u.first_name as created_by_name,
                    u.last_name as created_by_lastname
                FROM loan_comments lc
                LEFT JOIN users u ON lc.created_by = u.id
                WHERE lc.loan_id = ?
                ORDER BY lc.created_at DESC
            `, { replacements: [id] });

            comments = fetchedComments;
            console.log(`Found ${comments.length} comments for loan ${id}`);
        } catch (commentsError) {
            console.log('Comments table might not exist or error fetching:', commentsError.message);
        }

        // Calculate loan summary
        const totalPaid = repayments.reduce((sum, payment) => sum + parseFloat(payment.amount_paid || 0), 0);
        const totalScheduled = schedule.reduce((sum, installment) => sum + parseFloat(installment.total_amount || 0), 0);
        const remainingBalance = parseFloat(loan.loan_amount || 0) - totalPaid;

        // Format the response data
        const responseData = {
            loan: {
                // Basic loan info
                id: loan.id,
                loan_number: loan.loan_number,
                loan_account: loan.loan_account,
                loan_amount: parseFloat(loan.loan_amount || 0),
                interest_rate: parseFloat(loan.interest_rate || 0),
                term_months: parseInt(loan.term_months || 0),
                status: loan.status,

                // Dates - handle different possible column names
                application_date: loan.application_date || loan.created_at,
                approval_date: loan.approval_date || loan.approved_date || null,
                disbursement_date: loan.disbursement_date || loan.disbursed_date || null,
                maturity_date: loan.maturity_date || loan.due_date || null,

                // Calculated fields
                total_paid: totalPaid,
                remaining_balance: remainingBalance,
                total_scheduled: totalScheduled,

                // Client info
                client: {
                    id: loan.client_id,
                    first_name: loan.client_first_name,
                    last_name: loan.client_last_name,
                    client_number: loan.client_number,
                    gender: loan.client_gender,
                    mobile: loan.client_mobile,
                    email: loan.client_email,
                    address: loan.client_address,
                    city: loan.client_city,
                    state: loan.client_state
                },

                // Officer info
                loan_officer: loan.officer_first_name ? {
                    id: loan.loan_officer_id,
                    first_name: loan.officer_first_name,
                    last_name: loan.officer_last_name,
                    employee_id: loan.officer_employee_id
                } : null,

                // Approval info
                approved_by_user: loan.approved_by_first_name ? {
                    id: loan.approved_by,
                    first_name: loan.approved_by_first_name,
                    last_name: loan.approved_by_last_name
                } : null,

                // Disbursement info
                disbursed_by_user: loan.disbursed_by_first_name ? {
                    id: loan.disbursed_by,
                    first_name: loan.disbursed_by_first_name,
                    last_name: loan.disbursed_by_last_name
                } : null,

                // Loan type info
                loan_type: loan.loan_type_name ? {
                    name: loan.loan_type_name,
                    interest_rate: loan.loan_type_interest_rate
                } : null
            },

            schedule: schedule.map(item => ({
                id: item.id,
                installment_number: parseInt(item.installment_number || 0),
                due_date: item.due_date,
                principal_amount: parseFloat(item.principal_amount || 0),
                interest_amount: parseFloat(item.interest_amount || 0),
                total_amount: parseFloat(item.total_amount || 0),
                amount_paid: parseFloat(item.amount_paid || 0),
                balance: parseFloat(item.balance || 0),
                status: item.status,
                payment_status: item.payment_status
            })),

            repayments: repayments.map(payment => ({
                id: payment.id,
                receipt_number: payment.receipt_number,
                payment_date: payment.payment_date,
                amount_paid: parseFloat(payment.amount_paid || 0),
                principal_paid: parseFloat(payment.principal_paid || 0),
                interest_paid: parseFloat(payment.interest_paid || 0),
                penalty_paid: parseFloat(payment.penalty_paid || 0),
                payment_method: payment.payment_method,
                reference_number: payment.reference_number,
                notes: payment.notes,
                status: payment.status,
                received_by: payment.received_by_first_name ? {
                    first_name: payment.received_by_first_name,
                    last_name: payment.received_by_last_name,
                    employee_id: payment.received_by_employee_id
                } : null
            })),

            documents: documents.map(doc => ({
                id: doc.id,
                loan_id: doc.loan_id,
                file_name: doc.file_name,
                file_path: doc.file_path,
                file_size: doc.file_size,
                file_type: doc.file_type,
                mime_type: doc.mime_type,
                description: doc.description,
                status: doc.status,
                is_required: doc.is_required,
                uploaded_by: doc.uploaded_by,
                uploaded_by_name: doc.uploaded_by_name,
                uploaded_by_lastname: doc.uploaded_by_lastname,
                created_at: doc.created_at,
                updated_at: doc.updated_at
            })),

            comments: comments.map(comment => ({
                id: comment.id,
                loan_id: comment.loan_id,
                comment: comment.comment,
                comment_type: comment.comment_type,
                is_internal: comment.is_internal,
                priority: comment.priority,
                created_by: comment.created_by,
                created_by_name: comment.created_by_name,
                created_by_lastname: comment.created_by_lastname,
                created_at: comment.created_at,
                updated_at: comment.updated_at
            })),

            summary: {
                total_amount: parseFloat(loan.loan_amount || 0),
                total_paid: totalPaid,
                remaining_balance: remainingBalance,
                total_scheduled: totalScheduled,
                payment_progress: totalScheduled > 0 ? (totalPaid / totalScheduled * 100) : 0
            }
        };

        console.log('Response data summary:', {
            loan_id: responseData.loan.id,
            approval_date: responseData.loan.approval_date,
            disbursement_date: responseData.loan.disbursement_date,
            schedule_count: responseData.schedule.length,
            repayments_count: responseData.repayments.length,
            documents_count: responseData.documents.length,
            comments_count: responseData.comments.length
        });

        res.status(200).json({
            success: true,
            data: responseData
        });

    } catch (error) {
        console.error('Get loan details error:', error);
        res.status(500).json({
            success: false,
            message: 'Error fetching loan details',
            error: error.message
        });
    }
};

// Keep all other functions the same...
const addRepayment = async (req, res) => {
    try {
        const { loanId } = req.params;
        const repaymentData = req.body;

        repaymentData.loan_id = loanId;
        repaymentData.received_by = req.user.id;

        const [result] = await sequelize.query(`
            INSERT INTO repayments (
                loan_id, schedule_id, receipt_number, payment_date, 
                amount_paid, principal_paid, interest_paid, penalty_paid,
                payment_method, reference_number, notes, received_by, status
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        `, {
            replacements: [
                repaymentData.loan_id,
                repaymentData.schedule_id || null,
                repaymentData.receipt_number || null,
                repaymentData.payment_date,
                repaymentData.amount_paid,
                repaymentData.principal_paid || 0,
                repaymentData.interest_paid || 0,
                repaymentData.penalty_paid || 0,
                repaymentData.payment_method,
                repaymentData.reference_number || null,
                repaymentData.notes || null,
                repaymentData.received_by,
                repaymentData.status || 'completed'
            ]
        });

        res.status(201).json({
            success: true,
            data: { id: result.insertId, ...repaymentData },
            message: 'Repayment added successfully'
        });

    } catch (error) {
        console.error('Add repayment error:', error);
        res.status(500).json({
            success: false,
            message: 'Error adding repayment',
            error: error.message
        });
    }
};

const addComment = async (req, res) => {
    try {
        const { loanId } = req.params;
        const { comment, comment_type, is_internal, priority } = req.body;

        if (!comment || comment.trim() === '') {
            return res.status(400).json({
                success: false,
                message: 'Comment content is required'
            });
        }

        // First check if table exists, create if not
        try {
            await sequelize.query(`
                CREATE TABLE IF NOT EXISTS loan_comments (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    loan_id INT NOT NULL,
                    comment TEXT NOT NULL,
                    comment_type ENUM('general', 'loan_officer_note', 'client_interaction', 'approval_decision') DEFAULT 'general',
                    is_internal BOOLEAN DEFAULT TRUE,
                    priority ENUM('low', 'medium', 'high') DEFAULT 'medium',
                    created_by INT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    FOREIGN KEY (loan_id) REFERENCES loans(id) ON DELETE CASCADE,
                    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE SET NULL,
                    INDEX idx_loan_comments_loan_id (loan_id),
                    INDEX idx_loan_comments_type (comment_type),
                    INDEX idx_loan_comments_created_at (created_at)
                )
            `);
        } catch (tableError) {
            console.log('Table might already exist:', tableError.message);
        }

        // Insert comment into database
        const [result] = await sequelize.query(`
            INSERT INTO loan_comments (
                loan_id, 
                comment, 
                comment_type, 
                is_internal, 
                priority, 
                created_by, 
                created_at
            ) VALUES (?, ?, ?, ?, ?, ?, NOW())
        `, {
            replacements: [
                loanId,
                comment.trim(),
                comment_type || 'general',
                is_internal !== undefined ? is_internal : true,
                priority || 'medium',
                req.user.id
            ]
        });

        res.status(201).json({
            success: true,
            message: 'Comment added successfully',
            data: {
                id: result.insertId,
                loan_id: loanId,
                comment: comment.trim(),
                comment_type: comment_type || 'general',
                is_internal: is_internal || false,
                priority: priority || 'medium',
                created_by_name: req.user.first_name,
                created_by_lastname: req.user.last_name,
                created_at: new Date()
            }
        });
    } catch (error) {
        console.error('Add comment error:', error);
        res.status(500).json({
            success: false,
            message: 'Error adding comment',
            error: error.message
        });
    }
};

const generateLoanSchedule = async (req, res) => {
    try {
        const { loanId } = req.params;

        res.status(200).json({
            success: true,
            message: 'Schedule generated successfully'
        });

    } catch (error) {
        console.error('Generate schedule error:', error);
        res.status(500).json({
            success: false,
            message: 'Error generating schedule',
            error: error.message
        });
    }
};

const addCollateral = async (req, res) => {
    try {
        const {
            // Required fields
            collateral_type,
            product_name,
            register_date,
            value,
            
            // Status and status dates
            status,
            status_dates, // This will be an object with status dates
            
            // Linked loans (array of loan IDs)
            linked_loans,
            
            // Optional fields
            serial_number,
            model_name,
            model_number,
            colour,
            date_of_manufacture,
            condition_status,
            address,
            description,
            
            // Vehicle-specific fields
            registration_number,
            mileage,
            engine_number
        } = req.body;

        console.log('Received collateral data:', req.body);
        console.log('Received files:', req.files);

        // Parse status_dates if it's a string
        let parsedStatusDates = {};
        if (status_dates) {
            parsedStatusDates = typeof status_dates === 'string' 
                ? JSON.parse(status_dates) 
                : status_dates;
        }

        // Parse linked_loans if it's a string
        let parsedLinkedLoans = [];
        if (linked_loans) {
            parsedLinkedLoans = typeof linked_loans === 'string' 
                ? JSON.parse(linked_loans) 
                : linked_loans;
        }

        // Validate required fields
        if (!collateral_type || !product_name || !register_date || !value) {
            // Clean up uploaded files on validation error
            if (req.files) {
                deleteUploadedFiles(req.files);
            }
            return res.status(400).json({
                success: false,
                message: 'Missing required fields: collateral_type, product_name, register_date, and value are required'
            });
        }

        // Validate linked loans
        if (!parsedLinkedLoans || !Array.isArray(parsedLinkedLoans) || parsedLinkedLoans.length === 0) {
            // Clean up uploaded files on validation error
            if (req.files) {
                deleteUploadedFiles(req.files);
            }
            return res.status(400).json({
                success: false,
                message: 'At least one loan must be linked to the collateral'
            });
        }

        // Handle file uploads using your existing system
        let collateral_photo = null;
        let collateral_files = [];

        if (req.files) {
            if (req.files.collateral_photo && req.files.collateral_photo[0]) {
                collateral_photo = req.files.collateral_photo[0].filename;
            }
            if (req.files.collateral_files) {
                collateral_files = req.files.collateral_files.map(file => ({
                    filename: file.filename,
                    original_name: file.originalname,
                    size: file.size,
                    mimetype: file.mimetype
                }));
            }
        }

        // Start database transaction using sequelize (matching your pattern)
        const transaction = await sequelize.transaction();

        try {
            // Create collateral_loan_links table if it doesn't exist
            await sequelize.query(`
                CREATE TABLE IF NOT EXISTS collateral_loan_links (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    collateral_id INT,
                    loan_id INT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (collateral_id) REFERENCES loan_collateral(id) ON DELETE CASCADE,
                    FOREIGN KEY (loan_id) REFERENCES loans(id) ON DELETE CASCADE,
                    UNIQUE KEY unique_collateral_loan (collateral_id, loan_id)
                )
            `, { transaction });

            // Insert collateral record using the exact column order from your existing table
            await sequelize.query(`
                INSERT INTO loan_collateral (
                    loan_id, product_name, register_date, value, collateral_type,
                    description, estimated_value, current_value, location,
                    condition_status, status, status_date_deposited, 
                    status_date_with_borrower, status_date_returned, 
                    status_date_repossession_initiated, status_date_repossessed, 
                    status_date_under_auction, status_date_sold, status_date_lost,
                    serial_number, model_name, model_number, colour, 
                    date_of_manufacture, address, collateral_photo, 
                    collateral_files, registration_number, mileage, engine_number
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            `, {
                replacements: [
                    parsedLinkedLoans[0], // loan_id - Use first loan as primary loan_id
                    product_name, // product_name
                    register_date, // register_date
                    parseFloat(value), // value
                    collateral_type, // collateral_type
                    description || '', // description - provide empty string instead of null
                    parseFloat(value), // estimated_value = value
                    parseFloat(value), // current_value = value
                    address || null, // location (using address as location)
                    condition_status || 'Good', // condition_status
                    status || 'Deposited into Branch', // status
                    parsedStatusDates['Deposited into Branch'] || null, // status_date_deposited
                    parsedStatusDates['Collateral with Borrower'] || null, // status_date_with_borrower
                    parsedStatusDates['Returned to Borrower'] || null, // status_date_returned
                    parsedStatusDates['Repossession Initiated'] || null, // status_date_repossession_initiated
                    parsedStatusDates['Repossessed'] || null, // status_date_repossessed
                    parsedStatusDates['Under Auction'] || null, // status_date_under_auction
                    parsedStatusDates['Sold'] || null, // status_date_sold
                    parsedStatusDates['Lost'] || null, // status_date_lost
                    serial_number || null, // serial_number
                    model_name || null, // model_name
                    model_number || null, // model_number
                    colour || null, // colour
                    date_of_manufacture || null, // date_of_manufacture
                    address || null, // address
                    collateral_photo, // collateral_photo
                    JSON.stringify(collateral_files), // collateral_files
                    registration_number || null, // registration_number
                    mileage || null, // mileage
                    engine_number || null // engine_number
                ],
                transaction
            });

            // Get the inserted collateral ID using LAST_INSERT_ID()
            const [idResult] = await sequelize.query(`SELECT LAST_INSERT_ID() as id`, { transaction });
            const collateralId = idResult[0].id;
            
            console.log('Collateral inserted with ID:', collateralId);

            // Insert collateral-loan links for all linked loans
            for (const loanId of parsedLinkedLoans) {
                console.log('Inserting link for collateral:', collateralId, 'loan:', loanId);
                
                await sequelize.query(`
                    INSERT INTO collateral_loan_links (collateral_id, loan_id) 
                    VALUES (?, ?)
                `, {
                    replacements: [collateralId, parseInt(loanId)],
                    transaction
                });
            }

            // Commit transaction
            await transaction.commit();

            console.log('✅ Collateral added successfully:', collateralId);

            res.status(201).json({
                success: true,
                message: 'Collateral added successfully',
                data: {
                    collateral_id: collateralId,
                    linked_loans: parsedLinkedLoans,
                    collateral_photo: collateral_photo,
                    collateral_files: collateral_files.length,
                    uploaded_files: req.files ? Object.keys(req.files).length : 0
                }
            });

        } catch (dbError) {
            // Rollback transaction and clean up files on database error
            await transaction.rollback();
            if (req.files) {
                deleteUploadedFiles(req.files);
            }
            console.error('Database error in addCollateral:', dbError);
            throw dbError;
        }

    } catch (error) {
        console.error('Error adding collateral:', error);
        
        // Clean up uploaded files on any error
        if (req.files) {
            deleteUploadedFiles(req.files);
        }

        res.status(500).json({
            success: false,
            message: 'Error adding collateral',
            error: error.message
        });
    }
};


const getCollaterals = async (req, res) => {
    try {
        const { loanId } = req.params;

        console.log(`Fetching collaterals for loan ID: ${loanId}`);

        // Check if loan_collateral table exists
        const [tableExists] = await sequelize.query(`
            SELECT COUNT(*) as count 
            FROM information_schema.tables 
            WHERE table_schema = DATABASE() 
            AND table_name = 'loan_collateral'
        `);

        if (tableExists[0].count === 0) {
            console.log('loan_collateral table does not exist yet');
            return res.status(200).json({
                success: true,
                data: []
            });
        }

        // Fetch collaterals linked to this loan
        const [collaterals] = await sequelize.query(`
            SELECT 
                lc.*,
                GROUP_CONCAT(cll.loan_id) as linked_loan_ids,
                COUNT(cll.loan_id) as linked_loans_count
            FROM loan_collateral lc
            LEFT JOIN collateral_loan_links cll ON lc.id = cll.collateral_id
            WHERE lc.loan_id = ? OR cll.loan_id = ?
            GROUP BY lc.id
            ORDER BY lc.created_at DESC
        `, { replacements: [loanId, loanId] });

        // Parse collateral_files JSON for each collateral
        const formattedCollaterals = collaterals.map(collateral => ({
            ...collateral,
            collateral_files: collateral.collateral_files ? 
                JSON.parse(collateral.collateral_files) : [],
            linked_loan_ids: collateral.linked_loan_ids ? 
                collateral.linked_loan_ids.split(',').map(id => parseInt(id)) : []
        }));

        console.log(`Found ${formattedCollaterals.length} collaterals for loan ${loanId}`);

        res.status(200).json({
            success: true,
            data: formattedCollaterals
        });

    } catch (error) {
        console.error('Get collaterals error:', error);
        res.status(500).json({
            success: false,
            message: 'Error fetching collaterals',
            error: error.message
        });
    }
};




const addExpense = async (req, res) => {
    try {
        res.status(201).json({
            success: true,
            message: 'Expense added successfully'
        });
    } catch (error) {
        res.status(500).json({
            success: false,
            message: 'Error adding expense',
            error: error.message
        });
    }
};

const addOtherIncome = async (req, res) => {
    try {
        res.status(201).json({
            success: true,
            message: 'Other income added successfully'
        });
    } catch (error) {
        res.status(500).json({
            success: false,
            message: 'Error adding other income',
            error: error.message
        });
    }
};

const uploadFile = async (req, res) => {
    try {
        const { loanId } = req.params;
        const { document_type, description } = req.body;

        if (!req.file) {
            return res.status(400).json({
                success: false,
                message: 'No file uploaded'
            });
        }

        // Insert document record into database
        const [result] = await sequelize.query(`
            INSERT INTO loan_files (
                loan_id, 
                file_name, 
                file_path, 
                file_size, 
                file_type, 
                mime_type,
                description, 
                uploaded_by, 
                status,
                created_at
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'pending_review', NOW())
        `, {
            replacements: [
                loanId,
                req.file.originalname,
                req.file.path,
                req.file.size,
                document_type || 'application',
                req.file.mimetype,
                description || '',
                req.user.id
            ]
        });

        res.status(201).json({
            success: true,
            message: 'File uploaded successfully',
            data: {
                id: result.insertId,
                loan_id: loanId,
                file_name: req.file.originalname,
                file_size: req.file.size,
                file_type: document_type || 'application',
                mime_type: req.file.mimetype,
                description: description || '',
                status: 'pending_review',
                created_at: new Date()
            }
        });
    } catch (error) {
        console.error('Upload file error:', error);
        res.status(500).json({
            success: false,
            message: 'Error uploading file',
            error: error.message
        });
    }
};

const calculatePenalties = async (req, res) => {
    try {
        res.status(200).json({
            success: true,
            data: {
                penalties: 0
            }
        });
    } catch (error) {
        res.status(500).json({
            success: false,
            message: 'Error calculating penalties',
            error: error.message
        });
    }
};

const recalculateLoanBalances = async (req, res) => {
    try {
        res.status(200).json({
            success: true,
            message: 'Loan balances recalculated successfully'
        });
    } catch (error) {
        res.status(500).json({
            success: false,
            message: 'Error recalculating balances',
            error: error.message
        });
    }
};

// Get comments for a loan
const getComments = async (req, res) => {
    try {
        const { loanId } = req.params;

        const [comments] = await sequelize.query(`
            SELECT 
                lc.*,
                u.first_name as created_by_name,
                u.last_name as created_by_lastname
            FROM loan_comments lc
            LEFT JOIN users u ON lc.created_by = u.id
            WHERE lc.loan_id = ?
            ORDER BY lc.created_at DESC
        `, {
            replacements: [loanId]
        });

        res.status(200).json({
            success: true,
            data: comments
        });
    } catch (error) {
        console.error('Get comments error:', error);
        res.status(500).json({
            success: false,
            message: 'Error fetching comments',
            error: error.message
        });
    }
};


const getAllComments = async (req, res) => {
    try {
        const { page = 1, limit = 20, fromDate, toDate, search } = req.query;
        const offset = (page - 1) * limit;

        let whereClause = '';
        let replacements = [];

        // Add date filtering
        if (fromDate && toDate) {
            whereClause += ' WHERE DATE(lc.created_at) BETWEEN ? AND ?';
            replacements.push(fromDate, toDate);
        } else if (fromDate) {
            whereClause += ' WHERE DATE(lc.created_at) >= ?';
            replacements.push(fromDate);
        } else if (toDate) {
            whereClause += ' WHERE DATE(lc.created_at) <= ?';
            replacements.push(toDate);
        }

        // Add search filtering
        if (search) {
            const searchCondition = whereClause ? ' AND' : ' WHERE';
            whereClause += `${searchCondition} (lc.comment LIKE ? OR CONCAT(u.first_name, ' ', u.last_name) LIKE ? OR CONCAT(b.first_name, ' ', b.last_name) LIKE ? OR l.loan_number LIKE ?)`;
            const searchTerm = `%${search}%`;
            replacements.push(searchTerm, searchTerm, searchTerm, searchTerm);
        }

        const [comments] = await sequelize.query(`
            SELECT 
                lc.id,
                lc.loan_id,
                lc.comment,
                lc.comment_type,
                lc.priority,
                lc.is_internal,
                lc.created_at,
                DATE_FORMAT(lc.created_at, '%Y-%m-%d') as comment_date,
                DATE_FORMAT(lc.created_at, '%b %d, %Y') as formatted_date,
                u.first_name as created_by_name,
                u.last_name as created_by_lastname,
                CONCAT(u.first_name, ' ', u.last_name) as staff_name,
                l.loan_number,
                l.loan_account,
                l.applied_amount as loan_amount,
                CONCAT(b.first_name, ' ', b.last_name) as borrower_name,
                b.client_number,
                b.first_name as borrower_first_name,
                b.last_name as borrower_last_name
            FROM loan_comments lc
            LEFT JOIN users u ON lc.created_by = u.id
            LEFT JOIN loans l ON lc.loan_id = l.id
            LEFT JOIN clients b ON l.client_id = b.id
            ${whereClause}
            ORDER BY lc.created_at DESC
            LIMIT ? OFFSET ?
        `, {
            replacements: [...replacements, parseInt(limit), parseInt(offset)]
        });

        // Get total count for pagination
        const [countResult] = await sequelize.query(`
            SELECT COUNT(*) as total
            FROM loan_comments lc
            LEFT JOIN users u ON lc.created_by = u.id
            LEFT JOIN loans l ON lc.loan_id = l.id
            LEFT JOIN clients b ON l.borrower_id = b.id
            ${whereClause}
        `, {
            replacements: replacements.slice(0, -2) // Remove limit and offset from replacements
        });

        const total = countResult[0].total;
        const totalPages = Math.ceil(total / limit);

        res.status(200).json({
            success: true,
            data: {
                comments,
                pagination: {
                    current_page: parseInt(page),
                    total_pages: totalPages,
                    total_comments: total,
                    per_page: parseInt(limit)
                }
            }
        });
    } catch (error) {
        console.error('Get all comments error:', error);
        res.status(500).json({
            success: false,
            message: 'Error fetching comments',
            error: error.message
        });
    }
};
// Get documents for a loan
const getDocuments = async (req, res) => {
    try {
        const { loanId } = req.params;

        const [documents] = await sequelize.query(`
            SELECT 
                lf.*,
                u.first_name as uploaded_by_name,
                u.last_name as uploaded_by_lastname
            FROM loan_files lf
            LEFT JOIN users u ON lf.uploaded_by = u.id
            WHERE lf.loan_id = ?
            ORDER BY lf.created_at DESC
        `, {
            replacements: [loanId]
        });

        res.status(200).json({
            success: true,
            data: documents
        });
    } catch (error) {
        console.error('Get documents error:', error);
        res.status(500).json({
            success: false,
            message: 'Error fetching documents',
            error: error.message
        });
    }
};

// Delete a document
const deleteDocument = async (req, res) => {
    try {
        const { loanId, documentId } = req.params;

        // First get the document to delete the file
        const [document] = await sequelize.query(`
            SELECT file_path FROM loan_files 
            WHERE id = ? AND loan_id = ?
        `, {
            replacements: [documentId, loanId]
        });

        if (document.length === 0) {
            return res.status(404).json({
                success: false,
                message: 'Document not found'
            });
        }

        // Delete from database
        await sequelize.query(`
            DELETE FROM loan_files 
            WHERE id = ? AND loan_id = ?
        `, {
            replacements: [documentId, loanId]
        });

        // TODO: Delete actual file from filesystem
        // const fs = require('fs');
        // if (fs.existsSync(document[0].file_path)) {
        //     fs.unlinkSync(document[0].file_path);
        // }

        res.status(200).json({
            success: true,
            message: 'Document deleted successfully'
        });
    } catch (error) {
        console.error('Delete document error:', error);
        res.status(500).json({
            success: false,
            message: 'Error deleting document',
            error: error.message
        });
    }
};

// Download a document
const downloadDocument = async (req, res) => {
    try {
        const { loanId, documentId } = req.params;

        const [document] = await sequelize.query(`
            SELECT file_name, file_path FROM loan_files 
            WHERE id = ? AND loan_id = ?
        `, {
            replacements: [documentId, loanId]
        });

        if (document.length === 0) {
            return res.status(404).json({
                success: false,
                message: 'Document not found'
            });
        }

        const filePath = document[0].file_path;
        const fileName = document[0].file_name;

        // Set headers for file download
        res.setHeader('Content-Disposition', `attachment; filename="${fileName}"`);
        res.setHeader('Content-Type', 'application/octet-stream');

        // TODO: Stream the actual file
        // const fs = require('fs');
        // if (fs.existsSync(filePath)) {
        //     const fileStream = fs.createReadStream(filePath);
        //     fileStream.pipe(res);
        // } else {
        //     return res.status(404).json({
        //         success: false,
        //         message: 'File not found on disk'
        //     });
        // }

        // For now, return success
        res.status(200).json({
            success: true,
            message: 'Document download ready',
            data: { file_name: fileName }
        });

    } catch (error) {
        console.error('Download document error:', error);
        res.status(500).json({
            success: false,
            message: 'Error downloading document',
            error: error.message
        });
    }
};

// Update document status
const updateDocumentStatus = async (req, res) => {
    try {
        const { loanId, documentId } = req.params;
        const { status } = req.body;

        if (!['pending_review', 'approved', 'rejected'].includes(status)) {
            return res.status(400).json({
                success: false,
                message: 'Invalid status. Must be: pending_review, approved, or rejected'
            });
        }

        // Update document status
        await sequelize.query(`
            UPDATE loan_files 
            SET status = ?, updated_at = NOW()
            WHERE id = ? AND loan_id = ?
        `, {
            replacements: [status, documentId, loanId]
        });

        res.status(200).json({
            success: true,
            message: `Document ${status} successfully`
        });
    } catch (error) {
        console.error('Update document status error:', error);
        res.status(500).json({
            success: false,
            message: 'Error updating document status',
            error: error.message
        });
    }
};

// Get loan terms information
// Get loan terms information
// Get loan terms information
const getLoanTerms = async (req, res) => {
    try {
        const { id } = req.params;

        console.log(`Fetching loan terms for ID: ${id}`);

        // Fetch comprehensive loan terms data with correct column names from your tables
        const [loanResults] = await sequelize.query(`
            SELECT 
                l.*,
                c.first_name as client_first_name, 
                c.last_name as client_last_name,   
                c.client_number,
                c.gender as client_gender,
                c.mobile as client_mobile,
                c.email as client_email,
                c.address as client_address,       
                c.city as client_city,
                c.province_state as client_state,
                lt.name as loan_type_name,
                lt.code as loan_type_code,
                lt.description as loan_type_description,
                lt.category as loan_type_category,
                lt.nominal_interest_rate as loan_type_interest_rate,
                lt.interest_calculation_method as loan_type_interest_method,
                lt.default_frequency as loan_type_frequency,
                lt.currency as loan_type_currency,
                lt.min_term_days,
                lt.max_term_days,
                lt.min_term_months,
                lt.max_term_months,
                lt.min_amount as loan_type_min_amount,
                lt.max_amount as loan_type_max_amount,
                lt.application_fee_rate,
                lt.application_fee_fixed,
                lt.disbursement_fee_rate,
                lt.disbursement_fee_fixed,
                lt.management_fee_rate,
                lt.risk_premium_fee_rate,
                lt.late_payment_fee_rate,
                lt.late_payment_fee_type,
                lt.vat_applicable,
                lt.vat_rate,
                u1.first_name as officer_first_name,
                u1.last_name as officer_last_name, 
                u1.employee_id as officer_employee_id,
                u2.first_name as approved_by_first_name,
                u2.last_name as approved_by_last_name,
                u3.first_name as disbursed_by_first_name,
                u3.last_name as disbursed_by_last_name
            FROM loans l
            JOIN clients c ON l.client_id = c.id               
            LEFT JOIN loan_types lt ON l.loan_type = lt.id
            LEFT JOIN users u1 ON l.loan_officer_id = u1.id
            LEFT JOIN users u2 ON l.approved_by = u2.id
            LEFT JOIN users u3 ON l.disbursed_by = u3.id
            WHERE l.id = ?
        `, { replacements: [id] });

        if (!loanResults || loanResults.length === 0) {
            return res.status(404).json({
                success: false,
                message: 'Loan not found'
            });
        }

        const loan = loanResults[0];
        console.log('Loan data retrieved:', {
            id: loan.id,
            loan_number: loan.loan_number,
            applied_amount: loan.applied_amount,
            approved_amount: loan.approved_amount,
            disbursed_amount: loan.disbursed_amount,
            interest_rate: loan.interest_rate,
            loan_type: loan.loan_type_name,
            status: loan.status
        });

        // Helper functions
        const calculateDuration = (startDate, endDate) => {
            if (!startDate || !endDate) return null;
            const start = new Date(startDate);
            const end = new Date(endDate);
            const diffTime = Math.abs(end - start);
            const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
            return diffDays;
        };

        const calculateAPR = (interestRate, frequency) => {
            if (!interestRate) return null;
            const rate = parseFloat(interestRate);

            switch (frequency) {
                case 'daily':
                    return (rate * 365).toFixed(2);
                case 'weekly':
                    return (rate * 52).toFixed(2);
                case 'monthly':
                    return (rate * 12).toFixed(2);
                case 'quarterly':
                    return (rate * 4).toFixed(2);
                default:
                    return rate.toFixed(2);
            }
        };

        const formatCurrency = (amount, currency = null) => {
            const curr = currency || loan.loan_type_currency || 'RWF';
            if (!amount) return `${curr} 0.00`;
            return `${curr} ${parseFloat(amount).toLocaleString('en-US', {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            })}`;
        };

        const formatDate = (date) => {
            if (!date) return null;
            return new Date(date).toLocaleDateString('en-GB'); // DD/MM/YYYY format
        };

        const formatDateTime = (date) => {
            if (!date) return null;
            return new Date(date).toLocaleString('en-GB', {
                day: '2-digit',
                month: '2-digit',
                year: 'numeric',
                hour: '2-digit',
                minute: '2-digit',
                hour12: true
            });
        };

        const getRepaymentCycle = (frequency) => {
            switch (frequency) {
                case 'daily': return 'Daily';
                case 'weekly': return 'Weekly';
                case 'bi_weekly': return 'Bi-Weekly';
                case 'monthly': return 'Monthly';
                case 'quarterly': return 'Quarterly';
                case 'lump_sum': return 'Lump Sum';
                default: return 'Monthly';
            }
        };

        const getInterestMethod = (method) => {
            switch (method) {
                case 'flat': return 'Flat Rate';
                case 'reducing_balance': return 'Reducing Balance';
                case 'compound': return 'Compound Interest';
                default: return 'Flat Rate';
            }
        };

        const getPerformanceClass = (perfClass) => {
            switch (perfClass) {
                case 'performing': return 'Performing';
                case 'watch': return 'Watch';
                case 'substandard': return 'Substandard';
                case 'doubtful': return 'Doubtful';
                case 'loss': return 'Loss';
                default: return 'Performing';
            }
        };

        const getCollateralType = (collType) => {
            switch (collType) {
                case 'immovable_assets': return 'Immovable Assets';
                case 'movable_assets': return 'Movable Assets';
                case 'guarantor': return 'Guarantor';
                case 'none': return 'None';
                default: return 'None';
            }
        };

        // Get loan amounts - your table has applied_amount, approved_amount, disbursed_amount
        const appliedAmount = loan.applied_amount || 0;
        const approvedAmount = loan.approved_amount || appliedAmount;
        const disbursedAmount = loan.disbursed_amount || approvedAmount;

        // Get interest rate from loan table
        const interestRate = loan.interest_rate || loan.loan_type_interest_rate || 0;

        // Get repayment frequency
        const repaymentFreq = loan.repayment_frequency || loan.loan_type_frequency || 'monthly';

        // Get interest calculation method
        const interestMethod = loan.interest_rate_method || loan.loan_type_interest_method || 'reducing_balance';

        // Calculate loan duration
        const loanDuration = calculateDuration(
            loan.disbursement_date || loan.application_date,
            loan.maturity_date
        );

        // Calculate nominal APR
        const nominalAPR = calculateAPR(interestRate, repaymentFreq);

        // Format interest display
        const formatInterestDisplay = () => {
            const rate = parseFloat(interestRate);
            const cycle = getRepaymentCycle(repaymentFreq);
            const apr = nominalAPR ? ` (Nominal APR: ${nominalAPR}%)` : '';

            if (repaymentFreq === 'daily') {
                return `${rate}%/Day${apr}`;
            } else {
                return `${rate}%/${cycle}${apr}`;
            }
        };

        // Calculate total fees if applicable
        const calculateTotalFees = () => {
            let totalFees = 0;
            const amount = parseFloat(disbursedAmount);

            // Application fee
            if (loan.application_fee_rate) {
                totalFees += amount * parseFloat(loan.application_fee_rate);
            }
            if (loan.application_fee_fixed) {
                totalFees += parseFloat(loan.application_fee_fixed);
            }

            // Disbursement fee
            if (loan.disbursement_fee_rate) {
                totalFees += amount * parseFloat(loan.disbursement_fee_rate);
            }
            if (loan.disbursement_fee_fixed) {
                totalFees += parseFloat(loan.disbursement_fee_fixed);
            }

            // Management fee
            if (loan.management_fee_rate) {
                totalFees += amount * parseFloat(loan.management_fee_rate);
            }

            return totalFees;
        };

        // Format the loan terms response using your actual column names
        const loanTermsData = {
            // Basic loan information
            status: loan.status ? loan.status.charAt(0).toUpperCase() + loan.status.slice(1) : 'Pending',
            applicationId: loan.loan_number || loan.id.toString(),
            loanNumber: loan.loan_number || `LN${loan.id.toString().padStart(6, '0')}`,
            loanAccount: loan.loan_account || '',
            product: loan.loan_type_name || 'Standard Loan',
            productCode: loan.loan_type_code || '',
            productCategory: loan.loan_type_category || 'loan',
            reminders: 'None', // This would come from a reminders system if implemented

            // Financial details
            disbursedBy: 'Cash', // You might want to add this field to your loans table
            appliedAmount: formatCurrency(appliedAmount),
            approvedAmount: formatCurrency(approvedAmount),
            principalAmount: formatCurrency(disbursedAmount),
            releaseDate: formatDate(loan.disbursement_date),
            interestMethod: getInterestMethod(interestMethod),
            interest: formatInterestDisplay(),
            duration: loanDuration ? `${loanDuration} Days` : `${loan.loan_term_months || 0} Months`,
            repaymentCycle: getRepaymentCycle(repaymentFreq),
            numberOfRepayments: loan.total_installments || loan.loan_term_months || '0',
            decimalPlaces: 'Round Off to 2 Decimal Places',
            interestStartDate: formatDate(loan.disbursement_date || loan.first_payment_date),

            // Loan performance and balances
            performanceClass: getPerformanceClass(loan.performance_class),
            loanBalance: formatCurrency(loan.loan_balance),
            principalBalance: formatCurrency(loan.principal_balance),
            interestBalance: formatCurrency(loan.interest_balance),
            arrearsPrincipal: formatCurrency(loan.arrears_principal),
            arrearsInterest: formatCurrency(loan.arrears_interest),
            daysInArrears: loan.days_in_arrears || 0,
            arrearsStartDate: formatDate(loan.arrears_start_date),

            // Installment information
            installmentAmount: formatCurrency(loan.installment_amount),
            totalInstallments: loan.total_installments || 0,
            installmentsPaid: loan.installments_paid || 0,
            installmentsOutstanding: loan.installments_outstanding || 0,
            installmentsInArrears: loan.installments_in_arrears || 0,

            // Collateral information
            collateralType: getCollateralType(loan.collateral_type),
            collateralDescription: loan.collateral_description || 'None',
            collateralValue: formatCurrency(loan.collateral_value),

            // Fees information from loan type
            applicationFee: loan.application_fee_rate ?
                `${(parseFloat(loan.application_fee_rate) * 100).toFixed(2)}% of loan amount` :
                (loan.application_fee_fixed ? formatCurrency(loan.application_fee_fixed) : 'None'),
            disbursementFee: loan.disbursement_fee_rate ?
                `${(parseFloat(loan.disbursement_fee_rate) * 100).toFixed(2)}% of loan amount` :
                (loan.disbursement_fee_fixed ? formatCurrency(loan.disbursement_fee_fixed) : 'None'),
            managementFee: loan.management_fee_rate ?
                `${(parseFloat(loan.management_fee_rate) * 100).toFixed(2)}% of loan amount` : 'None',
            latePaymentFee: loan.late_payment_fee_rate ?
                `${(parseFloat(loan.late_payment_fee_rate) * 100).toFixed(2)}% ${loan.late_payment_fee_type || 'daily'}` : 'None',
            vatApplicable: loan.vat_applicable ? 'Yes' : 'No',
            vatRate: loan.vat_rate ? `${(parseFloat(loan.vat_rate) * 100).toFixed(2)}%` : '0%',

            // Description
            description: loan.loan_purpose || loan.loan_type_description || 'None',
            economicSector: loan.economic_sector || 'Other',
            notes: loan.notes || 'None',

            // Accounting
            sourceOfPrincipal: 'Cash', // You might want to add this field
            branch: loan.branch || 'Main Branch',

            // Loan type limits
            loanTypeLimits: {
                minAmount: loan.loan_type_min_amount ? formatCurrency(loan.loan_type_min_amount) : 'Not specified',
                maxAmount: loan.loan_type_max_amount ? formatCurrency(loan.loan_type_max_amount) : 'Not specified',
                minTermDays: loan.min_term_days || 'Not specified',
                maxTermDays: loan.max_term_days || 'Not specified',
                minTermMonths: loan.min_term_months || 'Not specified',
                maxTermMonths: loan.max_term_months || 'Not specified'
            },

            // Dates and history
            applicationDate: formatDateTime(loan.application_date),
            approvalDate: formatDateTime(loan.approval_date),
            disbursementDate: formatDateTime(loan.disbursement_date),
            maturityDate: formatDate(loan.maturity_date),
            irstPaymentDate: formatDate(loan.first_payment_date),
            lastPaymentDate: formatDate(loan.last_payment_date),
            openDate: formatDateTime(loan.disbursement_date || loan.application_date),
            addedDate: formatDateTime(loan.created_at),
            lastEditedDate: formatDateTime(loan.updated_at || loan.created_at),
            lastEditedBy: 'System', // You might want to track who last updated the loan

            // Staff information
            loanOfficer: loan.officer_first_name ? {
                name: `${loan.officer_first_name} ${loan.officer_last_name}`,
                employeeId: loan.officer_employee_id
            } : null,

            approvedBy: loan.approved_by_first_name ? {
                name: `${loan.approved_by_first_name} ${loan.approved_by_last_name}`,
                date: formatDate(loan.approval_date)
            } : null,

            disbursedByUser: loan.disbursed_by_first_name ? {
                name: `${loan.disbursed_by_first_name} ${loan.disbursed_by_last_name}`,
                date: formatDate(loan.disbursement_date)
            } : null,

            // Client information
            client: {
                name: `${loan.client_first_name} ${loan.client_last_name}`,
                clientNumber: loan.client_number,
                mobile: loan.client_mobile,
                email: loan.client_email,
                address: loan.client_address,
                city: loan.client_city,
                state: loan.client_state,
                gender: loan.client_gender
            },

            // Raw data for additional processing
            rawData: {
                appliedAmount: parseFloat(appliedAmount),
                approvedAmount: parseFloat(approvedAmount),
                disbursedAmount: parseFloat(disbursedAmount),
                interestRate: parseFloat(interestRate),
                termMonths: parseInt(loan.loan_term_months || 0),
                applicationDate: loan.application_date,
                approvalDate: loan.approval_date,
                disbursementDate: loan.disbursement_date,
                maturityDate: loan.maturity_date,
                totalFees: calculateTotalFees(),
                currency: loan.loan_type_currency || 'RWF',
                loanTypeId: loan.loan_type,
                clientId: loan.client_id,
                loanOfficerId: loan.loan_officer_id,
                borrowerId: loan.borrower_id,
                loanBalance: parseFloat(loan.loan_balance || 0),
                principalBalance: parseFloat(loan.principal_balance || 0),
                interestBalance: parseFloat(loan.interest_balance || 0),
                arrearsPrincipal: parseFloat(loan.arrears_principal || 0),
                arrearsInterest: parseFloat(loan.arrears_interest || 0),
                daysInArrears: parseInt(loan.days_in_arrears || 0),
                installmentsPaid: parseInt(loan.installments_paid || 0),
                installmentsOutstanding: parseInt(loan.installments_outstanding || 0),
                installmentsInArrears: parseInt(loan.installments_in_arrears || 0)
            }
        };

        console.log('Loan terms data prepared successfully for loan:', loan.loan_number);

        res.status(200).json({
            success: true,
            data: loanTermsData
        });

    } catch (error) {
        console.error('Get loan terms error:', error);
        res.status(500).json({
            success: false,
            message: 'Error fetching loan terms',
            error: error.message
        });
    }
};

module.exports = {
    getLoanDetails,
    getLoanTerms,
    addRepayment,
    addComment,
    getComments,
    getAllComments,
    getDocuments,
    deleteDocument,
    downloadDocument,
    updateDocumentStatus,
    generateLoanSchedule,
    addCollateral,
    getCollaterals,
    addExpense,
    addOtherIncome,
    uploadFile,
    calculatePenalties,
    recalculateLoanBalances
};
