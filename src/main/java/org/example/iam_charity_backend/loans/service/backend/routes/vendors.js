// This file defines the vendor routes for the API
const express = require('express');
const router = express.Router();
const vendorController = require('../controllers/vendorController');
const {
    createVendor,
    getVendors
} = require('../controllers/vendorController')

// Create a new vendor
router.post('/', createVendor);

// Get all vendors
router.get('/', getVendors);

module.exports = router;
