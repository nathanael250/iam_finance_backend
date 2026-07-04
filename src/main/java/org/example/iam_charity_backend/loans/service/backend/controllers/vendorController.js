const Vendor = require('../models/vendor');

// Create a new vendor
const createVendor = async (req, res) => {
    try {
        const { name, contact_email, phone_number, address } = req.body;
        if (!name) {
            return res.status(400).json({ success: false, message: 'Name is required.' });
        }
        const vendor = await Vendor.create({ name, contact_email, phone_number, address });
        res.status(201).json({ success: true, data: vendor });
    } catch (error) {
        console.error('Error creating vendor:', error);
        res.status(500).json({ success: false, message: 'Failed to create vendor', error: error.message });
    }
};

// Get all vendors
const getVendors = async (req, res) => {
    try {
        const vendors = await Vendor.findAll();
        res.status(200).json({ success: true, data: vendors });
    } catch (error) {
        console.error('Error fetching vendors:', error);
        res.status(500).json({ success: false, message: 'Failed to fetch vendors', error: error.message });
    }
};

module.exports = {
    createVendor,
    getVendors
};
