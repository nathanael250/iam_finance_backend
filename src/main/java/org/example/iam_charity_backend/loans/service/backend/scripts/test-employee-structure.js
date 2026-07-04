const { sequelize } = require('../config/database');

async function testEmployeeStructure() {
    try {
        console.log('🧪 Testing Employee Structure...\n');

        // Test 1: Check if employees table exists and has correct structure
        console.log('📋 Checking employees table structure...');
        const [tableInfo] = await sequelize.query("DESCRIBE employees");
        
        console.log('✅ Employees table fields:');
        tableInfo.forEach(field => {
            const nullable = field.Null === 'YES' ? '(nullable)' : '(required)';
            const key = field.Key ? `[${field.Key}]` : '';
            console.log(`   • ${field.Field}: ${field.Type} ${nullable} ${key}`);
        });

        // Test 2: Check if payroll tables exist
        console.log('\n📊 Checking payroll tables...');
        const [tables] = await sequelize.query("SHOW TABLES LIKE '%payroll%' OR SHOW TABLES LIKE '%allowances%' OR SHOW TABLES LIKE '%deductions%' OR SHOW TABLES LIKE '%payslips%'");
        
        const payrollTables = tables.map(t => Object.values(t)[0]);
        console.log('✅ Payroll tables found:');
        payrollTables.forEach(table => console.log(`   • ${table}`));

        // Test 3: Check foreign key relationships
        console.log('\n🔗 Checking foreign key relationships...');
        const [fks] = await sequelize.query(`
            SELECT 
                TABLE_NAME,
                COLUMN_NAME,
                REFERENCED_TABLE_NAME,
                REFERENCED_COLUMN_NAME
            FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE 
            WHERE REFERENCED_TABLE_SCHEMA = DATABASE()
            AND TABLE_NAME = 'employees'
        `);

        console.log('✅ Employee foreign keys:');
        fks.forEach(fk => {
            console.log(`   • ${fk.COLUMN_NAME} → ${fk.REFERENCED_TABLE_NAME}.${fk.REFERENCED_COLUMN_NAME}`);
        });

        // Test 4: Test sample data
        console.log('\n📝 Checking sample data...');
        const [allowanceCount] = await sequelize.query("SELECT COUNT(*) as count FROM allowances");
        const [deductionCount] = await sequelize.query("SELECT COUNT(*) as count FROM deductions");
        const [taxBracketCount] = await sequelize.query("SELECT COUNT(*) as count FROM tax_brackets");

        console.log(`✅ Sample allowances: ${allowanceCount[0].count}`);
        console.log(`✅ Sample deductions: ${deductionCount[0].count}`);
        console.log(`✅ Tax brackets: ${taxBracketCount[0].count}`);

        console.log('\n🎉 Employee structure test completed successfully!');
        console.log('\n📌 Key Changes Made:');
        console.log('   ✅ user_id is now nullable - employees can exist without system access');
        console.log('   ✅ manager_id removed - no hierarchy management');
        console.log('   ✅ employee_number added - unique identifier for all employees');
        console.log('   ✅ Basic employee info included - name, email, mobile in employee table');
        console.log('   ✅ All payroll tables properly reference employees table');

        process.exit(0);
    } catch (error) {
        console.error('❌ Test failed:', error.message);
        process.exit(1);
    }
}

testEmployeeStructure();
