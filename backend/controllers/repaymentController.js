const { sequelize } = require('../config/database');
const { QueryTypes } = require('sequelize');

// Record a new payment
const recordPayment = async (req, res) => {
    console.log('Full request body:', req.body);

    // Handle both camelCase and snake_case parameter names
    const loanId = req.body.loan_id || req.body.loanId;
    const amountPaid = req.body.amount_paid || req.body.amount;
    const paymentMethod = req.body.payment_method || req.body.paymentMethod;
    const paymentDate = req.body.payment_date || req.body.paymentDate;
    const receivedBy = req.body.received_by || req.body.receivedBy;
    const notes = req.body.notes;

    console.log('Extracted parameters:', {
        loanId,
        amountPaid,
        paymentMethod,
        paymentDate,
        receivedBy,
        notes
    });

    if (!loanId || !amountPaid || !paymentMethod) {
        return res.status(400).json({ 
            success: false, 
            message: 'Loan ID, amount, and payment method are required.',
            received: { 
                loanId, 
                amountPaid, 
                paymentMethod,
                originalBody: req.body
            }
        });
    }

    let t;
    try {
        // Start a transaction
        t = await sequelize.transaction();

        // 1. Fetch loan details
        const [loan] = await sequelize.query(`
            SELECT 
                l.id, l.loan_number, l.client_id, l.disbursed_amount, l.interest_rate,
                l.loan_balance, l.principal_balance, l.interest_balance,
                l.installments_paid, l.installments_outstanding, l.status
            FROM loans l
            WHERE l.id = ?
            FOR UPDATE
        `, { replacements: [loanId], type: QueryTypes.SELECT, transaction: t });

        if (!loan) {
            await t.rollback();
            return res.status(404).json({ success: false, message: 'Loan not found.' });
        }

        console.log('Found loan:', loan);

        // 2. Get pending installments from loan schedule
        const pendingInstallments = await sequelize.query(`
            SELECT 
                id, installment_number, principal_due, interest_due, 
                fees_due, total_due, principal_paid, interest_paid, 
                fees_paid, total_paid, due_date, status, penalty_amount,
                balance_after
            FROM loan_schedules
            WHERE loan_id = ? AND status IN ('pending', 'overdue', 'partial')
            ORDER BY due_date ASC, installment_number ASC
            FOR UPDATE
        `, { replacements: [loanId], type: QueryTypes.SELECT, transaction: t });

        console.log('Found installments:', pendingInstallments.length);

        if (pendingInstallments.length === 0) {
            await t.rollback();
            return res.status(400).json({ 
                success: false, 
                message: 'No pending installments found for this loan.' 
            });
        }

        // 3. Apply payment to installments
        let remainingAmount = parseFloat(amountPaid);
        let installmentsPaid = [];
        let totalPrincipalPaid = 0;
        let totalInterestPaid = 0;
        let totalPenaltyPaid = 0;
        let scheduleId = null;

        console.log('Starting payment allocation. Total amount:', remainingAmount);

        for (const installment of pendingInstallments) {
            if (remainingAmount <= 0) break;

            if (!scheduleId) {
                scheduleId = installment.id;
            }

            const principalDue = parseFloat(installment.principal_due) - parseFloat(installment.principal_paid || 0);
            const interestDue = parseFloat(installment.interest_due) - parseFloat(installment.interest_paid || 0);
            const feesDue = parseFloat(installment.fees_due || 0) - parseFloat(installment.fees_paid || 0);
            const penaltyDue = parseFloat(installment.penalty_amount || 0);
            
            const totalDue = principalDue + interestDue + feesDue + penaltyDue;

            console.log(`Installment ${installment.installment_number}:`, {
                principalDue, interestDue, feesDue, penaltyDue, totalDue,
                currentBalanceAfter: installment.balance_after
            });

            if (totalDue <= 0) continue;

            let paymentForThisInstallment = Math.min(remainingAmount, totalDue);
            
            // Allocate payment: penalties/fees first, then interest, then principal
            let penaltyPayment = Math.min(paymentForThisInstallment, feesDue + penaltyDue);
            paymentForThisInstallment -= penaltyPayment;
            
            let interestPayment = Math.min(paymentForThisInstallment, interestDue);
            paymentForThisInstallment -= interestPayment;
            
            let principalPayment = paymentForThisInstallment;

            console.log('Payment allocation for installment:', {
                penaltyPayment, interestPayment, principalPayment
            });

            // Update installment
            const newPrincipalPaid = parseFloat(installment.principal_paid || 0) + principalPayment;
            const newInterestPaid = parseFloat(installment.interest_paid || 0) + interestPayment;
            const newFeesPaid = parseFloat(installment.fees_paid || 0) + penaltyPayment;
            const newTotalPaid = newPrincipalPaid + newInterestPaid + newFeesPaid;

            // Fix the balance_after calculation - handle null/undefined values
            const currentBalanceAfter = parseFloat(installment.balance_after || 0);
            const paymentApplied = principalPayment + interestPayment + penaltyPayment;
            const newBalanceAfter = Math.max(0, currentBalanceAfter - paymentApplied);

            console.log('Balance calculation:', {
                currentBalanceAfter,
                paymentApplied,
                newBalanceAfter
            });

            let installmentStatus = 'pending';
            const totalInstallmentDue = parseFloat(installment.total_due) + penaltyDue;
            
            if (newTotalPaid >= totalInstallmentDue) {
                installmentStatus = 'paid';
            } else if (newTotalPaid > 0) {
                installmentStatus = 'partial';
            }

            // Use parameterized query to avoid NaN issues
            await sequelize.query(`
                UPDATE loan_schedules 
                SET 
                    principal_paid = ?,
                    interest_paid = ?,
                    fees_paid = ?,
                    total_paid = ?,
                    balance_after = ?,
                    status = ?,
                    payment_date = ?,
                    updated_at = NOW()
                WHERE id = ?
            `, { 
                replacements: [
                    newPrincipalPaid, 
                    newInterestPaid, 
                    newFeesPaid,
                    newTotalPaid, 
                    newBalanceAfter, 
                    installmentStatus, 
                    paymentDate || new Date(), 
                    installment.id
                ], 
                type: QueryTypes.UPDATE, 
                transaction: t 
            });

            totalPrincipalPaid += principalPayment;
            totalInterestPaid += interestPayment;
            totalPenaltyPaid += penaltyPayment;

            installmentsPaid.push({
                installment_id: installment.id,
                installment_number: installment.installment_number,
                amount_applied: paymentApplied,
                principal_paid: principalPayment,
                interest_paid: interestPayment,
                penalty_paid: penaltyPayment,
                status: installmentStatus
            });

            remainingAmount -= paymentApplied;
        }

        console.log('Final payment allocation:', {
            totalPrincipalPaid,
            totalInterestPaid,
            totalPenaltyPaid
        });

        // 4. Update loan summary - Fix the query result handling
        const scheduleStatsResult = await sequelize.query(`
            SELECT 
                COUNT(*) as total_installments,
                SUM(CASE WHEN status = 'paid' THEN 1 ELSE 0 END) as paid_installments,
                SUM(CASE WHEN status IN ('pending', 'overdue', 'partial') THEN 1 ELSE 0 END) as outstanding_installments,
                SUM(COALESCE(principal_paid, 0)) as total_principal_paid,
                SUM(COALESCE(interest_paid, 0)) as total_interest_paid,
                SUM(COALESCE(fees_paid, 0)) as total_fees_paid,
                SUM(COALESCE(total_paid, 0)) as total_amount_paid,
                SUM(COALESCE(principal_due, 0) - COALESCE(principal_paid, 0)) as remaining_principal,
                SUM(COALESCE(interest_due, 0) - COALESCE(interest_paid, 0)) as remaining_interest,
                SUM(COALESCE(fees_due, 0) - COALESCE(fees_paid, 0)) as remaining_fees
            FROM loan_schedules 
            WHERE loan_id = ?
        `, { replacements: [loanId], type: QueryTypes.SELECT, transaction: t });

        console.log('Schedule stats result:', scheduleStatsResult);

        // Handle the case where the query might return an empty array or undefined
        const stats = scheduleStatsResult && scheduleStatsResult.length > 0 ? scheduleStatsResult[0] : {
            total_installments: 0,
            paid_installments: 0,
            outstanding_installments: 0,
            total_principal_paid: 0,
            total_interest_paid: 0,
            total_fees_paid: 0,
            total_amount_paid: 0,
            remaining_principal: 0,
            remaining_interest: 0,
            remaining_fees: 0
        };

        console.log('Processed stats:', stats);

        const newLoanBalance = parseFloat(stats.remaining_principal || 0) + parseFloat(stats.remaining_interest || 0) + parseFloat(stats.remaining_fees || 0);
        
        let loanStatus = loan.status;
        if (stats.outstanding_installments == 0) {
            loanStatus = 'completed';
        } else if (stats.paid_installments > 0) {
            loanStatus = 'active';
        }

        await sequelize.query(`
            UPDATE loans 
            SET 
                loan_balance = ?,
                principal_balance = ?,
                interest_balance = ?,
                installments_paid = ?,
                installments_outstanding = ?,
                last_payment_date = ?,
                status = ?,
                updated_at = NOW()
            WHERE id = ?
        `, { 
            replacements: [
                newLoanBalance,
                stats.remaining_principal || 0,
                stats.remaining_interest || 0,
                stats.paid_installments || 0,
                stats.outstanding_installments || 0,
                paymentDate || new Date(),
                loanStatus,
                loanId
            ], 
            type: QueryTypes.UPDATE, 
            transaction: t 
        });

        // 5. Record the repayment
        const repaymentResult = await sequelize.query(`
            INSERT INTO repayments (
                loan_id, schedule_id, receipt_number, payment_date, amount_paid,
                principal_paid, interest_paid, penalty_paid, payment_method,
                reference_number, received_by, notes, status, created_at, updated_at
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())
        `, {
            replacements: [
                loanId,
                scheduleId,
                `REC-${Date.now()}`,
                paymentDate || new Date(),
                parseFloat(amountPaid),
                parseFloat(totalPrincipalPaid) || 0,
                parseFloat(totalInterestPaid) || 0,
                parseFloat(totalPenaltyPaid) || 0,
                paymentMethod,
                null, // reference_number
                receivedBy || req.user?.id || 1,
                notes || '',
                'confirmed'
            ],
            type: QueryTypes.INSERT, 
            transaction: t
        });

        console.log('Repayment recorded:', repaymentResult);

        await t.commit();

        res.status(200).json({
            success: true,
            message: 'Payment recorded successfully',
            data: { 
                repaymentId: repaymentResult[0],
                installmentsPaid: installmentsPaid,
                totalApplied: parseFloat(amountPaid),
                principalPaid: totalPrincipalPaid,
                interestPaid: totalInterestPaid,
                penaltyPaid: totalPenaltyPaid,
                newLoanBalance: newLoanBalance,
                loanStatus: loanStatus
            }
        });

    } catch (error) {
        console.error('Error recording payment:', error);
        if (t) await t.rollback();
        res.status(500).json({
            success: false,
            message: 'Failed to record payment',
            error: error.message
        });
    }
};









