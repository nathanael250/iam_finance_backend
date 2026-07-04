const { sequelize } = require('../config/database');
const { QueryTypes } = require('sequelize');

const getPendingDues = async (req, res) => {
    try {
        const { loanId } = req.params;
        
        console.log('Fetching pending dues for loan ID:', loanId);

        // Get loan details with client information
        const loanResults = await sequelize.query(`
            SELECT 
                l.id,
                l.loan_number,
                l.loan_account,
                l.client_id,
                l.borrower_id,
                l.loan_type,
                l.loan_purpose,
                l.economic_sector,
                l.applied_amount,
                l.approved_amount,
                l.disbursed_amount,
                l.interest_rate,
                l.interest_rate_method,
                l.loan_term_months,
                l.maturity_date,
                l.repayment_frequency,
                l.installment_amount,
                l.total_installments,
                l.installments_paid,
                l.installments_outstanding,
                l.installments_in_arrears,
                l.loan_balance,
                l.principal_balance,
                l.interest_balance,
                l.arrears_principal,
                l.arrears_interest,
                l.performance_class,
                l.arrears_start_date,
                l.days_in_arrears,
                l.collateral_type,
                l.collateral_description,
                l.collateral_value,
                l.status,
                l.loan_officer_id,
                l.branch,
                l.approved_by,
                l.disbursed_by,
                l.application_date,
                l.approval_date,
                l.disbursement_date,
                l.first_payment_date,
                l.last_payment_date,
                l.notes,
                l.created_at,
                l.updated_at,
                c.first_name,
                c.last_name,
                c.client_number,
                c.mobile as client_mobile,
                c.email as client_email,
                c.address as client_address,
                c.city as client_city
            FROM loans l
            LEFT JOIN clients c ON l.client_id = c.id
            WHERE l.id = ?
        `, { 
            replacements: [loanId], 
            type: QueryTypes.SELECT 
        });

        if (!loanResults || loanResults.length === 0) {
            return res.status(404).json({
                success: false,
                message: `Loan with ID ${loanId} not found`
            });
        }

        const loan = loanResults[0];
        console.log('Loan found:', {
            id: loan.id,
            loan_number: loan.loan_number,
            status: loan.status,
            applied_amount: loan.applied_amount,
            approved_amount: loan.approved_amount,
            disbursed_amount: loan.disbursed_amount
        });

        // Get all repayments for this loan
        let repaymentResults = [];
        try {
            repaymentResults = await sequelize.query(`
                SELECT 
                    r.id,
                    r.loan_id,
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
                    r.received_by,
                    r.created_at,
                    u.first_name as received_by_first_name,
                    u.last_name as received_by_last_name
                FROM repayments r
                LEFT JOIN users u ON r.received_by = u.id
                WHERE r.loan_id = ?
                ORDER BY r.payment_date DESC
            `, { 
                replacements: [loanId], 
                type: QueryTypes.SELECT 
            });
        } catch (repaymentError) {
            console.log('Could not fetch repayments:', repaymentError.message);
        }

        // Calculate loan amount - use the highest available amount
        const loanAmount = parseFloat(
            loan.disbursed_amount || 
            loan.approved_amount || 
            loan.applied_amount || 
            0
        );

        const interestRate = parseFloat(loan.interest_rate || 0);
        const termMonths = parseInt(loan.loan_term_months || 12);
        
        const loanBalance = parseFloat(loan.loan_balance || loanAmount);
        const principalBalance = parseFloat(loan.principal_balance || loanAmount);
        const interestBalance = parseFloat(loan.interest_balance || 0);
        const arrearsPrincipal = parseFloat(loan.arrears_principal || 0);
        const arrearsInterest = parseFloat(loan.arrears_interest || 0);

        // Calculate total repayments made
        const totalRepayments = repaymentResults.reduce((sum, payment) => {
            return sum + parseFloat(payment.amount_paid || 0);
        }, 0);

        // Calculate total interest due
        let totalInterestDue = 0;
        if (interestRate > 0 && loanAmount > 0) {
            if (loan.interest_rate_method === 'flat') {
                totalInterestDue = loanAmount * (interestRate / 100) * (termMonths / 12);
            } else {
                totalInterestDue = interestBalance || (loanAmount * (interestRate / 100) * (termMonths / 12));
            }
        }

        const totalFees = 0;
        const totalPenalties = arrearsPrincipal + arrearsInterest;
        const totalDue = loanAmount + totalInterestDue + totalFees + totalPenalties;
        const remainingBalance = Math.max(0, totalDue - totalRepayments);

        // Calculate what's due till today
        const today = new Date();
        const startDate = new Date(loan.disbursement_date || loan.approval_date || loan.application_date || new Date());
        const monthsElapsed = Math.max(0, Math.floor((today - startDate) / (1000 * 60 * 60 * 24 * 30)));
        
        let dueTillToday = 0;
        let principalDueTillToday = 0;
        let interestDueTillToday = 0;

        if (loan.status === 'active' || loan.status === 'disbursed') {
            // Simple calculation - assume some portion is due based on elapsed time
            const totalInstallments = parseInt(loan.total_installments || termMonths);
            if (loan.repayment_frequency === 'monthly' && totalInstallments > 0) {
                const installmentsDue = Math.min(monthsElapsed, totalInstallments);
                dueTillToday = installmentsDue * (totalDue / totalInstallments);
                principalDueTillToday = installmentsDue * (loanAmount / totalInstallments);
                interestDueTillToday = installmentsDue * (totalInterestDue / totalInstallments);
            } else {
                // Default to 10% of total due
                dueTillToday = Math.min(totalDue * 0.1, totalDue);
                principalDueTillToday = Math.min(loanAmount * 0.1, loanAmount);
                interestDueTillToday = dueTillToday - principalDueTillToday;
            }
        }

        // Helper function to format numbers as strings with commas
        const formatAmount = (amount) => {
            return new Intl.NumberFormat('en-US', {
                minimumFractionDigits: 2,
                maximumFractionDigits: 2
            }).format(amount || 0);
        };

        // Structure the response to match your frontend expectations exactly
        const responseData = {
            // Loan Terms Data (matches your loanTermsData array)
            loanTermsData: [
                {
                    label: 'Total Due',
                    type: 'due',
                    principal: formatAmount(loanAmount),
                    interest: formatAmount(totalInterestDue),
                    fees: formatAmount(totalFees),
                    penalty: formatAmount(totalPenalties),
                    total: formatAmount(totalDue)
                },
                {
                    label: 'Total Paid',
                    type: 'paid',
                    principal: formatAmount(Math.min(totalRepayments, loanAmount)),
                    interest: formatAmount(Math.max(0, totalRepayments - loanAmount)),
                    fees: formatAmount(0),
                    penalty: formatAmount(0),
                    total: formatAmount(totalRepayments)
                },
                {
                    label: 'Balance',
                    type: 'balance',
                    principal: formatAmount(principalBalance),
                    interest: formatAmount(interestBalance),
                    fees: formatAmount(totalFees),
                    penalty: formatAmount(totalPenalties),
                    total: formatAmount(remainingBalance)
                }
            ],

            // Loan Schedule Data (matches your loanScheduleData array)
            loanScheduleData: [
                {
                    label: `Due till ${today.toLocaleDateString('en-GB')}`,
                    type: 'due',
                    principal: formatAmount(principalDueTillToday),
                    interest: formatAmount(interestDueTillToday),
                    fees: formatAmount(0),
                    penalty: formatAmount(totalPenalties),
                    total: formatAmount(dueTillToday)
                },
                {
                    label: `Paid till ${today.toLocaleDateString('en-GB')}`,
                    type: 'paid',
                    principal: formatAmount(Math.min(totalRepayments, principalDueTillToday)),
                    interest: formatAmount(Math.max(0, Math.min(totalRepayments - principalDueTillToday, interestDueTillToday))),
                    fees: formatAmount(0),
                    penalty: formatAmount(0),
                    total: formatAmount(totalRepayments)
                },
                {
                    label: `Balance till ${today.toLocaleDateString('en-GB')}`,
                    type: 'balance',
                    principal: formatAmount(Math.max(0, principalDueTillToday - totalRepayments)),
                    interest: formatAmount(Math.max(0, interestDueTillToday - Math.max(0, totalRepayments - principalDueTillToday))),
                    fees: formatAmount(0),
                    penalty: formatAmount(totalPenalties),
                    total: formatAmount(Math.max(0, dueTillToday - totalRepayments))
                }
            ],

            // Pro Rata Data (matches your proRataData array)
            proRataData: [
                {
                    label: `Due till ${today.toLocaleDateString('en-GB')}`,
                    type: 'due',
                    principal: formatAmount(principalDueTillToday),
                    interest: formatAmount(interestDueTillToday),
                    fees: formatAmount(0),
                    penalty: formatAmount(totalPenalties),
                    total: formatAmount(dueTillToday)
                },
                {
                    label: `Paid till ${today.toLocaleDateString('en-GB')}`,
                    type: 'paid',
                    principal: formatAmount(Math.min(totalRepayments, principalDueTillToday)),
                    interest: formatAmount(Math.max(0, Math.min(totalRepayments - principalDueTillToday, interestDueTillToday))),
                    fees: formatAmount(0),
                    penalty: formatAmount(0),
                    total: formatAmount(totalRepayments)
                },
                {
                    label: `Balance till ${today.toLocaleDateString('en-GB')}`,
                    type: 'balance',
                    principal: formatAmount(Math.max(0, principalDueTillToday - totalRepayments)),
                    interest: formatAmount(Math.max(0, interestDueTillToday - Math.max(0, totalRepayments - principalDueTillToday))),
                    fees: formatAmount(0),
                    penalty: formatAmount(totalPenalties),
                    total: formatAmount(Math.max(0, dueTillToday - totalRepayments))
                }
            ],

            // Additional loan info for reference
            loanInfo: {
                id: loan.id,
                loan_number: loan.loan_number,
                loan_account: loan.loan_account,
                client_name: `${loan.first_name || ''} ${loan.last_name || ''}`.trim() || 'Unknown Client',
                client_number: loan.client_number,
                status: loan.status,
                disbursement_date: loan.disbursement_date,
                maturity_date: loan.maturity_date
            }
        };

        console.log('Pending dues calculated successfully for loan:', loanId);

        res.status(200).json({
            success: true,
            data: responseData
        });

    } catch (error) {
        console.error('Error fetching pending dues:', error);
        res.status(500).json({
            success: false,
            message: 'Error fetching pending dues',
            error: error.message
        });
    }
};

module.exports = {
    getPendingDues
};
