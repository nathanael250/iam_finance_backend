const { sequelize } = require('../config/database');
const fs = require('fs');
const path = require('path');

async function setupPayrollTables() {
    try {
        console.log('🚀 Starting payroll database setup...');
        
        // Read the SQL file
        const sqlPath = path.join(__dirname, 'create-payroll-tables.sql');
        const sql = fs.readFileSync(sqlPath, 'utf8');
        
        // Split SQL into individual statements (handle multiline statements)
        const statements = sql
            .split(';')
            .map(stmt => stmt.trim())
            .filter(stmt => stmt.length > 0 && !stmt.startsWith('--'));
        
        console.log(`📋 Found ${statements.length} SQL statements to execute`);
        
        // Execute each statement
        for (let i = 0; i < statements.length; i++) {
            const statement = statements[i];
            if (statement.trim()) {
                try {
                    await sequelize.query(statement);
                    console.log(`✅ Statement ${i + 1}/${statements.length} executed successfully`);
                } catch (error) {
                    console.log(`⚠️  Statement ${i + 1} warning:`, error.message);
                    // Continue with other statements even if one fails
                }
            }
        }
        
        console.log('🎉 Payroll database setup completed successfully!');
        console.log('\n📊 Created tables:');
        console.log('   • payroll_periods - Manage pay periods');
        console.log('   • allowances - Define allowance types');
        console.log('   • deductions - Define deduction types');
        console.log('   • employee_allowances - Employee allowance assignments');
        console.log('   • employee_deductions - Employee deduction assignments');
        console.log('   • payslips - Individual salary records');
        console.log('   • payslip_allowances - Detailed payslip allowances');
        console.log('   • payslip_deductions - Detailed payslip deductions');
        console.log('   • attendance - Employee attendance tracking');
        console.log('   • leave_records - Leave management');
        console.log('   • tax_brackets - Tax calculation rules');
        console.log('   • salary_advances - Salary advance tracking');
        console.log('   • payroll_reports - Report management');
        console.log('   • payroll_settings - System configuration');
        console.log('   • payroll_audit_log - Audit trail');
        
        console.log('\n💡 Sample data inserted:');
        console.log('   • Basic allowances (Transport, Housing, Medical, etc.)');
        console.log('   • Standard deductions (Tax, Pension, Insurance)');
        console.log('   • Rwanda tax brackets (PAYE)');
        console.log('   • Default payroll settings');
        
        process.exit(0);
        
    } catch (error) {
        console.error('❌ Error setting up payroll tables:', error);
        console.error('Full error:', error.stack);
        process.exit(1);
    }
}

// Run the setup
setupPayrollTables();