// Get repayments for a loan
const getLoanRepayments = async (req, res) => {
    try {
        const { loanId } = req.params;
        const [repayments] = await sequelize.query(`
            SELECT * FROM repayments WHERE loan_id = ? ORDER BY payment_date DESC, created_at DESC
        `, { replacements: [loanId], type: QueryTypes.SELECT });

        res.status(200).json({ success: true, data: repayments });
    } catch (error) {
        console.error('Error fetching loan repayments:', error);
        res.status(500).json({ success: false, message: 'Error fetching loan repayments', error: error.message });
    }
};

const getRepayments = async (req, res) => {
    try {
        const {
            loanId,
            clientId,
            method,
            status,
            startDate,
            endDate,
            page = 1,
            limit = 10,
            search = '',
            paymentMethod = ''
        } = req.query;

        console.log('getRepayments called by user:', req.user);
        console.log('Query params:', req.query);

        let query = `
            SELECT 
                r.id,
                r.loan_id,
                r.receipt_number,
                r.amount_paid,
                r.principal_paid,
                r.interest_paid,
                r.penalty_paid,
                r.payment_method,
                r.payment_date,
                r.status,
                r.notes,
                r.received_by,
                r.created_at,
                r.updated_at,
                l.loan_number,
                l.loan_account,
                CONCAT(c.first_name, ' ', c.last_name) as client_name,
                c.mobile as client_mobile,
                c.email as client_email
            FROM repayments r
            JOIN loans l ON r.loan_id = l.id
            JOIN clients c ON l.client_id = c.id 
            WHERE 1=1
        `;

        const replacements = [];

        // Role-based filtering
        if (req.user.role === 'loan-officer' || req.user.role === 'loan_officer') {
            query += ` AND l.loan_officer_id = ?`;
            replacements.push(req.user.userId || req.user.id);
        }

        // Apply filters
        if (loanId) {
            query += ` AND r.loan_id = ?`;
            replacements.push(loanId);
        }

        if (clientId) {
            query += ` AND l.client_id = ?`;
            replacements.push(clientId);
        }

        if (method || paymentMethod) {
            query += ` AND r.payment_method = ?`;
            replacements.push(method || paymentMethod);
        }

        if (status) {
            query += ` AND r.status = ?`;
            replacements.push(status);
        }

        if (startDate) {
            query += ` AND DATE(r.payment_date) >= ?`;
            replacements.push(startDate);
        }

        if (endDate) {
            query += ` AND DATE(r.payment_date) <= ?`;
            replacements.push(endDate);
        }

        // Search functionality
        if (search) {
            query += ` AND (
                l.loan_number ILIKE ? OR 
                l.loan_account ILIKE ? OR 
                CONCAT(c.first_name, ' ', c.last_name) ILIKE ? OR
                r.receipt_number ILIKE ?
            )`;
            const searchTerm = `%${search}%`;
            replacements.push(searchTerm, searchTerm, searchTerm, searchTerm);
        }

        // Get total count for pagination
        const countQuery = query.replace(
            /SELECT r\.id,.*?FROM/s,
            'SELECT COUNT(r.id) as total FROM'
        );

        console.log('Count query:', countQuery);
        console.log('Count replacements:', replacements);

        const [countResult] = await sequelize.query(countQuery, {
            replacements,
            type: sequelize.QueryTypes.SELECT
        });

        const total = parseInt(countResult[0]?.total || 0);

        // Add pagination and ordering
        query += ` ORDER BY r.payment_date DESC, r.created_at DESC LIMIT ? OFFSET ?`;
        replacements.push(parseInt(limit));
        replacements.push((parseInt(page) - 1) * parseInt(limit));

        console.log('Final query:', query);
        console.log('Final replacements:', replacements);

        const repayments = await sequelize.query(query, {
            replacements,
            type: sequelize.QueryTypes.SELECT
        });

        console.log(`Found ${repayments.length} repayments out of ${total} total`);
        console.log('Sample repayment:', repayments[0]);

        // Ensure we return the correct structure
        const responseData = {
            repayments: Array.isArray(repayments) ? repayments : [],
            pagination: {
                total: total,
                page: parseInt(page),
                limit: parseInt(limit),
                pages: Math.ceil(total / parseInt(limit)),
                currentPage: parseInt(page)
            }
        };

        console.log('Sending response:', responseData);

        res.status(200).json({
            success: true,
            data: responseData
        });
    } catch (error) {
        console.error('Error fetching repayments:', error);
        res.status(500).json({
            success: false,
            message: 'Error fetching repayments',
            error: error.message,
            data: {
                repayments: [],
                pagination: {
                    total: 0,
                    page: 1,
                    limit: 10,
                    pages: 0,
                    currentPage: 1
                }
            }
        });
    }
};



// Get a single repayment by ID (existing function, ensure it's working)
const getRepayment = async (req, res) => {
    try {
        const { id } = req.params;
        const [repayment] = await sequelize.query(`
            SELECT r.*, l.loan_number, c.first_name, c.last_name
            FROM repayments r
            JOIN loans l ON r.loan_id = l.id
            JOIN clients c ON l.client_id = c.id
            WHERE r.id = ?
        `, { replacements: [id], type: QueryTypes.SELECT });

        if (!repayment || repayment.length === 0) {
            return res.status(404).json({ success: false, message: 'Repayment not found' });
        }

        res.status(200).json({ success: true, data: repayment[0] });
    } catch (error) {
        console.error('Error fetching repayment:', error);
        res.status(500).json({ success: false, message: 'Error fetching repayment', error: error.message });
    }
};

module.exports = {
    recordPayment,
    getLoanRepayments,
    getRepayments,
    getRepayment
};
