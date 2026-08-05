-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: localhost
-- Generation Time: Aug 01, 2026 at 05:48 PM
-- Server version: 10.4.28-MariaDB
-- PHP Version: 8.2.4

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `iam_finance`
--

-- --------------------------------------------------------

--
-- Table structure for table `account_groups`
--

CREATE TABLE `account_groups` (
  `id` bigint(20) NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `account_groups`
--

INSERT INTO `account_groups` (`id`, `name`, `description`, `created_at`) VALUES
(1, 'Assets', NULL, '2026-06-29 20:27:41'),
(2, 'Liabilities', NULL, '2026-06-29 20:27:41'),
(3, 'Equity', NULL, '2026-06-29 20:27:41'),
(4, 'Revenue', NULL, '2026-06-29 20:27:41'),
(5, 'Expenses', NULL, '2026-06-29 20:27:41');

-- --------------------------------------------------------

--
-- Table structure for table `account_types`
--

CREATE TABLE `account_types` (
  `id` bigint(20) NOT NULL,
  `group_id` bigint(20) NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `account_types`
--

INSERT INTO `account_types` (`id`, `group_id`, `name`, `description`, `created_at`) VALUES
(1, 1, 'Cash and Bank', 'Cash and bank accounts', '2026-06-29 20:33:08'),
(2, 1, 'Lender Investment', 'Lender investment', '2026-06-29 20:33:08'),
(3, 1, 'Current Asset', 'Current asset', '2026-06-29 20:33:08'),
(4, 1, 'Loan', 'Loan asset', '2026-06-29 20:33:08'),
(5, 1, 'Receivable', 'Receivable account', '2026-06-29 20:33:08'),
(6, 1, 'Non-Current Asset', 'Non-current asset', '2026-06-29 20:33:08'),
(7, 1, 'Contra-Asset', 'Contra asset', '2026-06-29 20:33:08'),
(8, 2, 'Borrower Saving Deposit', 'Borrower saving deposit', '2026-06-29 20:33:08'),
(9, 2, 'Investor Deposit', 'Investor deposit', '2026-06-29 20:33:08'),
(10, 2, 'Payable', 'Payable account', '2026-06-29 20:33:08'),
(11, 2, 'Liability', 'Liability', '2026-06-29 20:33:08'),
(12, 2, 'Accounts Payable', 'Accounts payable', '2026-06-29 20:33:08'),
(13, 2, 'Accumulated Loan Impairment', 'Accumulated impairment', '2026-06-29 20:33:08'),
(14, 3, 'Equity', 'Equity', '2026-06-29 20:33:08'),
(15, 3, 'Retained Earning', 'Retained earnings', '2026-06-29 20:33:08'),
(16, 4, 'Revenue from Loan', 'Loan revenue', '2026-06-29 20:33:08'),
(17, 4, 'Revenue from Deposit', 'Deposit revenue', '2026-06-29 20:33:08'),
(18, 4, 'Non-operating Revenue', 'Non-operating revenue', '2026-06-29 20:33:08'),
(19, 4, 'Subsidy', 'Subsidy income', '2026-06-29 20:33:08'),
(20, 5, 'Provision for Loan Impairment', 'Provision expense', '2026-06-29 20:33:08'),
(21, 5, 'Default Loan', 'Defaulted loan expense', '2026-06-29 20:33:08'),
(22, 5, 'Depreciation', 'Depreciation expense', '2026-06-29 20:33:08'),
(23, 5, 'Restructured Loan', 'Restructured loan expense', '2026-06-29 20:33:08'),
(24, 5, 'Asset Disposal', 'Asset disposal', '2026-06-29 20:33:08'),
(25, 5, 'Miscellaneous Expense', 'Miscellaneous expense', '2026-06-29 20:33:08'),
(26, 5, 'Expenses on Deposit', 'Deposit expense', '2026-06-29 20:33:08'),
(27, 5, 'Expenses on Borrowing', 'Borrowing expense', '2026-06-29 20:33:08'),
(28, 5, 'Non-operating Expense', 'Non-operating expense', '2026-06-29 20:33:08'),
(29, 5, 'Tax', 'Income tax', '2026-06-29 20:33:08'),
(30, 5, 'Operating Expense', NULL, '2026-07-08 10:03:47');

-- --------------------------------------------------------

--
-- Table structure for table `acquisition_types`
--

CREATE TABLE `acquisition_types` (
  `id` bigint(20) NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` text DEFAULT NULL,
  `is_active` bit(1) NOT NULL DEFAULT b'1',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `acquisition_types`
--

INSERT INTO `acquisition_types` (`id`, `name`, `description`, `is_active`, `created_at`, `updated_at`) VALUES
(1, 'Purchased', 'The asset was acquired through a new purchase.', b'1', '2026-07-13 19:39:06', '2026-07-13 19:39:06'),
(2, 'Opening Balance', 'The asset already existed before the organization started using the system.', b'1', '2026-07-13 19:39:06', '2026-07-13 19:39:06');

-- --------------------------------------------------------

--
-- Table structure for table `assets`
--

CREATE TABLE `assets` (
  `id` bigint(20) NOT NULL,
  `asset_number` varchar(30) NOT NULL,
  `asset_name` varchar(150) NOT NULL,
  `asset_category_id` bigint(20) NOT NULL,
  `branch_id` bigint(20) DEFAULT NULL,
  `vendor_id` bigint(20) DEFAULT NULL,
  `acquisition_type_id` bigint(20) NOT NULL,
  `acquisition_date` date NOT NULL,
  `in_service_date` date DEFAULT NULL,
  `acquisition_value` decimal(18,2) NOT NULL,
  `opening_accumulated_depreciation` decimal(18,2) NOT NULL DEFAULT 0.00,
  `salvage_value` decimal(18,2) NOT NULL DEFAULT 0.00,
  `offset_account_id` bigint(20) DEFAULT NULL,
  `acquisition_journal_entry_id` bigint(20) DEFAULT NULL,
  `depreciation_method_id` bigint(20) NOT NULL,
  `useful_life_months` int(11) DEFAULT NULL,
  `asset_status_id` bigint(20) NOT NULL,
  `asset_condition_id` bigint(20) DEFAULT NULL,
  `capitalized` bit(1) NOT NULL DEFAULT b'1',
  `serial_number` varchar(150) DEFAULT NULL,
  `asset_tag` varchar(100) DEFAULT NULL,
  `brand` varchar(100) DEFAULT NULL,
  `model` varchar(100) DEFAULT NULL,
  `location` varchar(150) DEFAULT NULL,
  `department` varchar(100) DEFAULT NULL,
  `custodian` varchar(150) DEFAULT NULL,
  `assigned_to` varchar(150) DEFAULT NULL,
  `description` text DEFAULT NULL,
  `created_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ;

-- --------------------------------------------------------

--
-- Table structure for table `asset_attachments`
--

CREATE TABLE `asset_attachments` (
  `id` bigint(20) NOT NULL,
  `asset_id` bigint(20) NOT NULL,
  `file_name` varchar(255) NOT NULL,
  `file_url` text NOT NULL,
  `file_type` varchar(100) DEFAULT NULL,
  `description` text DEFAULT NULL,
  `uploaded_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `uploaded_at` datetime(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `asset_book_values`
--

CREATE TABLE `asset_book_values` (
  `id` bigint(20) NOT NULL,
  `book_date` date NOT NULL,
  `book_value` decimal(18,2) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `asset_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `asset_categories`
--

CREATE TABLE `asset_categories` (
  `id` bigint(20) NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` text DEFAULT NULL,
  `asset_account_id` bigint(20) NOT NULL,
  `accumulated_depreciation_account_id` bigint(20) DEFAULT NULL,
  `depreciation_expense_account_id` bigint(20) DEFAULT NULL,
  `disposal_gain_loss_account_id` bigint(20) DEFAULT NULL,
  `depreciation_method_id` bigint(20) NOT NULL,
  `useful_life_months` int(11) DEFAULT NULL,
  `default_salvage_percentage` decimal(5,2) NOT NULL DEFAULT 0.00,
  `is_active` bit(1) NOT NULL DEFAULT b'1',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ;

--
-- Dumping data for table `asset_categories`
--

INSERT INTO `asset_categories` (`id`, `name`, `description`, `asset_account_id`, `accumulated_depreciation_account_id`, `depreciation_expense_account_id`, `disposal_gain_loss_account_id`, `depreciation_method_id`, `useful_life_months`, `default_salvage_percentage`, `is_active`, `created_at`, `updated_at`) VALUES
(1, 'Computer & IT Equipment', 'Computers, laptops, servers, printers, networking equipment, UPS devices and other IT equipment used by the institution.', 93, 13, 52, 57, 1, 36, 0.00, b'1', '2026-07-14 09:48:40', '2026-07-14 09:48:40');

-- --------------------------------------------------------

--
-- Table structure for table `asset_conditions`
--

CREATE TABLE `asset_conditions` (
  `id` bigint(20) NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` text DEFAULT NULL,
  `is_active` bit(1) NOT NULL DEFAULT b'1',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `asset_conditions`
--

INSERT INTO `asset_conditions` (`id`, `name`, `description`, `is_active`, `created_at`, `updated_at`) VALUES
(1, 'Excellent', 'The asset is in excellent condition.', b'1', '2026-07-13 19:39:06', '2026-07-13 19:39:06'),
(2, 'Good', 'The asset is in good usable condition.', b'1', '2026-07-13 19:39:06', '2026-07-13 19:39:06'),
(3, 'Fair', 'The asset is usable but shows signs of wear.', b'1', '2026-07-13 19:39:06', '2026-07-13 19:39:06'),
(4, 'Poor', 'The asset needs attention or repair.', b'1', '2026-07-13 19:39:06', '2026-07-13 19:39:06'),
(5, 'Damaged', 'The asset is damaged and may not be usable.', b'1', '2026-07-13 19:39:06', '2026-07-13 19:39:06');

-- --------------------------------------------------------

--
-- Table structure for table `asset_depreciation_history`
--

CREATE TABLE `asset_depreciation_history` (
  `id` bigint(20) NOT NULL,
  `depreciation_schedule_id` bigint(20) NOT NULL,
  `asset_id` bigint(20) NOT NULL,
  `depreciation_date` date NOT NULL,
  `depreciation_amount` decimal(18,2) NOT NULL,
  `accumulated_depreciation_before` decimal(18,2) NOT NULL DEFAULT 0.00,
  `accumulated_depreciation_after` decimal(18,2) NOT NULL DEFAULT 0.00,
  `book_value_before` decimal(18,2) NOT NULL DEFAULT 0.00,
  `book_value_after` decimal(18,2) NOT NULL DEFAULT 0.00,
  `journal_entry_id` bigint(20) NOT NULL,
  `posted_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `accumulated_depreciation` decimal(18,2) DEFAULT NULL,
  `book_value` decimal(18,2) DEFAULT NULL,
  `journal_id` bigint(20) DEFAULT NULL
) ;

-- --------------------------------------------------------

--
-- Table structure for table `asset_depreciation_schedules`
--

CREATE TABLE `asset_depreciation_schedules` (
  `id` bigint(20) NOT NULL,
  `asset_id` bigint(20) NOT NULL,
  `period_number` int(11) NOT NULL,
  `depreciation_date` date NOT NULL,
  `opening_book_value` decimal(18,2) NOT NULL,
  `depreciation_amount` decimal(18,2) NOT NULL,
  `accumulated_depreciation` decimal(18,2) NOT NULL,
  `closing_book_value` decimal(18,2) NOT NULL,
  `status` enum('PENDING','POSTED','SKIPPED') NOT NULL,
  `journal_entry_id` bigint(20) DEFAULT NULL,
  `posted_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ;

-- --------------------------------------------------------

--
-- Table structure for table `asset_disposals`
--

CREATE TABLE `asset_disposals` (
  `id` bigint(20) NOT NULL,
  `asset_id` bigint(20) NOT NULL,
  `disposal_type_id` bigint(20) NOT NULL,
  `disposal_date` date NOT NULL,
  `gross_asset_cost` decimal(18,2) NOT NULL,
  `accumulated_depreciation` decimal(18,2) NOT NULL,
  `book_value` decimal(18,2) NOT NULL,
  `sale_amount` decimal(18,2) NOT NULL DEFAULT 0.00,
  `gain_amount` decimal(18,2) NOT NULL DEFAULT 0.00,
  `loss_amount` decimal(18,2) NOT NULL DEFAULT 0.00,
  `proceeds_account_id` bigint(20) DEFAULT NULL,
  `journal_entry_id` bigint(20) DEFAULT NULL,
  `buyer_name` varchar(150) DEFAULT NULL,
  `reference_number` varchar(100) DEFAULT NULL,
  `reason` text DEFAULT NULL,
  `notes` text DEFAULT NULL,
  `created_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `disposal_amount` decimal(18,2) NOT NULL DEFAULT 0.00,
  `gain_loss` decimal(18,2) DEFAULT NULL,
  `journal_id` bigint(20) DEFAULT NULL,
  `remarks` text DEFAULT NULL,
  `destination_account_id` bigint(20) DEFAULT NULL
) ;

-- --------------------------------------------------------

--
-- Table structure for table `asset_disposal_types`
--

CREATE TABLE `asset_disposal_types` (
  `id` bigint(20) NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` text DEFAULT NULL,
  `is_active` bit(1) NOT NULL DEFAULT b'1',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `asset_disposal_types`
--

INSERT INTO `asset_disposal_types` (`id`, `name`, `description`, `is_active`, `created_at`, `updated_at`) VALUES
(1, 'Sold', 'The asset was sold to another party.', b'1', '2026-07-13 19:39:06', '2026-07-13 19:39:06'),
(2, 'Scrapped', 'The asset was discarded as scrap.', b'1', '2026-07-13 19:39:06', '2026-07-13 19:39:06'),
(3, 'Donated', 'The asset was given to another party without payment.', b'1', '2026-07-13 19:39:06', '2026-07-13 19:39:06'),
(4, 'Written Off', 'The asset was removed because it was lost, damaged or unusable.', b'1', '2026-07-13 19:39:06', '2026-07-13 19:39:06');

-- --------------------------------------------------------

--
-- Table structure for table `asset_maintenance`
--

CREATE TABLE `asset_maintenance` (
  `id` bigint(20) NOT NULL,
  `cost` decimal(18,2) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` text DEFAULT NULL,
  `maintenance_date` date NOT NULL,
  `maintenance_type` varchar(100) DEFAULT NULL,
  `next_maintenance_date` date DEFAULT NULL,
  `asset_id` bigint(20) NOT NULL,
  `vendor_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `asset_statuses`
--

CREATE TABLE `asset_statuses` (
  `id` bigint(20) NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` text DEFAULT NULL,
  `is_active` bit(1) NOT NULL DEFAULT b'1',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `asset_statuses`
--

INSERT INTO `asset_statuses` (`id`, `name`, `description`, `is_active`, `created_at`, `updated_at`) VALUES
(1, 'In Service', 'The asset is active and currently being used.', b'1', '2026-07-13 19:39:06', '2026-07-13 19:39:06'),
(2, 'Under Maintenance', 'The asset is temporarily under maintenance.', b'1', '2026-07-13 19:39:06', '2026-07-13 19:39:06'),
(3, 'Out of Service', 'The asset is not currently being used.', b'1', '2026-07-13 19:39:06', '2026-07-13 19:39:06'),
(4, 'Disposed', 'The asset has permanently left the organization.', b'1', '2026-07-13 19:39:06', '2026-07-13 19:39:06'),
(5, 'Written Off', 'The asset has been removed from the accounting records.', b'1', '2026-07-13 19:39:06', '2026-07-13 19:39:06');

-- --------------------------------------------------------

--
-- Table structure for table `asset_subtypes`
--

CREATE TABLE `asset_subtypes` (
  `id` bigint(20) NOT NULL,
  `is_active` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` text DEFAULT NULL,
  `name` varchar(100) NOT NULL,
  `asset_type_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `asset_transfers`
--

CREATE TABLE `asset_transfers` (
  `id` bigint(20) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `from_custodian` varchar(150) DEFAULT NULL,
  `from_department` varchar(100) DEFAULT NULL,
  `from_location` varchar(150) DEFAULT NULL,
  `remarks` text DEFAULT NULL,
  `to_custodian` varchar(150) DEFAULT NULL,
  `to_department` varchar(100) DEFAULT NULL,
  `to_location` varchar(150) DEFAULT NULL,
  `transfer_date` date NOT NULL,
  `asset_id` bigint(20) NOT NULL,
  `from_branch_id` bigint(20) DEFAULT NULL,
  `to_branch_id` bigint(20) DEFAULT NULL,
  `transferred_by` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `asset_types`
--

CREATE TABLE `asset_types` (
  `id` bigint(20) NOT NULL,
  `is_active` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` text DEFAULT NULL,
  `name` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `asset_verifications`
--

CREATE TABLE `asset_verifications` (
  `id` bigint(20) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `remarks` text DEFAULT NULL,
  `verification_date` date NOT NULL,
  `asset_id` bigint(20) NOT NULL,
  `asset_condition_id` bigint(20) DEFAULT NULL,
  `verified_by` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `bank_accounts`
--

CREATE TABLE `bank_accounts` (
  `id` bigint(20) NOT NULL,
  `bank_name` varchar(150) NOT NULL,
  `account_name` varchar(150) NOT NULL,
  `account_number` varchar(100) NOT NULL,
  `chart_account_id` bigint(20) NOT NULL,
  `opening_balance` decimal(18,2) NOT NULL DEFAULT 0.00,
  `opening_balance_date` date DEFAULT NULL,
  `is_default` bit(1) NOT NULL DEFAULT b'0',
  `is_active` bit(1) NOT NULL DEFAULT b'1',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ;

--
-- Dumping data for table `bank_accounts`
--

INSERT INTO `bank_accounts` (`id`, `bank_name`, `account_name`, `account_number`, `chart_account_id`, `opening_balance`, `opening_balance_date`, `is_default`, `is_active`, `created_at`, `updated_at`) VALUES
(1, 'BK', 'BK Main account IAM', '209398434', 1, 5000000.00, '2026-07-14', b'1', b'1', '2026-07-14 11:58:26', '2026-07-14 11:58:26');

-- --------------------------------------------------------

--
-- Table structure for table `bank_reconciliations`
--

CREATE TABLE `bank_reconciliations` (
  `id` bigint(20) NOT NULL,
  `bank_account_id` bigint(20) NOT NULL,
  `reconciliation_date` date NOT NULL,
  `statement_balance` decimal(15,2) NOT NULL,
  `system_balance` decimal(15,2) NOT NULL,
  `difference` decimal(15,2) DEFAULT 0.00,
  `notes` text DEFAULT NULL,
  `reconciled_by` bigint(20) DEFAULT NULL,
  `status` enum('draft','completed') DEFAULT 'draft',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `bank_transactions`
--

CREATE TABLE `bank_transactions` (
  `id` bigint(20) NOT NULL,
  `bank_account_id` bigint(20) NOT NULL,
  `transaction_date` date NOT NULL,
  `transaction_type` enum('deposit','withdrawal','transfer_in','transfer_out','charge','interest') NOT NULL,
  `amount` decimal(15,2) NOT NULL,
  `reference_number` varchar(100) DEFAULT NULL,
  `description` text DEFAULT NULL,
  `journal_entry_id` bigint(20) DEFAULT NULL,
  `created_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `borrowers`
--

CREATE TABLE `borrowers` (
  `id` bigint(20) NOT NULL,
  `branch_id` bigint(20) NOT NULL,
  `client_number` varchar(20) NOT NULL,
  `title` varchar(20) DEFAULT NULL,
  `first_name` varchar(100) NOT NULL,
  `middle_name` varchar(100) DEFAULT NULL,
  `last_name` varchar(100) NOT NULL,
  `borrower_photo` varchar(500) DEFAULT NULL,
  `gender` varchar(20) NOT NULL,
  `marital_status` varchar(20) DEFAULT NULL,
  `date_of_birth` date DEFAULT NULL,
  `identification_number` varchar(50) DEFAULT NULL,
  `mobile` varchar(15) NOT NULL,
  `telephone` varchar(15) DEFAULT NULL,
  `email` varchar(100) DEFAULT NULL,
  `address` text DEFAULT NULL,
  `city` varchar(100) DEFAULT NULL,
  `province_state` varchar(100) DEFAULT NULL,
  `country` varchar(100) DEFAULT 'Rwanda',
  `zipcode` varchar(20) DEFAULT NULL,
  `business_name` varchar(200) DEFAULT NULL,
  `working_status` varchar(30) DEFAULT NULL,
  `occupation` varchar(100) DEFAULT NULL,
  `monthly_income` decimal(15,2) DEFAULT NULL,
  `employer_name` varchar(200) DEFAULT NULL,
  `employer_address` text DEFAULT NULL,
  `description` text DEFAULT NULL,
  `status` varchar(30) NOT NULL,
  `assigned_officer` bigint(20) DEFAULT NULL,
  `created_by` bigint(20) DEFAULT NULL,
  `created_at` datetime DEFAULT current_timestamp(),
  `updated_at` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `assigned_loan_officer_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `borrowers`
--

INSERT INTO `borrowers` (`id`, `branch_id`, `client_number`, `title`, `first_name`, `middle_name`, `last_name`, `borrower_photo`, `gender`, `marital_status`, `date_of_birth`, `identification_number`, `mobile`, `telephone`, `email`, `address`, `city`, `province_state`, `country`, `zipcode`, `business_name`, `working_status`, `occupation`, `monthly_income`, `employer_name`, `employer_address`, `description`, `status`, `assigned_officer`, `created_by`, `created_at`, `updated_at`, `assigned_loan_officer_id`) VALUES
(1, 2, 'BRW-0001', 'Mr', 'Jean', 'Mourisse', 'Ndayisaba', NULL, 'male', 'married', '1990-03-15', '1199080000000000', '+250788123456', '+250788123456', 'jean@example.com', 'Kigali', 'Kigali', 'Kigali', 'Rwanda', NULL, 'Jean Shop', 'self_employed', 'Trader', 250000.00, NULL, NULL, 'Retail borrower', 'pending_approval', 2, 1, '2026-06-22 22:54:55', '2026-06-22 22:58:05', NULL),
(7, 2, 'BRW-100005', 'Mrs', 'MUGENGA', NULL, 'Solange', '/uploads/borrowers/photos/5f197c53-b86d-4cf7-bf12-6d4fff4ef566.png', 'male', 'single', '2026-07-23', NULL, '0781796824', NULL, 'mugeso@gmail.com', 'Kigali', 'Kigali', 'Kigali', 'Rwanda', NULL, 'MUGESO LTD', 'self_employed', 'Trader', 250000.00, NULL, 'Kigali', 'We are now recording the borrowe information.', 'pending_approval', NULL, NULL, '2026-07-23 17:05:13', '2026-07-23 17:05:13', 1),
(8, 2, 'BRW-100006', 'Mr', 'MUNEZA', NULL, 'Goe', '/uploads/borrowers/photos/11ba6a98-cddf-4864-8bb8-30c41603ca89.png', 'male', 'single', '2026-07-23', NULL, '0781796824', NULL, 'mugo@gmail.com', 'Kigali', 'Kigali', 'Kigali', 'Rwanda', NULL, NULL, 'employed', 'Trader', 400000.00, 'NBG Ltd', 'NBG Ltd', NULL, 'pending_approval', NULL, NULL, '2026-07-23 17:35:32', '2026-07-23 17:35:32', 1);

-- --------------------------------------------------------

--
-- Table structure for table `borrower_documents`
--

CREATE TABLE `borrower_documents` (
  `id` bigint(20) NOT NULL,
  `borrower_id` bigint(20) NOT NULL,
  `document_type_id` bigint(20) NOT NULL,
  `document_name` varchar(255) NOT NULL,
  `file_path` varchar(500) NOT NULL,
  `issue_date` date DEFAULT NULL,
  `expiry_date` date DEFAULT NULL,
  `uploaded_by` bigint(20) DEFAULT NULL,
  `status` varchar(20) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `borrower_documents`
--

INSERT INTO `borrower_documents` (`id`, `borrower_id`, `document_type_id`, `document_name`, `file_path`, `issue_date`, `expiry_date`, `uploaded_by`, `status`, `created_at`, `updated_at`) VALUES
(1, 8, 1, 'Untitled document (1).pdf', '/uploads/borrower-documents/a9ccd54b-87a2-4d1f-b36d-88d32821be9c.pdf', NULL, NULL, NULL, 'active', '2026-07-23 15:35:32', '2026-07-23 15:35:32'),
(2, 8, 2, 'Untitled document (2).pdf', '/uploads/borrower-documents/c0312a97-0d48-4a0a-b86d-39db52ba1263.pdf', NULL, NULL, NULL, 'active', '2026-07-23 15:35:32', '2026-07-23 15:35:32'),
(3, 8, 3, 'Untitled document (5).pdf', '/uploads/borrower-documents/406856c5-31fe-4648-8f57-c60260e7ac30.pdf', NULL, NULL, NULL, 'active', '2026-07-23 15:35:32', '2026-07-23 15:35:32'),
(4, 1, 1, 'document-merged', '/uploads/borrower-documents/3d7437a9-7391-48dc-82b6-ffb686667173.pdf', '2026-07-30', '2026-08-02', 1, 'active', '2026-07-30 20:26:58', '2026-07-30 20:26:58');

-- --------------------------------------------------------

--
-- Table structure for table `borrower_groups`
--

CREATE TABLE `borrower_groups` (
  `id` bigint(20) NOT NULL,
  `branch_id` bigint(20) NOT NULL,
  `group_code` varchar(50) NOT NULL,
  `group_name` varchar(200) NOT NULL,
  `meeting_day` varchar(20) DEFAULT NULL,
  `phone` varchar(30) DEFAULT NULL,
  `address` text DEFAULT NULL,
  `formation_date` date DEFAULT NULL,
  `status` varchar(20) NOT NULL,
  `created_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `borrower_groups`
--

INSERT INTO `borrower_groups` (`id`, `branch_id`, `group_code`, `group_name`, `meeting_day`, `phone`, `address`, `formation_date`, `status`, `created_by`, `created_at`) VALUES
(1, 2, 'GRP-0001', 'Kimironko Traders', 'Monday', '+250788555555', 'Kimironko', '2026-06-22', 'active', 1, '2026-06-22 21:01:54');

-- --------------------------------------------------------

--
-- Table structure for table `borrower_group_members`
--

CREATE TABLE `borrower_group_members` (
  `id` bigint(20) NOT NULL,
  `borrower_group_id` bigint(20) NOT NULL,
  `borrower_id` bigint(20) NOT NULL,
  `role` varchar(20) NOT NULL,
  `joined_at` date DEFAULT NULL,
  `status` varchar(20) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `borrower_group_members`
--

INSERT INTO `borrower_group_members` (`id`, `borrower_group_id`, `borrower_id`, `role`, `joined_at`, `status`, `created_at`) VALUES
(1, 1, 1, 'member', '2026-06-22', 'active', '2026-06-22 21:14:17');

-- --------------------------------------------------------

--
-- Table structure for table `branches`
--

CREATE TABLE `branches` (
  `id` bigint(20) NOT NULL,
  `name` varchar(100) NOT NULL,
  `code` varchar(30) NOT NULL,
  `phone` varchar(30) DEFAULT NULL,
  `email` varchar(150) DEFAULT NULL,
  `address` text DEFAULT NULL,
  `manager_name` varchar(100) DEFAULT NULL,
  `status` varchar(20) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `branches`
--

INSERT INTO `branches` (`id`, `name`, `code`, `phone`, `email`, `address`, `manager_name`, `status`, `created_at`, `updated_at`) VALUES
(2, 'Kigali Main Branch', 'KGL001', '+250788000000', 'kigali@example.com', 'Kigali, Rwanda', 'John Manager', 'active', '2026-06-22 13:37:24', '2026-06-22 13:37:24');

-- --------------------------------------------------------

--
-- Table structure for table `calendar_events`
--

CREATE TABLE `calendar_events` (
  `id` bigint(20) NOT NULL,
  `title` varchar(200) NOT NULL,
  `description` text DEFAULT NULL,
  `event_type` enum('loan_reminder','repayment_reminder','collection_visit','borrower_follow_up','meeting','other') DEFAULT 'other',
  `loan_id` bigint(20) DEFAULT NULL,
  `borrower_id` bigint(20) DEFAULT NULL,
  `assigned_to` bigint(20) DEFAULT NULL,
  `created_by` bigint(20) NOT NULL,
  `start_datetime` datetime NOT NULL,
  `end_datetime` datetime DEFAULT NULL,
  `status` enum('scheduled','completed','cancelled') DEFAULT 'scheduled',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `cash_flow_types`
--

CREATE TABLE `cash_flow_types` (
  `id` bigint(20) NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `cash_flow_types`
--

INSERT INTO `cash_flow_types` (`id`, `name`, `description`, `created_at`, `updated_at`) VALUES
(1, 'Operating activities', NULL, '2026-06-29 20:27:41', '2026-06-30 19:11:13'),
(2, 'Investing activities', NULL, '2026-06-29 20:27:41', '2026-06-30 19:11:13'),
(3, 'Financing activities', NULL, '2026-06-29 20:27:41', '2026-06-30 19:11:13'),
(4, 'Cash Flow from taxes', NULL, '2026-06-29 20:27:41', '2026-06-30 19:11:13'),
(5, 'Non-operating activities', NULL, '2026-06-29 20:27:41', '2026-06-30 19:11:13'),
(6, 'Non Applicable', NULL, '2026-06-29 20:27:41', '2026-06-30 19:11:13');

-- --------------------------------------------------------

--
-- Table structure for table `chart_of_accounts`
--

CREATE TABLE `chart_of_accounts` (
  `id` bigint(20) NOT NULL,
  `code` varchar(20) DEFAULT NULL,
  `name` varchar(200) DEFAULT NULL,
  `account_type` bigint(20) NOT NULL,
  `account_group_id` bigint(20) NOT NULL,
  `bring_forward` tinyint(1) DEFAULT 0,
  `locked` tinyint(1) DEFAULT NULL,
  `parent_id` bigint(20) DEFAULT NULL,
  `cash_flow_type_id` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `company_name` varchar(150) DEFAULT NULL,
  `ledger` varchar(50) DEFAULT NULL,
  `updated_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `chart_of_accounts`
--

INSERT INTO `chart_of_accounts` (`id`, `code`, `name`, `account_type`, `account_group_id`, `bring_forward`, `locked`, `parent_id`, `cash_flow_type_id`, `created_at`, `company_name`, `ledger`, `updated_at`) VALUES
(1, '1010', 'Cash', 1, 1, 1, 1, NULL, 2, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(2, '1110', 'Lender Investments', 2, 1, 1, 1, NULL, 2, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(3, '1190', 'Inter-Branch Transfer', 3, 1, 1, 1, NULL, NULL, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(4, '1210', 'Gross Loans - Principal', 4, 1, 1, 1, NULL, 1, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(5, '1310', 'Receivable - Interest on Loans', 5, 1, 1, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(6, '1320', 'Receivable - Fee and Commission on Loans', 5, 1, 1, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(7, '1330', 'Receivable - Penalty on Loans', 5, 1, 1, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(8, '1340', 'Receivable - Revenue on Borrower Saving Deposits', 5, 1, 1, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(9, '1350', 'Receivable - Revenue on Investor Deposits', 5, 1, 1, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(10, '1360', 'Receivable - Non-operating Revenue', 5, 1, 1, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(11, '1510', 'Current Assets', 3, 1, 1, 1, NULL, 2, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(12, '1610', 'Non-current Asset', 6, 1, 1, 1, NULL, 2, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(13, '1611', 'Accumulated Depreciation and Amortization', 6, 1, 1, 1, NULL, 2, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(14, '1710', 'Deferred Capitalized Fee Income', 7, 1, 1, 1, NULL, 1, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(15, '1810', 'Borrower Term Deposits', 8, 2, 1, 1, NULL, NULL, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(16, '1820', 'Investor Term Deposits', 9, 2, 1, 1, NULL, NULL, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(17, '2010', 'Payable - On Borrower Saving Deposits', 10, 2, 1, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(18, '2020', 'Payable - On Investor Deposits', 10, 2, 1, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(19, '2030', 'Payable - On Merchant Borrowings', 10, 2, 1, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(20, '2040', 'Payable - Payroll Expenses', 10, 2, 1, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(21, '2050', 'Payable - Non-operating Expenses', 10, 2, 1, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(22, '2060', 'Payable - Miscellaneous Expenses', 10, 2, 1, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(23, '2063', 'Payable - Withholding Tax on Borrower Savings', 10, 2, 1, 1, NULL, NULL, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(24, '2064', 'Payable - Withholding Tax on Investor Deposits', 10, 2, 1, 1, NULL, NULL, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(25, '2070', 'Payable - Fee and Commission on Loans', 10, 2, 1, 1, NULL, 1, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(26, '2110', 'Current Liabilities', 11, 2, 1, 1, NULL, 1, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(27, '2192', 'Accounts Payable', 12, 2, 1, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(28, '2310', 'Borrower Saving Deposits', 8, 2, 1, 1, NULL, 1, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(29, '2410', 'Investor Deposits', 9, 2, 1, 1, NULL, 1, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(30, '2610', 'Accumulated Loan Impairment', 13, 2, 1, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(31, '2810', 'Income Tax Liability', 11, 2, 1, 1, NULL, 4, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(32, '3010', 'Branch Equity', 14, 3, 1, 1, NULL, 3, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(33, '3110', 'Retained Earnings (previous years)', 15, 3, 1, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(34, '4010', 'Interest on Loans', 16, 4, 0, 1, NULL, 1, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(35, '4020', 'Fee and Commission on Loans', 16, 4, 0, 1, NULL, 1, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(36, '4030', 'Penalty on Loans', 16, 4, 0, 1, NULL, 1, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(37, '4050', 'Revenue from Defaulted Loans - Principal', 16, 4, 0, 1, NULL, 1, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(38, '4060', 'Revenue from Restructured Loans', 16, 4, 0, 1, NULL, 1, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(39, '4110', 'Revenue from Capitalized Fees', 16, 4, 0, 1, NULL, 1, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(40, '4210', 'Revenue from Borrower Saving Deposits', 17, 4, 0, 1, NULL, 1, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(41, '4310', 'Revenue from Investor Deposits', 17, 4, 0, 1, NULL, 1, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(42, '4510', 'Non-operating Revenue', 18, 4, 0, 1, NULL, 5, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(43, '4610', 'Subsidy', 19, 4, 0, 1, NULL, 3, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(44, '5110', 'Provision for Impairment - Loan Principal', 20, 5, 0, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(45, '5111', 'Provision for Impairment - Interest on Loans', 20, 5, 0, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(46, '5112', 'Provision for Impairment - Fees and Commission on Loans', 20, 5, 0, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(47, '5113', 'Provision for Impairment - Penalty on Loans', 20, 5, 0, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(48, '5120', 'Default - Loan Principal', 21, 5, 0, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(49, '5121', 'Default - Interest on Loans', 21, 5, 0, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(50, '5122', 'Default - Fees and Commission on Loans', 21, 5, 0, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(51, '5123', 'Default - Penalty on Loans', 21, 5, 0, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(52, '5130', 'Depreciation and Amortization Expenses', 22, 5, 0, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(53, '5140', 'Restructured - Loan Principal', 23, 5, 0, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(54, '5141', 'Restructured - Interest on Loans', 23, 5, 0, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(55, '5142', 'Restructured - Fees and Commission on Loans', 23, 5, 0, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(56, '5143', 'Restructured - Penalty on Loans', 23, 5, 0, 1, NULL, 6, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(57, '5150', 'Loss on Asset Disposal', 24, 5, 0, 1, NULL, 1, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(58, '5210', 'Payroll Expenses', 25, 5, 0, 1, NULL, 1, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(59, '5230', 'Exchange Rate Losses (Gains)', 25, 5, 0, 1, NULL, 1, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(60, '5310', 'Expenses on Borrower Saving Deposits', 26, 5, 0, 1, NULL, 1, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(61, '5410', 'Expenses on Investor Deposits', 26, 5, 0, 1, NULL, 1, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(62, '5510', 'Expense on Merchant Borrowings', 27, 5, 0, 1, NULL, 3, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(63, '5610', 'Non-operating Expenses', 28, 5, 0, 1, NULL, 5, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(64, '5710', 'Income Tax Expense', 29, 5, 0, 1, NULL, 4, '2026-06-30 19:11:57', 'Great Company Admin', 'View', '2026-06-30 19:11:57'),
(65, '5220', 'Rent Expense', 30, 5, 0, 1, NULL, 1, '2026-07-08 10:03:47', 'Great Company Admin', 'View', '2026-07-08 10:03:47'),
(66, '5221', 'Utilities Expense', 30, 5, 0, 1, NULL, 1, '2026-07-08 10:03:47', 'Great Company Admin', 'View', '2026-07-08 10:03:47'),
(67, '5222', 'Fuel & Transport Expense', 30, 5, 0, 1, NULL, 1, '2026-07-08 10:03:47', 'Great Company Admin', 'View', '2026-07-08 10:03:47'),
(68, '5223', 'Office Supplies Expense', 30, 5, 0, 1, NULL, 1, '2026-07-08 10:03:47', 'Great Company Admin', 'View', '2026-07-08 10:03:47'),
(69, '5224', 'Repairs & Maintenance Expense', 30, 5, 0, 1, NULL, 1, '2026-07-08 10:03:47', 'Great Company Admin', 'View', '2026-07-08 10:03:47'),
(70, '5225', 'Communication & Internet Expense', 30, 5, 0, 1, NULL, 1, '2026-07-08 10:03:47', 'Great Company Admin', 'View', '2026-07-08 10:03:47'),
(71, '5226', 'Marketing Expense', 30, 5, 0, 1, NULL, 1, '2026-07-08 10:03:47', 'Great Company Admin', 'View', '2026-07-08 10:03:47'),
(72, '5227', 'Bank Charges', 30, 5, 0, 1, NULL, 1, '2026-07-08 10:03:47', 'Great Company Admin', 'View', '2026-07-08 10:03:47'),
(73, '5228', 'Other Operating Expenses', 30, 5, 0, 1, NULL, 1, '2026-07-08 10:03:47', 'Great Company Admin', 'View', '2026-07-08 10:03:47'),
(90, '1620', 'Land', 6, 1, 1, 0, 12, 2, '2026-07-13 15:09:48', 'Great Company Admin', 'View', '2026-07-13 15:09:48'),
(91, '1630', 'Buildings', 6, 1, 1, 0, 12, 2, '2026-07-13 15:09:48', 'Great Company Admin', 'View', '2026-07-13 15:09:48'),
(92, '1640', 'Motor Vehicles', 6, 1, 1, 0, 12, 2, '2026-07-13 15:09:48', 'Great Company Admin', 'View', '2026-07-13 15:09:48'),
(93, '1650', 'Computer and IT Equipment', 6, 1, 1, 0, 12, 2, '2026-07-13 15:09:48', 'Great Company Admin', 'View', '2026-07-13 15:09:48'),
(94, '1660', 'Furniture and Office Equipment', 6, 1, 1, 0, 12, 2, '2026-07-13 15:09:48', 'Great Company Admin', 'View', '2026-07-13 15:09:48'),
(95, '1670', 'Machinery and Equipment', 6, 1, 1, 0, 12, 2, '2026-07-13 15:09:48', 'Great Company Admin', 'View', '2026-07-13 15:09:48'),
(96, '1680', 'Leasehold Improvements', 6, 1, 1, 0, 12, 2, '2026-07-13 15:09:48', 'Great Company Admin', 'View', '2026-07-13 15:09:48'),
(97, '1685', 'Construction in Progress', 6, 1, 1, 0, 12, 2, '2026-07-13 15:09:48', 'Great Company Admin', 'View', '2026-07-13 15:09:48'),
(98, '4520', 'Gain on Asset Disposal', 18, 4, 0, 0, 42, 1, '2026-07-14 13:49:45', 'Great Company Admin', 'View', '2026-07-14 13:49:45');

-- --------------------------------------------------------

--
-- Table structure for table `collaterals`
--

CREATE TABLE `collaterals` (
  `id` bigint(20) NOT NULL,
  `asset_details` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`asset_details`)),
  `collateral_name` varchar(255) NOT NULL,
  `collateral_number` varchar(30) NOT NULL,
  `condition_status` varchar(50) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `created_by` bigint(20) DEFAULT NULL,
  `description` text DEFAULT NULL,
  `estimated_value` decimal(18,2) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `valuation_date` date NOT NULL,
  `collateral_type_id` bigint(20) NOT NULL,
  `loan_id` bigint(20) NOT NULL,
  `status_id` bigint(20) NOT NULL,
  `collateral_image_path` varchar(500) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `collateral_documents`
--

CREATE TABLE `collateral_documents` (
  `id` bigint(20) NOT NULL,
  `collateral_id` bigint(20) NOT NULL,
  `document_name` varchar(255) NOT NULL,
  `file_path` varchar(500) NOT NULL,
  `issue_date` date DEFAULT NULL,
  `expiry_date` date DEFAULT NULL,
  `uploaded_by` bigint(20) DEFAULT NULL,
  `status` enum('active','expired','rejected') DEFAULT 'active',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `file_size` bigint(20) DEFAULT NULL,
  `mime_type` varchar(100) DEFAULT NULL,
  `original_file_name` varchar(255) NOT NULL,
  `stored_file_name` varchar(255) NOT NULL,
  `uploaded_at` datetime(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `collateral_images`
--

CREATE TABLE `collateral_images` (
  `id` bigint(20) NOT NULL,
  `collateral_id` bigint(20) NOT NULL,
  `original_file_name` varchar(255) NOT NULL,
  `stored_file_name` varchar(255) NOT NULL,
  `file_path` varchar(500) NOT NULL,
  `mime_type` varchar(100) DEFAULT NULL,
  `file_size` bigint(20) DEFAULT NULL,
  `uploaded_by` bigint(20) DEFAULT NULL,
  `uploaded_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `collateral_statuses`
--

CREATE TABLE `collateral_statuses` (
  `id` bigint(20) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` text DEFAULT NULL,
  `name` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `collateral_statuses`
--

INSERT INTO `collateral_statuses` (`id`, `created_at`, `description`, `name`) VALUES
(1, '2026-07-04 07:46:36.000000', 'pledged', 'PLEDGED'),
(2, '2026-07-04 07:46:36.000000', 'with borrower', 'WITH_BORROWER'),
(3, '2026-07-04 07:46:36.000000', 'deposited in branch', 'DEPOSITED_IN_BRANCH'),
(4, '2026-07-04 07:46:36.000000', 'returned', 'RETURNED'),
(5, '2026-07-04 07:46:36.000000', 'repossession initiated', 'REPOSSESSION_INITIATED'),
(6, '2026-07-04 07:46:36.000000', 'repossessed', 'REPOSSESSED'),
(7, '2026-07-04 07:46:36.000000', 'under auction', 'UNDER_AUCTION'),
(8, '2026-07-04 07:46:36.000000', 'sold', 'SOLD'),
(9, '2026-07-04 07:46:36.000000', 'lost', 'LOST');

-- --------------------------------------------------------

--
-- Table structure for table `collateral_types`
--

CREATE TABLE `collateral_types` (
  `id` bigint(20) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` text DEFAULT NULL,
  `name` varchar(100) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `collateral_types`
--

INSERT INTO `collateral_types` (`id`, `created_at`, `description`, `name`) VALUES
(1, '2026-07-04 07:46:36.000000', 'Vehicle collateral', 'Vehicle'),
(2, '2026-07-04 07:46:36.000000', 'Land collateral', 'Land'),
(3, '2026-07-04 07:46:36.000000', 'Building collateral', 'Building'),
(4, '2026-07-04 07:46:36.000000', 'Machinery collateral', 'Machinery'),
(5, '2026-07-04 07:46:36.000000', 'Equipment collateral', 'Equipment'),
(6, '2026-07-04 07:46:36.000000', 'Gold collateral', 'Gold'),
(7, '2026-07-04 07:46:36.000000', 'Livestock collateral', 'Livestock'),
(8, '2026-07-04 07:46:36.000000', 'Cash Deposit collateral', 'Cash Deposit'),
(9, '2026-07-04 07:46:36.000000', 'Other collateral', 'Other');

-- --------------------------------------------------------

--
-- Table structure for table `collection_actions`
--

CREATE TABLE `collection_actions` (
  `id` bigint(20) NOT NULL,
  `loan_id` bigint(20) NOT NULL,
  `action_type` enum('call','sms','email','visit','promise_to_pay','follow_up','other') NOT NULL,
  `action_date` datetime NOT NULL,
  `result` enum('successful','not_reached','promised_to_pay','refused_to_pay','rescheduled','other') DEFAULT 'other',
  `promised_payment_date` date DEFAULT NULL,
  `promised_amount` decimal(15,2) DEFAULT NULL,
  `notes` text DEFAULT NULL,
  `performed_by` bigint(20) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `collection_notes`
--

CREATE TABLE `collection_notes` (
  `id` bigint(20) NOT NULL,
  `loan_id` bigint(20) NOT NULL,
  `note` text NOT NULL,
  `follow_up_date` date DEFAULT NULL,
  `created_by` bigint(20) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `depreciation_methods`
--

CREATE TABLE `depreciation_methods` (
  `id` bigint(20) NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` text DEFAULT NULL,
  `is_active` bit(1) NOT NULL DEFAULT b'1',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `depreciation_methods`
--

INSERT INTO `depreciation_methods` (`id`, `name`, `description`, `is_active`, `created_at`, `updated_at`) VALUES
(1, 'Straight Line', 'Depreciation is charged equally over the useful life of the asset.', b'1', '2026-07-13 19:39:06', '2026-07-13 19:39:06'),
(2, 'No Depreciation', 'Used for assets that are not depreciated, such as land.', b'1', '2026-07-13 19:39:06', '2026-07-13 19:39:06');

-- --------------------------------------------------------

--
-- Table structure for table `disbursers`
--

CREATE TABLE `disbursers` (
  `id` bigint(20) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` varchar(255) DEFAULT NULL,
  `email` varchar(150) DEFAULT NULL,
  `name` varchar(150) NOT NULL,
  `phone` varchar(30) DEFAULT NULL,
  `status` varchar(20) NOT NULL,
  `updated_at` datetime(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `document_types`
--

CREATE TABLE `document_types` (
  `id` bigint(20) NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` text DEFAULT NULL,
  `status` varchar(20) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `document_types`
--

INSERT INTO `document_types` (`id`, `name`, `description`, `status`, `created_at`) VALUES
(1, 'National ID', 'Government identity document', 'active', '2026-06-22 21:21:10'),
(2, 'Proof of residence', 'This is the document we request from the user to confirm his/her residence.', 'active', '2026-06-23 07:38:49'),
(3, 'Bank statement', 'This document requested from the user to see if he will be able to pay the loan based on the transactions done on his bank account', 'active', '2026-06-23 07:39:45');

-- --------------------------------------------------------

--
-- Table structure for table `email_logs`
--

CREATE TABLE `email_logs` (
  `id` bigint(20) NOT NULL,
  `recipient_email` varchar(150) NOT NULL,
  `subject` varchar(255) NOT NULL,
  `message` longtext NOT NULL,
  `status` enum('pending','sent','failed') DEFAULT 'pending',
  `related_type` varchar(100) DEFAULT NULL,
  `related_id` bigint(20) DEFAULT NULL,
  `sent_by` bigint(20) DEFAULT NULL,
  `sent_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `employees`
--

CREATE TABLE `employees` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `branch_id` bigint(20) DEFAULT NULL,
  `employee_number` varchar(50) NOT NULL,
  `first_name` varchar(100) NOT NULL,
  `last_name` varchar(100) NOT NULL,
  `gender` enum('male','female','other') DEFAULT NULL,
  `date_of_birth` date DEFAULT NULL,
  `phone` varchar(30) DEFAULT NULL,
  `email` varchar(150) DEFAULT NULL,
  `address` text DEFAULT NULL,
  `job_title` varchar(100) DEFAULT NULL,
  `department` varchar(100) DEFAULT NULL,
  `employment_type` enum('full_time','part_time','contract','intern') DEFAULT 'full_time',
  `hire_date` date DEFAULT NULL,
  `basic_salary` decimal(15,2) DEFAULT 0.00,
  `status` enum('active','inactive','terminated') DEFAULT 'active',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `expenses`
--

CREATE TABLE `expenses` (
  `id` bigint(20) NOT NULL,
  `amount` decimal(15,2) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `description` text DEFAULT NULL,
  `expense_date` date NOT NULL,
  `expense_number` varchar(30) NOT NULL,
  `next_run_date` date DEFAULT NULL,
  `recurring` bit(1) NOT NULL,
  `recurring_frequency` enum('DAILY','MONTHLY','QUARTERLY','WEEKLY','YEARLY') DEFAULT NULL,
  `status` enum('APPROVED','COMPLETED','DRAFT','PAID','REJECTED','SUBMITTED') NOT NULL,
  `tax_amount` decimal(15,2) DEFAULT NULL,
  `updated_at` datetime(6) NOT NULL,
  `branch_id` bigint(20) NOT NULL,
  `cash_account_id` bigint(20) NOT NULL,
  `category_id` bigint(20) NOT NULL,
  `created_by` bigint(20) DEFAULT NULL,
  `loan_id` bigint(20) DEFAULT NULL,
  `vendor_id` bigint(20) DEFAULT NULL,
  `accounting_journal_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `expense_categories`
--

CREATE TABLE `expense_categories` (
  `id` bigint(20) NOT NULL,
  `description` text DEFAULT NULL,
  `name` varchar(100) NOT NULL,
  `active` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT current_timestamp(6),
  `updated_at` datetime(6) NOT NULL DEFAULT current_timestamp(6),
  `expense_account_id` bigint(20) DEFAULT NULL,
  `expense_type` varchar(30) NOT NULL DEFAULT 'OPERATING'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `expense_categories`
--

INSERT INTO `expense_categories` (`id`, `description`, `name`, `active`, `created_at`, `updated_at`, `expense_account_id`, `expense_type`) VALUES
(1, 'Office and branch rental expenses', 'Office Rent', b'1', '2026-07-04 19:52:34.573820', '2026-07-04 19:52:34.573820', 65, 'OPERATING'),
(2, 'Employee salaries and benefits', 'Salaries & Wages', b'1', '2026-07-04 19:52:34.573820', '2026-07-04 19:52:34.573820', 58, 'OPERATING'),
(3, 'Electricity, water and internet', 'Utilities', b'1', '2026-07-04 19:52:34.573820', '2026-07-04 19:52:34.573820', 66, 'OPERATING'),
(4, 'Stationery and office consumables', 'Office Supplies', b'1', '2026-07-04 19:52:34.573820', '2026-07-04 19:52:34.573820', 68, 'OPERATING'),
(5, 'Fuel and travel expenses', 'Fuel & Transport', b'1', '2026-07-04 19:52:34.573820', '2026-07-04 19:52:34.573820', 67, 'OPERATING'),
(6, 'Bank service charges', 'Bank Charges', b'1', '2026-07-04 19:52:34.573820', '2026-07-04 19:52:34.573820', 72, 'OPERATING'),
(7, 'Collection and loan recovery costs', 'Loan Recovery Expenses', b'1', '2026-07-04 19:52:34.573820', '2026-07-04 19:52:34.573820', 73, 'OPERATING'),
(8, 'Marketing and promotional expenses', 'Marketing & Advertising', b'1', '2026-07-04 19:52:34.573820', '2026-07-04 19:52:34.573820', 71, 'OPERATING'),
(9, 'Software licenses and IT services', 'Software & IT', b'1', '2026-07-04 19:52:34.573820', '2026-07-04 19:52:34.573820', 70, 'OPERATING'),
(10, 'Purchase of office equipment', 'Equipment Purchase', b'1', '2026-07-04 19:52:34.573820', '2026-07-04 19:52:34.573820', 12, 'OPERATING'),
(11, 'Legal and court expenses', 'Legal Fees', b'1', '2026-07-04 19:52:34.573820', '2026-07-04 19:52:34.573820', 63, 'OPERATING'),
(12, 'Other approved business expenses', 'Miscellaneous', b'1', '2026-07-04 19:52:34.573820', '2026-07-04 19:52:34.573820', 73, 'OPERATING');

-- --------------------------------------------------------

--
-- Table structure for table `expense_files`
--

CREATE TABLE `expense_files` (
  `id` bigint(20) NOT NULL,
  `file_name` varchar(255) NOT NULL,
  `file_path` varchar(500) NOT NULL,
  `file_size` bigint(20) DEFAULT NULL,
  `uploaded_at` datetime(6) NOT NULL,
  `expense_id` bigint(20) NOT NULL,
  `uploaded_by` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `generated_loan_penalties`
--

CREATE TABLE `generated_loan_penalties` (
  `id` bigint(20) NOT NULL,
  `loan_id` bigint(20) NOT NULL,
  `repayment_schedule_id` bigint(20) DEFAULT NULL,
  `penalty_date` date NOT NULL,
  `penalty_reason` enum('AFTER_MATURITY','LATE_REPAYMENT') NOT NULL,
  `calculation_base` decimal(15,2) NOT NULL,
  `penalty_rate` decimal(15,4) DEFAULT NULL,
  `penalty_amount` decimal(15,2) NOT NULL,
  `paid_amount` decimal(15,2) NOT NULL DEFAULT 0.00,
  `waived_amount` decimal(15,2) NOT NULL DEFAULT 0.00,
  `outstanding_amount` decimal(15,2) NOT NULL,
  `status` enum('CANCELLED','OUTSTANDING','PAID','PARTIALLY_PAID','WAIVED') NOT NULL,
  `journal_entry_id` bigint(20) DEFAULT NULL,
  `created_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ;

-- --------------------------------------------------------

--
-- Table structure for table `import_batches`
--

CREATE TABLE `import_batches` (
  `id` bigint(20) NOT NULL,
  `import_type` varchar(100) NOT NULL,
  `file_name` varchar(255) DEFAULT NULL,
  `file_path` varchar(500) DEFAULT NULL,
  `total_records` int(11) DEFAULT 0,
  `successful_records` int(11) DEFAULT 0,
  `failed_records` int(11) DEFAULT 0,
  `status` enum('pending','processing','completed','failed') DEFAULT 'pending',
  `uploaded_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `inter_bank_transfers`
--

CREATE TABLE `inter_bank_transfers` (
  `id` bigint(20) NOT NULL,
  `transfer_number` varchar(50) NOT NULL,
  `from_bank_account_id` bigint(20) NOT NULL,
  `to_bank_account_id` bigint(20) NOT NULL,
  `amount` decimal(15,2) NOT NULL,
  `transfer_date` date NOT NULL,
  `reference_number` varchar(100) DEFAULT NULL,
  `description` text DEFAULT NULL,
  `status` enum('pending','completed','cancelled') DEFAULT 'pending',
  `created_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `journal_entries`
--

CREATE TABLE `journal_entries` (
  `id` bigint(20) NOT NULL,
  `journal_date` date NOT NULL,
  `reference` varchar(100) DEFAULT NULL,
  `description` text DEFAULT NULL,
  `created_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `journal_entries`
--

INSERT INTO `journal_entries` (`id`, `journal_date`, `reference`, `description`, `created_by`, `created_at`) VALUES
(1, '2026-07-31', 'LOAN-DISBURSEMENT-1', 'Loan disbursement for loan 1000009', 1, '2026-07-31 16:32:16');

-- --------------------------------------------------------

--
-- Table structure for table `journal_entry_lines`
--

CREATE TABLE `journal_entry_lines` (
  `id` bigint(20) NOT NULL,
  `journal_entry_id` bigint(20) NOT NULL,
  `account_id` bigint(20) NOT NULL,
  `debit_amount` decimal(15,2) DEFAULT 0.00,
  `credit_amount` decimal(15,2) DEFAULT 0.00,
  `description` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `journal_entry_lines`
--

INSERT INTO `journal_entry_lines` (`id`, `journal_entry_id`, `account_id`, `debit_amount`, `credit_amount`, `description`) VALUES
(1, 1, 4, 2000000.00, 0.00, 'Debit Gross Loans - Principal'),
(2, 1, 1, 0.00, 2000000.00, 'Credit source cash/bank account');

-- --------------------------------------------------------

--
-- Table structure for table `loans`
--

CREATE TABLE `loans` (
  `id` bigint(20) NOT NULL,
  `branch_id` bigint(20) NOT NULL,
  `borrower_id` bigint(20) NOT NULL,
  `loan_product_id` bigint(20) DEFAULT NULL,
  `loan_number` varchar(30) NOT NULL,
  `loan_account` varchar(30) NOT NULL,
  `loan_purpose` text DEFAULT NULL,
  `economic_sector` varchar(30) NOT NULL,
  `applied_amount` decimal(15,2) DEFAULT NULL,
  `approved_amount` decimal(15,2) DEFAULT NULL,
  `disbursed_amount` decimal(15,2) DEFAULT NULL,
  `interest_rate` decimal(5,2) DEFAULT NULL,
  `interest_rate_method` varchar(40) NOT NULL,
  `currency` varchar(3) DEFAULT 'RWF',
  `loan_term_months` int(11) DEFAULT NULL,
  `maturity_date` date DEFAULT NULL,
  `repayment_frequency` varchar(20) NOT NULL,
  `status` varchar(30) NOT NULL,
  `loan_officer_id` bigint(20) DEFAULT NULL,
  `submitted_by` bigint(20) DEFAULT NULL,
  `approved_by` bigint(20) DEFAULT NULL,
  `disbursed_by` bigint(20) DEFAULT NULL,
  `returned_by` bigint(20) DEFAULT NULL,
  `application_date` datetime DEFAULT current_timestamp(),
  `submitted_at` datetime DEFAULT NULL,
  `approval_date` datetime DEFAULT NULL,
  `disbursement_date` datetime DEFAULT NULL,
  `returned_at` datetime DEFAULT NULL,
  `first_repayment_date` date DEFAULT NULL,
  `last_payment_date` date DEFAULT NULL,
  `notes` text DEFAULT NULL,
  `return_reason` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `installments_outstanding` int(11) NOT NULL,
  `installments_paid` int(11) NOT NULL,
  `interest_balance` decimal(15,2) DEFAULT NULL,
  `loan_balance` decimal(15,2) DEFAULT NULL,
  `principal_balance` decimal(15,2) DEFAULT NULL,
  `total_amount_paid` decimal(15,2) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `loans`
--

INSERT INTO `loans` (`id`, `branch_id`, `borrower_id`, `loan_product_id`, `loan_number`, `loan_account`, `loan_purpose`, `economic_sector`, `applied_amount`, `approved_amount`, `disbursed_amount`, `interest_rate`, `interest_rate_method`, `currency`, `loan_term_months`, `maturity_date`, `repayment_frequency`, `status`, `loan_officer_id`, `submitted_by`, `approved_by`, `disbursed_by`, `returned_by`, `application_date`, `submitted_at`, `approval_date`, `disbursement_date`, `returned_at`, `first_repayment_date`, `last_payment_date`, `notes`, `return_reason`, `created_at`, `updated_at`, `installments_outstanding`, `installments_paid`, `interest_balance`, `loan_balance`, `principal_balance`, `total_amount_paid`) VALUES
(1, 2, 7, 1, '1000009', 'LA-1000009', 'Loan for business expansion', 'other', 2000000.00, 2000000.00, 2000000.00, 10.00, 'flat_rate', 'RWF', 12, NULL, 'monthly', 'disbursed', 1, 1, 1, NULL, NULL, '2026-07-31 18:31:23', '2026-07-31 16:32:02', '2026-07-31 18:32:07', '2026-07-31 16:32:11', NULL, NULL, NULL, NULL, NULL, '2026-07-31 16:31:23', '2026-08-01 12:26:33', 12, 0, 2400000.00, 4400000.00, 2000000.00, 0.00);

-- --------------------------------------------------------

--
-- Table structure for table `loan_approval_history`
--

CREATE TABLE `loan_approval_history` (
  `id` bigint(20) NOT NULL,
  `loan_id` bigint(20) NOT NULL,
  `action` varchar(30) NOT NULL,
  `remarks` text DEFAULT NULL,
  `performed_by` bigint(20) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `loan_approval_history`
--

INSERT INTO `loan_approval_history` (`id`, `loan_id`, `action`, `remarks`, `performed_by`, `created_at`) VALUES
(1, 1, 'submitted', 'Submitted for approval from the Loans page', 1, '2026-07-31 16:32:02'),
(2, 1, 'approved', '', 1, '2026-07-31 16:32:07');

-- --------------------------------------------------------

--
-- Table structure for table `loan_collaterals`
--

CREATE TABLE `loan_collaterals` (
  `id` bigint(20) NOT NULL,
  `loan_id` bigint(20) NOT NULL,
  `product_name` varchar(255) NOT NULL,
  `register_date` date NOT NULL,
  `collateral_type` enum('automobiles','land','equipment','other') NOT NULL,
  `description` text DEFAULT NULL,
  `estimated_value` decimal(15,2) NOT NULL,
  `current_value` decimal(15,2) DEFAULT NULL,
  `location` varchar(255) DEFAULT NULL,
  `condition_status` enum('New','Good','Fair','Poor','Damaged') DEFAULT 'Good',
  `insurance_details` text DEFAULT NULL,
  `valuation_date` date DEFAULT NULL,
  `valuated_by` varchar(100) DEFAULT NULL,
  `status` enum('Deposited into Branch','Collateral with Borrower','Returned to Borrower','Repossession Initiated','Repossessed','Under Auction','Sold','Lost') DEFAULT 'Deposited into Branch',
  `status_date` date DEFAULT NULL,
  `notes` text DEFAULT NULL,
  `serial_number` varchar(100) DEFAULT NULL,
  `model_name` varchar(100) DEFAULT NULL,
  `model_number` varchar(100) DEFAULT NULL,
  `colour` varchar(50) DEFAULT NULL,
  `date_of_manufacture` date DEFAULT NULL,
  `registration_number` varchar(50) DEFAULT NULL,
  `mileage` varchar(20) DEFAULT NULL,
  `engine_number` varchar(50) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `loan_collateral_leases`
--

CREATE TABLE `loan_collateral_leases` (
  `id` bigint(20) NOT NULL,
  `asset_description` text NOT NULL,
  `asset_location` text DEFAULT NULL,
  `asset_type` varchar(50) NOT NULL,
  `asset_value` decimal(15,2) NOT NULL,
  `collateral_amount` decimal(15,2) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `insurance_expiry_date` date DEFAULT NULL,
  `insurance_policy_number` varchar(100) DEFAULT NULL,
  `notes` text DEFAULT NULL,
  `ownership_type` varchar(50) DEFAULT NULL,
  `registration_number` varchar(100) DEFAULT NULL,
  `status` varchar(20) NOT NULL,
  `title_deed_number` varchar(100) DEFAULT NULL,
  `updated_at` datetime(6) NOT NULL,
  `valuation_amount` decimal(15,2) DEFAULT NULL,
  `valuation_date` date DEFAULT NULL,
  `loan_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `loan_disbursements`
--

CREATE TABLE `loan_disbursements` (
  `id` bigint(20) NOT NULL,
  `loan_id` bigint(20) NOT NULL,
  `amount` decimal(15,2) NOT NULL,
  `disbursement_date` datetime NOT NULL,
  `payment_method` varchar(20) DEFAULT NULL,
  `reference_number` varchar(100) DEFAULT NULL,
  `notes` text DEFAULT NULL,
  `disbursed_by` bigint(20) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `accounting_journal_id` bigint(20) DEFAULT NULL,
  `source_account_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `loan_disbursements`
--

INSERT INTO `loan_disbursements` (`id`, `loan_id`, `amount`, `disbursement_date`, `payment_method`, `reference_number`, `notes`, `disbursed_by`, `created_at`, `accounting_journal_id`, `source_account_id`) VALUES
(1, 1, 2000000.00, '2026-07-31 16:32:11', 'cash', NULL, '', 1, '2026-07-31 16:32:16', 1, 1);

-- --------------------------------------------------------

--
-- Table structure for table `loan_fees`
--

CREATE TABLE `loan_fees` (
  `id` bigint(20) NOT NULL,
  `loan_id` bigint(20) NOT NULL,
  `fee_name` varchar(100) NOT NULL,
  `fee_type` enum('application','processing','disbursement','management','insurance','other') DEFAULT 'other',
  `amount` decimal(15,2) NOT NULL,
  `is_paid` tinyint(1) DEFAULT 0,
  `paid_date` date DEFAULT NULL,
  `notes` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `loan_files`
--

CREATE TABLE `loan_files` (
  `id` bigint(20) NOT NULL,
  `is_deleted` bit(1) NOT NULL,
  `deleted_at` datetime(6) DEFAULT NULL,
  `deleted_by` bigint(20) DEFAULT NULL,
  `description` text DEFAULT NULL,
  `document_type` varchar(100) DEFAULT NULL,
  `file_extension` varchar(20) DEFAULT NULL,
  `file_size` bigint(20) NOT NULL,
  `mime_type` varchar(150) DEFAULT NULL,
  `original_file_name` varchar(255) NOT NULL,
  `storage_path` text NOT NULL,
  `stored_file_name` varchar(255) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `uploaded_at` datetime(6) NOT NULL,
  `uploaded_by` bigint(20) DEFAULT NULL,
  `folder_id` bigint(20) NOT NULL,
  `loan_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `loan_file_audit_logs`
--

CREATE TABLE `loan_file_audit_logs` (
  `id` bigint(20) NOT NULL,
  `action` varchar(50) NOT NULL,
  `details` text DEFAULT NULL,
  `file_id` bigint(20) DEFAULT NULL,
  `folder_id` bigint(20) DEFAULT NULL,
  `performed_at` datetime(6) NOT NULL,
  `performed_by` bigint(20) DEFAULT NULL,
  `loan_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `loan_file_folders`
--

CREATE TABLE `loan_file_folders` (
  `id` bigint(20) NOT NULL,
  `is_active` bit(1) NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `created_by` bigint(20) DEFAULT NULL,
  `description` text DEFAULT NULL,
  `name` varchar(150) NOT NULL,
  `is_root` bit(1) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `loan_id` bigint(20) NOT NULL,
  `parent_folder_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `loan_guarantors`
--

CREATE TABLE `loan_guarantors` (
  `id` bigint(20) NOT NULL,
  `loan_id` bigint(20) NOT NULL,
  `first_name` varchar(100) NOT NULL,
  `last_name` varchar(100) NOT NULL,
  `national_id` varchar(50) DEFAULT NULL,
  `phone` varchar(20) NOT NULL,
  `email` varchar(100) DEFAULT NULL,
  `address` text DEFAULT NULL,
  `occupation` varchar(100) DEFAULT NULL,
  `employer_name` varchar(200) DEFAULT NULL,
  `monthly_income` decimal(15,2) DEFAULT NULL,
  `relationship_to_borrower` varchar(100) DEFAULT NULL,
  `guaranteed_amount` decimal(15,2) DEFAULT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'pending',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `country` varchar(100) DEFAULT NULL,
  `description` text DEFAULT NULL,
  `file` text DEFAULT NULL,
  `photo` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `loan_officers`
--

CREATE TABLE `loan_officers` (
  `id` bigint(20) NOT NULL,
  `branch_id` bigint(20) DEFAULT NULL,
  `user_id` bigint(20) DEFAULT NULL,
  `first_name` varchar(100) NOT NULL,
  `last_name` varchar(100) NOT NULL,
  `phone` varchar(30) DEFAULT NULL,
  `status` varchar(20) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `created_at` datetime(6) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `loan_officers`
--

INSERT INTO `loan_officers` (`id`, `branch_id`, `user_id`, `first_name`, `last_name`, `phone`, `status`, `updated_at`, `created_at`) VALUES
(1, 2, 3, 'MURANGIRA', 'Joel', '0781796822', 'active', '2026-07-23 16:19:14.000000', '2026-07-23 16:19:14.000000');

-- --------------------------------------------------------

--
-- Table structure for table `loan_penalty_settings`
--

CREATE TABLE `loan_penalty_settings` (
  `id` bigint(20) NOT NULL,
  `loan_id` bigint(20) NOT NULL,
  `late_repayment_enabled` tinyint(1) NOT NULL DEFAULT 0,
  `late_repayment_grace_period_days` int(11) DEFAULT NULL,
  `late_repayment_penalty_type` enum('FIXED_AMOUNT','PERCENTAGE') DEFAULT NULL,
  `late_repayment_penalty_rate` decimal(15,2) DEFAULT NULL,
  `late_repayment_frequency` enum('DAILY','MONTHLY','ONCE','WEEKLY') DEFAULT NULL,
  `late_repayment_calculation_base` enum('LOAN_BALANCE','OUTSTANDING_INSTALLMENT','OUTSTANDING_PRINCIPAL','OVERDUE_AMOUNT') DEFAULT NULL,
  `late_repayment_maximum_penalty` decimal(15,2) DEFAULT NULL,
  `after_maturity_enabled` tinyint(1) NOT NULL DEFAULT 0,
  `after_maturity_grace_period_days` int(11) DEFAULT NULL,
  `after_maturity_penalty_type` enum('FIXED_AMOUNT','PERCENTAGE') DEFAULT NULL,
  `after_maturity_penalty_rate` decimal(15,2) DEFAULT NULL,
  `after_maturity_frequency` enum('DAILY','MONTHLY','ONCE','WEEKLY') DEFAULT NULL,
  `after_maturity_calculation_base` enum('LOAN_BALANCE','OUTSTANDING_INSTALLMENT','OUTSTANDING_PRINCIPAL','OVERDUE_AMOUNT') DEFAULT NULL,
  `after_maturity_maximum_penalty` decimal(15,2) DEFAULT NULL,
  `income_account_id` bigint(20) DEFAULT NULL,
  `settings_source` enum('LOAN_OVERRIDE','PRODUCT_SNAPSHOT') NOT NULL,
  `effective_from` date DEFAULT NULL,
  `created_by` bigint(20) DEFAULT NULL,
  `updated_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ;

--
-- Dumping data for table `loan_penalty_settings`
--

INSERT INTO `loan_penalty_settings` (`id`, `loan_id`, `late_repayment_enabled`, `late_repayment_grace_period_days`, `late_repayment_penalty_type`, `late_repayment_penalty_rate`, `late_repayment_frequency`, `late_repayment_calculation_base`, `late_repayment_maximum_penalty`, `after_maturity_enabled`, `after_maturity_grace_period_days`, `after_maturity_penalty_type`, `after_maturity_penalty_rate`, `after_maturity_frequency`, `after_maturity_calculation_base`, `after_maturity_maximum_penalty`, `income_account_id`, `settings_source`, `effective_from`, `created_by`, `updated_by`, `created_at`, `updated_at`) VALUES
(1, 1, 1, 2, 'PERCENTAGE', 5.00, 'MONTHLY', 'OUTSTANDING_INSTALLMENT', NULL, 1, 10, 'FIXED_AMOUNT', 10000.00, 'MONTHLY', 'OUTSTANDING_INSTALLMENT', NULL, 36, 'PRODUCT_SNAPSHOT', '2026-07-16', 1, NULL, '2026-07-31 16:32:07', '2026-07-31 16:32:07');

-- --------------------------------------------------------

--
-- Table structure for table `loan_products`
--

CREATE TABLE `loan_products` (
  `id` bigint(20) NOT NULL,
  `name` varchar(100) NOT NULL,
  `code` varchar(20) NOT NULL,
  `description` text DEFAULT NULL,
  `nominal_interest_rate` decimal(5,2) NOT NULL,
  `interest_calculation_method` varchar(40) NOT NULL,
  `min_amount` decimal(15,2) NOT NULL,
  `max_amount` decimal(15,2) NOT NULL,
  `min_term` int(11) NOT NULL,
  `max_term` int(11) NOT NULL,
  `term_unit` varchar(20) NOT NULL,
  `default_frequency` varchar(20) NOT NULL,
  `is_active` tinyint(1) DEFAULT 1,
  `created_by` bigint(20) DEFAULT NULL,
  `updated_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `loan_products`
--

INSERT INTO `loan_products` (`id`, `name`, `code`, `description`, `nominal_interest_rate`, `interest_calculation_method`, `min_amount`, `max_amount`, `min_term`, `max_term`, `term_unit`, `default_frequency`, `is_active`, `created_by`, `updated_by`, `created_at`, `updated_at`) VALUES
(1, 'Small Business Loan', 'SBL001', 'Working capital loan for small businesses', 10.00, 'flat_rate', 50000.00, 5000000.00, 3, 48, 'months', 'monthly', 1, 1, NULL, '2026-06-25 13:34:25', '2026-07-31 08:51:59');

-- --------------------------------------------------------

--
-- Table structure for table `loan_product_penalty_settings`
--

CREATE TABLE `loan_product_penalty_settings` (
  `id` bigint(20) NOT NULL,
  `loan_product_id` bigint(20) NOT NULL,
  `late_repayment_enabled` bit(1) NOT NULL DEFAULT b'0',
  `late_repayment_grace_period_days` int(11) DEFAULT NULL,
  `late_repayment_penalty_type` varchar(30) DEFAULT NULL,
  `late_repayment_penalty_rate` decimal(15,2) DEFAULT NULL,
  `late_repayment_frequency` varchar(30) DEFAULT NULL,
  `late_repayment_calculation_base` varchar(50) DEFAULT NULL,
  `late_repayment_maximum_penalty` decimal(15,2) DEFAULT NULL,
  `after_maturity_enabled` bit(1) NOT NULL DEFAULT b'0',
  `after_maturity_grace_period_days` int(11) DEFAULT NULL,
  `after_maturity_penalty_type` varchar(30) DEFAULT NULL,
  `after_maturity_penalty_rate` decimal(15,2) DEFAULT NULL,
  `after_maturity_frequency` varchar(30) DEFAULT NULL,
  `after_maturity_calculation_base` varchar(50) DEFAULT NULL,
  `after_maturity_maximum_penalty` decimal(15,2) DEFAULT NULL,
  `income_account_id` bigint(20) DEFAULT NULL,
  `effective_from` date DEFAULT NULL,
  `created_by` bigint(20) DEFAULT NULL,
  `updated_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `active` bit(1) NOT NULL,
  `applies_to_loans_released_from` date DEFAULT NULL,
  `description` text DEFAULT NULL,
  `effective_to` date DEFAULT NULL,
  `name` varchar(150) NOT NULL
) ;

--
-- Dumping data for table `loan_product_penalty_settings`
--

INSERT INTO `loan_product_penalty_settings` (`id`, `loan_product_id`, `late_repayment_enabled`, `late_repayment_grace_period_days`, `late_repayment_penalty_type`, `late_repayment_penalty_rate`, `late_repayment_frequency`, `late_repayment_calculation_base`, `late_repayment_maximum_penalty`, `after_maturity_enabled`, `after_maturity_grace_period_days`, `after_maturity_penalty_type`, `after_maturity_penalty_rate`, `after_maturity_frequency`, `after_maturity_calculation_base`, `after_maturity_maximum_penalty`, `income_account_id`, `effective_from`, `created_by`, `updated_by`, `created_at`, `updated_at`, `active`, `applies_to_loans_released_from`, `description`, `effective_to`, `name`) VALUES
(1, 1, b'1', 2, 'PERCENTAGE', 5.00, 'MONTHLY', 'OUTSTANDING_INSTALLMENT', NULL, b'1', 10, 'FIXED_AMOUNT', 10000.00, 'MONTHLY', 'OUTSTANDING_INSTALLMENT', NULL, 36, '2026-07-16', 1, 1, '2026-07-16 19:44:16', '2026-07-16 19:54:43', b'1', '2026-06-01', NULL, '2026-08-16', 'Standard loan p');

-- --------------------------------------------------------

--
-- Table structure for table `loan_repayments`
--

CREATE TABLE `loan_repayments` (
  `id` bigint(20) NOT NULL,
  `loan_id` bigint(20) NOT NULL,
  `schedule_id` bigint(20) DEFAULT NULL,
  `receipt_number` varchar(30) NOT NULL,
  `payment_date` date NOT NULL,
  `amount_paid` decimal(15,2) NOT NULL,
  `principal_paid` decimal(15,2) NOT NULL DEFAULT 0.00,
  `interest_paid` decimal(15,2) NOT NULL DEFAULT 0.00,
  `fees_paid` decimal(15,2) DEFAULT 0.00,
  `penalty_paid` decimal(15,2) DEFAULT 0.00,
  `payment_method` varchar(20) DEFAULT NULL,
  `reference_number` varchar(100) DEFAULT NULL,
  `received_account_id` bigint(20) DEFAULT NULL,
  `accounting_journal_id` bigint(20) DEFAULT NULL,
  `received_by` bigint(20) NOT NULL,
  `notes` text DEFAULT NULL,
  `status` varchar(20) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `batch_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `loan_repayment_schedules`
--

CREATE TABLE `loan_repayment_schedules` (
  `id` bigint(20) NOT NULL,
  `loan_id` bigint(20) NOT NULL,
  `installment_number` int(11) NOT NULL,
  `due_date` date NOT NULL,
  `principal_due` decimal(15,2) NOT NULL DEFAULT 0.00,
  `interest_due` decimal(15,2) NOT NULL DEFAULT 0.00,
  `fees_due` decimal(15,2) DEFAULT 0.00,
  `penalty_amount` decimal(15,2) DEFAULT 0.00,
  `total_due` decimal(15,2) NOT NULL DEFAULT 0.00,
  `principal_paid` decimal(15,2) DEFAULT 0.00,
  `interest_paid` decimal(15,2) DEFAULT 0.00,
  `fees_paid` decimal(15,2) DEFAULT 0.00,
  `penalty_paid` decimal(15,2) DEFAULT 0.00,
  `total_paid` decimal(15,2) DEFAULT 0.00,
  `balance_after` decimal(15,2) NOT NULL DEFAULT 0.00,
  `status` varchar(30) NOT NULL,
  `payment_date` date DEFAULT NULL,
  `days_overdue` int(11) DEFAULT 0,
  `notes` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `loan_repayment_schedules`
--

INSERT INTO `loan_repayment_schedules` (`id`, `loan_id`, `installment_number`, `due_date`, `principal_due`, `interest_due`, `fees_due`, `penalty_amount`, `total_due`, `principal_paid`, `interest_paid`, `fees_paid`, `penalty_paid`, `total_paid`, `balance_after`, `status`, `payment_date`, `days_overdue`, `notes`, `created_at`, `updated_at`) VALUES
(1, 1, 1, '2026-08-31', 166666.67, 200000.00, 0.00, 0.00, 366666.67, 0.00, 0.00, 0.00, 0.00, 0.00, 1833333.33, 'pending', NULL, 0, NULL, '2026-07-31 16:32:07', '2026-07-31 16:32:07'),
(2, 1, 2, '2026-09-30', 166666.67, 200000.00, 0.00, 0.00, 366666.67, 0.00, 0.00, 0.00, 0.00, 0.00, 1666666.66, 'pending', NULL, 0, NULL, '2026-07-31 16:32:07', '2026-07-31 16:32:07'),
(3, 1, 3, '2026-10-31', 166666.67, 200000.00, 0.00, 0.00, 366666.67, 0.00, 0.00, 0.00, 0.00, 0.00, 1499999.99, 'pending', NULL, 0, NULL, '2026-07-31 16:32:07', '2026-07-31 16:32:07'),
(4, 1, 4, '2026-11-30', 166666.67, 200000.00, 0.00, 0.00, 366666.67, 0.00, 0.00, 0.00, 0.00, 0.00, 1333333.32, 'pending', NULL, 0, NULL, '2026-07-31 16:32:07', '2026-07-31 16:32:07'),
(5, 1, 5, '2026-12-31', 166666.67, 200000.00, 0.00, 0.00, 366666.67, 0.00, 0.00, 0.00, 0.00, 0.00, 1166666.65, 'pending', NULL, 0, NULL, '2026-07-31 16:32:07', '2026-07-31 16:32:07'),
(6, 1, 6, '2027-01-31', 166666.67, 200000.00, 0.00, 0.00, 366666.67, 0.00, 0.00, 0.00, 0.00, 0.00, 999999.98, 'pending', NULL, 0, NULL, '2026-07-31 16:32:07', '2026-07-31 16:32:07'),
(7, 1, 7, '2027-02-28', 166666.67, 200000.00, 0.00, 0.00, 366666.67, 0.00, 0.00, 0.00, 0.00, 0.00, 833333.31, 'pending', NULL, 0, NULL, '2026-07-31 16:32:07', '2026-07-31 16:32:07'),
(8, 1, 8, '2027-03-31', 166666.67, 200000.00, 0.00, 0.00, 366666.67, 0.00, 0.00, 0.00, 0.00, 0.00, 666666.64, 'pending', NULL, 0, NULL, '2026-07-31 16:32:07', '2026-07-31 16:32:07'),
(9, 1, 9, '2027-04-30', 166666.67, 200000.00, 0.00, 0.00, 366666.67, 0.00, 0.00, 0.00, 0.00, 0.00, 499999.97, 'pending', NULL, 0, NULL, '2026-07-31 16:32:07', '2026-07-31 16:32:07'),
(10, 1, 10, '2027-05-31', 166666.67, 200000.00, 0.00, 0.00, 366666.67, 0.00, 0.00, 0.00, 0.00, 0.00, 333333.30, 'pending', NULL, 0, NULL, '2026-07-31 16:32:07', '2026-07-31 16:32:07'),
(11, 1, 11, '2027-06-30', 166666.67, 200000.00, 0.00, 0.00, 366666.67, 0.00, 0.00, 0.00, 0.00, 0.00, 166666.63, 'pending', NULL, 0, NULL, '2026-07-31 16:32:07', '2026-07-31 16:32:07'),
(12, 1, 12, '2027-07-31', 166666.63, 200000.00, 0.00, 0.00, 366666.63, 0.00, 0.00, 0.00, 0.00, 0.00, 0.00, 'pending', NULL, 0, NULL, '2026-07-31 16:32:07', '2026-07-31 16:32:07');

-- --------------------------------------------------------

--
-- Table structure for table `number_sequences`
--

CREATE TABLE `number_sequences` (
  `id` bigint(20) NOT NULL,
  `sequence_name` varchar(100) NOT NULL,
  `pattern` varchar(255) NOT NULL,
  `current_value` bigint(20) NOT NULL,
  `increment_by` int(11) DEFAULT 1,
  `reset_period` varchar(20) NOT NULL,
  `branch_id` bigint(20) DEFAULT NULL,
  `active` tinyint(1) DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `number_sequences`
--

INSERT INTO `number_sequences` (`id`, `sequence_name`, `pattern`, `current_value`, `increment_by`, `reset_period`, `branch_id`, `active`, `created_at`, `updated_at`) VALUES
(1, 'LOAN', '{U1000000}', 1000010, 1, 'never', NULL, 1, '2026-06-30 20:05:54', '2026-07-31 16:31:23'),
(2, 'RECEIPT', 'RCT-{U100000}', 100007, 1, 'never', NULL, 1, '2026-07-02 16:03:54', '2026-07-07 20:44:20'),
(3, 'COLLATERAL', 'COL-{U100000}', 100003, 1, 'never', NULL, 1, '2026-07-04 05:46:36', '2026-07-17 08:07:16'),
(4, 'BORROWER', 'BRW-{U100000}', 100007, 1, 'never', NULL, 1, '2026-07-23 14:51:14', '2026-07-23 15:35:32');

-- --------------------------------------------------------

--
-- Table structure for table `payrolls`
--

CREATE TABLE `payrolls` (
  `id` bigint(20) NOT NULL,
  `employee_id` bigint(20) NOT NULL,
  `payroll_month` int(11) NOT NULL,
  `payroll_year` int(11) NOT NULL,
  `basic_salary` decimal(15,2) NOT NULL DEFAULT 0.00,
  `gross_salary` decimal(15,2) NOT NULL DEFAULT 0.00,
  `total_deductions` decimal(15,2) NOT NULL DEFAULT 0.00,
  `net_salary` decimal(15,2) NOT NULL DEFAULT 0.00,
  `payment_date` date DEFAULT NULL,
  `status` enum('draft','approved','paid','cancelled') DEFAULT 'draft',
  `created_by` bigint(20) DEFAULT NULL,
  `approved_by` bigint(20) DEFAULT NULL,
  `paid_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `payroll_items`
--

CREATE TABLE `payroll_items` (
  `id` bigint(20) NOT NULL,
  `payroll_id` bigint(20) NOT NULL,
  `item_name` varchar(150) NOT NULL,
  `item_type` enum('earning','deduction') NOT NULL,
  `amount` decimal(15,2) NOT NULL DEFAULT 0.00,
  `notes` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `permissions`
--

CREATE TABLE `permissions` (
  `id` bigint(20) NOT NULL,
  `feature_id` bigint(20) NOT NULL,
  `action_id` bigint(20) NOT NULL,
  `code` varchar(180) NOT NULL,
  `label` varchar(180) NOT NULL,
  `description` text DEFAULT NULL,
  `route_path` varchar(255) DEFAULT NULL,
  `is_menu_permission` tinyint(1) NOT NULL DEFAULT 0,
  `is_workflow_permission` tinyint(1) NOT NULL DEFAULT 0,
  `is_accounting_sensitive` tinyint(1) NOT NULL DEFAULT 0,
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  `sort_order` int(11) NOT NULL DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `permissions`
--

INSERT INTO `permissions` (`id`, `feature_id`, `action_id`, `code`, `label`, `description`, `route_path`, `is_menu_permission`, `is_workflow_permission`, `is_accounting_sensitive`, `is_active`, `sort_order`, `created_at`, `updated_at`) VALUES
(1, 50, 1, 'accounting.bank_accounts.view', 'View Bank Accounts', 'Open a page, tab, report, or list records. Feature: Bank Accounts', '/dashboard/accounting/bank-accounts', 1, 0, 1, 1, 30, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(2, 49, 1, 'accounting.chart_of_accounts.view', 'View Chart of Accounts', 'Open a page, tab, report, or list records. Feature: Chart of Accounts', '/dashboard/accounting/chart-of-accounts', 1, 0, 1, 1, 20, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(3, 47, 1, 'assets.categories.view', 'View Asset Categories', 'Open a page, tab, report, or list records. Feature: Asset Categories', '/dashboard/asset-categories', 1, 0, 0, 1, 30, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(4, 46, 1, 'assets.records.view', 'View Assets', 'Open a page, tab, report, or list records. Feature: Assets', '/dashboard/assets', 1, 0, 0, 1, 20, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(5, 10, 1, 'borrowers.documents.view', 'View Borrower Documents', 'Open a page, tab, report, or list records. Feature: Borrower Documents', '/dashboard/borrower-documents', 1, 0, 0, 1, 60, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(6, 9, 1, 'borrowers.document_types.view', 'View Document Types', 'Open a page, tab, report, or list records. Feature: Document Types', '/dashboard/document-types', 1, 0, 0, 1, 50, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(7, 7, 1, 'borrowers.groups.view', 'View Borrower Groups', 'Open a page, tab, report, or list records. Feature: Borrower Groups', '/dashboard/borrower-groups', 1, 0, 0, 1, 30, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(8, 8, 1, 'borrowers.group_members.view', 'View Borrower Group Members', 'Open a page, tab, report, or list records. Feature: Borrower Group Members', '/dashboard/borrower-group-members', 1, 0, 0, 1, 40, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(9, 6, 1, 'borrowers.records.view', 'View Borrowers', 'Open a page, tab, report, or list records. Feature: Borrowers', '/dashboard/borrowers', 1, 0, 0, 1, 20, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(10, 37, 1, 'collateral.records.view', 'View Collateral', 'Open a page, tab, report, or list records. Feature: Collateral', '/dashboard/collaterals', 1, 0, 0, 1, 20, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(11, 44, 1, 'expenses.categories.view', 'View Expense Categories', 'Open a page, tab, report, or list records. Feature: Expense Categories', '/dashboard/expense-categories', 1, 0, 0, 1, 40, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(12, 42, 1, 'expenses.records.view', 'View Expenses', 'Open a page, tab, report, or list records. Feature: Expenses', '/dashboard/expenses', 1, 0, 0, 1, 20, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(13, 45, 1, 'expenses.vendors.view', 'View Vendors', 'Open a page, tab, report, or list records. Feature: Vendors', '/dashboard/vendors', 1, 0, 0, 1, 50, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(14, 11, 1, 'loans.products.view', 'View Loan Products', 'Open a page, tab, report, or list records. Feature: Loan Products', '/dashboard/loan-products', 1, 0, 0, 1, 20, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(15, 13, 1, 'loans.records.view', 'View Loans', 'Open a page, tab, report, or list records. Feature: Loans', '/dashboard/loans', 1, 0, 0, 1, 40, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(16, 35, 1, 'repayments.records.view', 'View Repayments', 'Open a page, tab, report, or list records. Feature: Repayments', '/dashboard/view-repayments', 1, 0, 0, 1, 20, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(17, 3, 1, 'settings.branches.view', 'View Branches', 'Open a page, tab, report, or list records. Feature: Branches', '/dashboard/branches', 1, 0, 0, 1, 30, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(18, 4, 1, 'settings.roles.view', 'View Roles', 'Open a page, tab, report, or list records. Feature: Roles', '/dashboard/roles', 1, 0, 0, 1, 40, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(19, 5, 1, 'settings.users.view', 'View Users', 'Open a page, tab, report, or list records. Feature: Users', '/dashboard/users', 1, 0, 0, 1, 50, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(20, 50, 2, 'accounting.bank_accounts.create', 'Create Bank Accounts', 'Create or register a new record. Feature: Bank Accounts', '/dashboard/accounting/bank-accounts', 0, 0, 1, 1, 40, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(21, 49, 2, 'accounting.chart_of_accounts.create', 'Create Chart of Accounts', 'Create or register a new record. Feature: Chart of Accounts', '/dashboard/accounting/chart-of-accounts', 0, 0, 1, 1, 30, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(22, 47, 2, 'assets.categories.create', 'Create Asset Categories', 'Create or register a new record. Feature: Asset Categories', '/dashboard/asset-categories', 0, 0, 0, 1, 40, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(23, 46, 2, 'assets.records.create', 'Create Assets', 'Create or register a new record. Feature: Assets', '/dashboard/assets', 0, 0, 0, 1, 30, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(24, 10, 2, 'borrowers.documents.create', 'Create Borrower Documents', 'Create or register a new record. Feature: Borrower Documents', '/dashboard/borrower-documents', 0, 0, 0, 1, 70, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(25, 9, 2, 'borrowers.document_types.create', 'Create Document Types', 'Create or register a new record. Feature: Document Types', '/dashboard/document-types', 0, 0, 0, 1, 60, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(26, 7, 2, 'borrowers.groups.create', 'Create Borrower Groups', 'Create or register a new record. Feature: Borrower Groups', '/dashboard/borrower-groups', 0, 0, 0, 1, 40, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(27, 8, 2, 'borrowers.group_members.create', 'Create Borrower Group Members', 'Create or register a new record. Feature: Borrower Group Members', '/dashboard/borrower-group-members', 0, 0, 0, 1, 50, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(28, 6, 2, 'borrowers.records.create', 'Create Borrowers', 'Create or register a new record. Feature: Borrowers', '/dashboard/borrowers', 0, 0, 0, 1, 30, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(29, 37, 2, 'collateral.records.create', 'Create Collateral', 'Create or register a new record. Feature: Collateral', '/dashboard/collaterals', 0, 0, 0, 1, 30, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(30, 44, 2, 'expenses.categories.create', 'Create Expense Categories', 'Create or register a new record. Feature: Expense Categories', '/dashboard/expense-categories', 0, 0, 0, 1, 50, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(31, 42, 2, 'expenses.records.create', 'Create Expenses', 'Create or register a new record. Feature: Expenses', '/dashboard/expenses', 0, 0, 0, 1, 30, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(32, 45, 2, 'expenses.vendors.create', 'Create Vendors', 'Create or register a new record. Feature: Vendors', '/dashboard/vendors', 0, 0, 0, 1, 60, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(33, 11, 2, 'loans.products.create', 'Create Loan Products', 'Create or register a new record. Feature: Loan Products', '/dashboard/loan-products', 0, 0, 0, 1, 30, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(34, 13, 2, 'loans.records.create', 'Create Loans', 'Create or register a new record. Feature: Loans', '/dashboard/loans', 0, 0, 0, 1, 50, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(35, 35, 2, 'repayments.records.create', 'Create Repayments', 'Create or register a new record. Feature: Repayments', '/dashboard/view-repayments', 0, 0, 0, 1, 30, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(36, 3, 2, 'settings.branches.create', 'Create Branches', 'Create or register a new record. Feature: Branches', '/dashboard/branches', 0, 0, 0, 1, 40, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(37, 4, 2, 'settings.roles.create', 'Create Roles', 'Create or register a new record. Feature: Roles', '/dashboard/roles', 0, 0, 0, 1, 50, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(38, 5, 2, 'settings.users.create', 'Create Users', 'Create or register a new record. Feature: Users', '/dashboard/users', 0, 0, 0, 1, 60, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(39, 50, 3, 'accounting.bank_accounts.update', 'Update Bank Accounts', 'Edit an existing record. Feature: Bank Accounts', '/dashboard/accounting/bank-accounts', 0, 0, 1, 1, 50, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(40, 49, 3, 'accounting.chart_of_accounts.update', 'Update Chart of Accounts', 'Edit an existing record. Feature: Chart of Accounts', '/dashboard/accounting/chart-of-accounts', 0, 0, 1, 1, 40, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(41, 47, 3, 'assets.categories.update', 'Update Asset Categories', 'Edit an existing record. Feature: Asset Categories', '/dashboard/asset-categories', 0, 0, 0, 1, 50, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(42, 46, 3, 'assets.records.update', 'Update Assets', 'Edit an existing record. Feature: Assets', '/dashboard/assets', 0, 0, 0, 1, 40, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(43, 10, 3, 'borrowers.documents.update', 'Update Borrower Documents', 'Edit an existing record. Feature: Borrower Documents', '/dashboard/borrower-documents', 0, 0, 0, 1, 80, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(44, 9, 3, 'borrowers.document_types.update', 'Update Document Types', 'Edit an existing record. Feature: Document Types', '/dashboard/document-types', 0, 0, 0, 1, 70, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(45, 7, 3, 'borrowers.groups.update', 'Update Borrower Groups', 'Edit an existing record. Feature: Borrower Groups', '/dashboard/borrower-groups', 0, 0, 0, 1, 50, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(46, 8, 3, 'borrowers.group_members.update', 'Update Borrower Group Members', 'Edit an existing record. Feature: Borrower Group Members', '/dashboard/borrower-group-members', 0, 0, 0, 1, 60, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(47, 6, 3, 'borrowers.records.update', 'Update Borrowers', 'Edit an existing record. Feature: Borrowers', '/dashboard/borrowers', 0, 0, 0, 1, 40, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(48, 37, 3, 'collateral.records.update', 'Update Collateral', 'Edit an existing record. Feature: Collateral', '/dashboard/collaterals', 0, 0, 0, 1, 40, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(49, 44, 3, 'expenses.categories.update', 'Update Expense Categories', 'Edit an existing record. Feature: Expense Categories', '/dashboard/expense-categories', 0, 0, 0, 1, 60, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(50, 42, 3, 'expenses.records.update', 'Update Expenses', 'Edit an existing record. Feature: Expenses', '/dashboard/expenses', 0, 0, 0, 1, 40, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(51, 45, 3, 'expenses.vendors.update', 'Update Vendors', 'Edit an existing record. Feature: Vendors', '/dashboard/vendors', 0, 0, 0, 1, 70, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(52, 11, 3, 'loans.products.update', 'Update Loan Products', 'Edit an existing record. Feature: Loan Products', '/dashboard/loan-products', 0, 0, 0, 1, 40, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(53, 13, 3, 'loans.records.update', 'Update Loans', 'Edit an existing record. Feature: Loans', '/dashboard/loans', 0, 0, 0, 1, 60, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(54, 35, 3, 'repayments.records.update', 'Update Repayments', 'Edit an existing record. Feature: Repayments', '/dashboard/view-repayments', 0, 0, 0, 1, 40, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(55, 3, 3, 'settings.branches.update', 'Update Branches', 'Edit an existing record. Feature: Branches', '/dashboard/branches', 0, 0, 0, 1, 50, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(56, 4, 3, 'settings.roles.update', 'Update Roles', 'Edit an existing record. Feature: Roles', '/dashboard/roles', 0, 0, 0, 1, 60, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(57, 5, 3, 'settings.users.update', 'Update Users', 'Edit an existing record. Feature: Users', '/dashboard/users', 0, 0, 0, 1, 70, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(58, 50, 4, 'accounting.bank_accounts.delete', 'Delete Bank Accounts', 'Delete or remove a record. Feature: Bank Accounts', '/dashboard/accounting/bank-accounts', 0, 0, 1, 1, 60, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(59, 49, 4, 'accounting.chart_of_accounts.delete', 'Delete Chart of Accounts', 'Delete or remove a record. Feature: Chart of Accounts', '/dashboard/accounting/chart-of-accounts', 0, 0, 1, 1, 50, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(60, 47, 4, 'assets.categories.delete', 'Delete Asset Categories', 'Delete or remove a record. Feature: Asset Categories', '/dashboard/asset-categories', 0, 0, 0, 1, 60, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(61, 46, 4, 'assets.records.delete', 'Delete Assets', 'Delete or remove a record. Feature: Assets', '/dashboard/assets', 0, 0, 0, 1, 50, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(62, 10, 4, 'borrowers.documents.delete', 'Delete Borrower Documents', 'Delete or remove a record. Feature: Borrower Documents', '/dashboard/borrower-documents', 0, 0, 0, 1, 90, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(63, 9, 4, 'borrowers.document_types.delete', 'Delete Document Types', 'Delete or remove a record. Feature: Document Types', '/dashboard/document-types', 0, 0, 0, 1, 80, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(64, 7, 4, 'borrowers.groups.delete', 'Delete Borrower Groups', 'Delete or remove a record. Feature: Borrower Groups', '/dashboard/borrower-groups', 0, 0, 0, 1, 60, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(65, 8, 4, 'borrowers.group_members.delete', 'Delete Borrower Group Members', 'Delete or remove a record. Feature: Borrower Group Members', '/dashboard/borrower-group-members', 0, 0, 0, 1, 70, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(66, 6, 4, 'borrowers.records.delete', 'Delete Borrowers', 'Delete or remove a record. Feature: Borrowers', '/dashboard/borrowers', 0, 0, 0, 1, 50, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(67, 37, 4, 'collateral.records.delete', 'Delete Collateral', 'Delete or remove a record. Feature: Collateral', '/dashboard/collaterals', 0, 0, 0, 1, 50, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(68, 44, 4, 'expenses.categories.delete', 'Delete Expense Categories', 'Delete or remove a record. Feature: Expense Categories', '/dashboard/expense-categories', 0, 0, 0, 1, 70, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(69, 42, 4, 'expenses.records.delete', 'Delete Expenses', 'Delete or remove a record. Feature: Expenses', '/dashboard/expenses', 0, 0, 0, 1, 50, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(70, 45, 4, 'expenses.vendors.delete', 'Delete Vendors', 'Delete or remove a record. Feature: Vendors', '/dashboard/vendors', 0, 0, 0, 1, 80, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(71, 11, 4, 'loans.products.delete', 'Delete Loan Products', 'Delete or remove a record. Feature: Loan Products', '/dashboard/loan-products', 0, 0, 0, 1, 50, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(72, 13, 4, 'loans.records.delete', 'Delete Loans', 'Delete or remove a record. Feature: Loans', '/dashboard/loans', 0, 0, 0, 1, 70, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(73, 35, 4, 'repayments.records.delete', 'Delete Repayments', 'Delete or remove a record. Feature: Repayments', '/dashboard/view-repayments', 0, 0, 0, 1, 50, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(74, 3, 4, 'settings.branches.delete', 'Delete Branches', 'Delete or remove a record. Feature: Branches', '/dashboard/branches', 0, 0, 0, 1, 60, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(75, 4, 4, 'settings.roles.delete', 'Delete Roles', 'Delete or remove a record. Feature: Roles', '/dashboard/roles', 0, 0, 0, 1, 70, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(76, 5, 4, 'settings.users.delete', 'Delete Users', 'Delete or remove a record. Feature: Users', '/dashboard/users', 0, 0, 0, 1, 80, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(128, 1, 1, 'dashboard.home.view', 'View Dashboard', 'View dashboard KPIs and summary.', '/dashboard', 1, 0, 0, 1, 10, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(129, 2, 1, 'settings.home.view', 'View Settings Hub', 'Open settings hub.', '/dashboard/settings', 1, 0, 0, 1, 20, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(130, 4, 15, 'settings.roles.assign_permissions', 'Assign Role Permissions', 'Assign permissions to roles.', '/dashboard/roles', 0, 1, 0, 1, 30, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(131, 5, 15, 'settings.users.assign_access', 'Assign User Access', 'Assign roles, branches, and data scope to user.', '/dashboard/users', 0, 1, 0, 1, 40, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(132, 14, 5, 'loans.applications.submit', 'Submit Loan Application', 'Submit loan application for review.', '/dashboard/loans/application', 0, 1, 0, 1, 100, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(133, 14, 2, 'loans.applications.copy', 'Copy Loan Application', 'Copy existing loan into a new application.', '/dashboard/loans/application', 0, 0, 0, 1, 110, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(134, 15, 6, 'loans.approvals.approve', 'Approve Loan', 'Approve loan application.', '/dashboard/approve-loans', 0, 1, 0, 1, 120, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(135, 15, 7, 'loans.approvals.reject', 'Reject Loan', 'Reject loan application.', '/dashboard/approve-loans', 0, 1, 0, 1, 130, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(136, 16, 2, 'loans.disbursements.create', 'Disburse Loan', 'Disburse an approved loan.', '/dashboard/disburse-loan', 0, 1, 1, 1, 140, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(137, 16, 8, 'loans.disbursements.post_journal', 'Post Loan Disbursement Journal', 'Allow backend journal posting for loan disbursement.', '/dashboard/disburse-loan', 0, 1, 1, 1, 150, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(138, 22, 2, 'loans.repayments.create', 'Add Loan Repayment', 'Add repayment to loan.', NULL, 0, 1, 1, 1, 160, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(139, 22, 8, 'loans.repayments.post_journal', 'Post Loan Repayment Journal', 'Allow backend journal posting for loan repayment.', NULL, 0, 1, 1, 1, 170, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(140, 21, 14, 'loans.penalties.waive', 'Waive Loan Penalty', 'Waive generated loan penalty.', '/dashboard/loans/:loanId/penalty-settings', 0, 1, 1, 1, 180, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(141, 36, 5, 'repayments.bulk.submit', 'Submit Bulk Repayments', 'Submit bulk repayments.', '/dashboard/bulk-repayments', 0, 1, 1, 1, 190, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(142, 42, 5, 'expenses.records.submit', 'Submit Expense', 'Submit expense for approval.', '/dashboard/expenses', 0, 1, 0, 1, 200, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(143, 43, 6, 'expenses.approvals.approve', 'Approve Expense', 'Approve submitted expense.', '/dashboard/expenses/approvals', 0, 1, 0, 1, 210, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(144, 43, 7, 'expenses.approvals.reject', 'Reject Expense', 'Reject submitted expense.', '/dashboard/expenses/approvals', 0, 1, 0, 1, 220, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(145, 42, 8, 'expenses.records.post_journal', 'Post Expense Payment Journal', 'Allow backend journal posting when expense is paid.', '/dashboard/expenses', 0, 1, 1, 1, 230, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(146, 46, 8, 'assets.records.post_journal', 'Post Asset Journal', 'Allow backend journal posting for asset acquisition, depreciation, and disposal.', '/dashboard/assets', 0, 1, 1, 1, 240, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(147, 51, 8, 'accounting.journal_entries.post', 'Post Manual Journal', 'Post manual accounting journal.', '/dashboard/accounting/journal-entry', 0, 1, 1, 1, 260, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(148, 52, 9, 'accounting.general_journal.reverse', 'Reverse Journal Entry', 'Reverse posted journal entry if supported.', '/dashboard/accounting/general-journal', 0, 1, 1, 1, 270, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(149, 54, 13, 'accounting.trial_balance.export', 'Export Trial Balance', 'Export trial balance report.', '/dashboard/accounting/trial-balance', 0, 0, 0, 1, 280, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(150, 54, 12, 'accounting.trial_balance.print', 'Print Trial Balance', 'Print trial balance report.', '/dashboard/accounting/trial-balance', 0, 0, 0, 1, 290, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(151, 53, 13, 'accounting.general_ledger.export', 'Export General Ledger', 'Export general ledger.', '/dashboard/accounting/general-ledger', 0, 0, 0, 1, 300, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(152, 53, 12, 'accounting.general_ledger.print', 'Print General Ledger', 'Print general ledger.', '/dashboard/accounting/general-ledger', 0, 0, 0, 1, 310, '2026-07-17 13:07:47', '2026-07-17 13:07:47');

-- --------------------------------------------------------

--
-- Table structure for table `permission_actions`
--

CREATE TABLE `permission_actions` (
  `id` bigint(20) NOT NULL,
  `code` varchar(60) NOT NULL,
  `name` varchar(120) NOT NULL,
  `description` text DEFAULT NULL,
  `sort_order` int(11) NOT NULL DEFAULT 0,
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `permission_actions`
--

INSERT INTO `permission_actions` (`id`, `code`, `name`, `description`, `sort_order`, `is_active`, `created_at`, `updated_at`) VALUES
(1, 'view', 'View', 'Open a page, tab, report, or list records.', 10, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(2, 'create', 'Create', 'Create or register a new record.', 20, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(3, 'update', 'Update', 'Edit an existing record.', 30, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(4, 'delete', 'Delete', 'Delete or remove a record.', 40, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(5, 'submit', 'Submit', 'Submit a record into a workflow.', 50, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(6, 'approve', 'Approve', 'Approve a workflow item.', 60, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(7, 'reject', 'Reject', 'Reject a workflow item.', 70, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(8, 'post', 'Post', 'Post an accounting journal or accounting-impacting transaction.', 80, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(9, 'reverse', 'Reverse', 'Reverse or cancel a posted transaction.', 90, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(10, 'upload', 'Upload', 'Upload a file, document, or image.', 100, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(11, 'download', 'Download', 'Download a file or generated document.', 110, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(12, 'print', 'Print', 'Print a page, report, receipt, or document.', 120, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(13, 'export', 'Export', 'Export data to CSV, Excel, PDF, or another file format.', 130, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(14, 'waive', 'Waive', 'Waive fees, penalties, or charges.', 140, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(15, 'configure', 'Configure', 'Manage system configuration or master data.', 150, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47');

-- --------------------------------------------------------

--
-- Table structure for table `permission_audit_logs`
--

CREATE TABLE `permission_audit_logs` (
  `id` bigint(20) NOT NULL,
  `actor_user_id` bigint(20) DEFAULT NULL,
  `target_role_id` bigint(20) DEFAULT NULL,
  `target_user_id` bigint(20) DEFAULT NULL,
  `target_user_role_id` bigint(20) DEFAULT NULL,
  `permission_id` bigint(20) DEFAULT NULL,
  `action` enum('CREATE_ROLE','UPDATE_ROLE','ACTIVATE_ROLE','DEACTIVATE_ROLE','ASSIGN_USER_ROLE','REMOVE_USER_ROLE','GRANT_ROLE_PERMISSION','REVOKE_ROLE_PERMISSION','ALLOW_USER_PERMISSION','DENY_USER_PERMISSION','REMOVE_USER_OVERRIDE') NOT NULL,
  `old_value` varchar(255) DEFAULT NULL,
  `new_value` varchar(255) DEFAULT NULL,
  `reason` varchar(500) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `permission_features`
--

CREATE TABLE `permission_features` (
  `id` bigint(20) NOT NULL,
  `module_id` bigint(20) NOT NULL,
  `code` varchar(100) NOT NULL,
  `name` varchar(160) NOT NULL,
  `description` text DEFAULT NULL,
  `route_path` varchar(255) DEFAULT NULL,
  `ui_location` varchar(30) NOT NULL,
  `sort_order` int(11) NOT NULL DEFAULT 0,
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `permission_features`
--

INSERT INTO `permission_features` (`id`, `module_id`, `code`, `name`, `description`, `route_path`, `ui_location`, `sort_order`, `is_active`, `created_at`, `updated_at`) VALUES
(1, 1, 'home', 'Dashboard Home', 'Dashboard KPIs and summary.', '/dashboard', 'SIDEBAR', 10, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(2, 2, 'home', 'Settings Hub', 'Central settings page.', '/dashboard/settings', 'TOPBAR', 10, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(3, 2, 'branches', 'Branches', 'Branch setup.', '/dashboard/branches', 'SETTINGS', 20, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(4, 2, 'roles', 'Roles', 'Role setup and permission assignment.', '/dashboard/roles', 'SETTINGS', 30, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(5, 2, 'users', 'Users', 'User account setup.', '/dashboard/users', 'SETTINGS', 40, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(6, 3, 'records', 'Borrowers', 'Borrower records and registration.', '/dashboard/borrowers', 'SIDEBAR', 10, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(7, 3, 'groups', 'Borrower Groups', 'Borrower group setup.', '/dashboard/borrower-groups', 'SETTINGS', 20, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(8, 3, 'group_members', 'Borrower Group Members', 'Group member setup.', '/dashboard/borrower-group-members', 'SETTINGS', 30, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(9, 3, 'document_types', 'Document Types', 'Borrower document type setup.', '/dashboard/document-types', 'SETTINGS', 40, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(10, 3, 'documents', 'Borrower Documents', 'Borrower document records.', '/dashboard/borrower-documents', 'SIDEBAR', 50, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(11, 4, 'products', 'Loan Products', 'Loan product setup.', '/dashboard/loan-products', 'SETTINGS', 10, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(12, 4, 'product_penalties', 'Product Penalty Settings', 'Loan product penalty rules.', '/dashboard/loan-products/:productId/penalty-settings', 'BUTTON', 20, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(13, 4, 'records', 'Loans', 'Loan list and details access.', '/dashboard/loans', 'SIDEBAR', 30, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(14, 4, 'applications', 'Loan Applications', 'Loan application form.', '/dashboard/loans/application', 'SIDEBAR', 40, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(15, 4, 'approvals', 'Loan Approvals', 'Approve or reject loans.', '/dashboard/approve-loans', 'SIDEBAR', 50, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(16, 4, 'disbursements', 'Loan Disbursements', 'Disburse approved loans.', '/dashboard/disburse-loan', 'SIDEBAR', 60, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(17, 4, 'details', 'Loan Details', 'Loan details page.', '/dashboard/loans/:loanId', 'HIDDEN_ROUTE', 70, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(18, 4, 'terms', 'Loan Terms Tab', 'Loan terms tab.', NULL, 'TAB', 80, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(19, 4, 'schedule', 'Loan Schedule Tab', 'Loan schedule tab.', NULL, 'TAB', 90, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(20, 4, 'pending_dues', 'Pending Dues Tab', 'Pending dues tab.', NULL, 'TAB', 100, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(21, 4, 'penalties', 'Penalty Settings Tab', 'Loan penalty settings tab.', '/dashboard/loans/:loanId/penalty-settings', 'TAB', 110, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(22, 4, 'repayments', 'Repayments Tab', 'Loan repayments tab.', NULL, 'TAB', 120, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(23, 4, 'collateral', 'Loan Collateral Tab', 'Loan collateral tab.', NULL, 'TAB', 130, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(24, 4, 'expenses', 'Loan Expenses Tab', 'Loan-linked expenses tab.', NULL, 'TAB', 140, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(25, 4, 'other_income', 'Other Income Tab', 'Loan-linked other income tab.', NULL, 'TAB', 150, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(26, 4, 'agreements', 'Agreements Tab', 'Loan agreements and documents tab.', NULL, 'TAB', 160, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(27, 4, 'files', 'Loan Files Tab', 'Loan file workspace.', NULL, 'TAB', 170, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(28, 4, 'comments', 'Loan Comments Tab', 'Loan comments tab.', NULL, 'TAB', 180, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(29, 4, 'audit_logs', 'Audit Logs Tab', 'Loan audit logs tab.', NULL, 'TAB', 190, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(30, 4, 'guarantors', 'Guarantors', 'Loan guarantors.', '/dashboard/guarantors', 'SIDEBAR', 200, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(31, 4, 'calculator', 'Loan Calculator', 'Loan calculator.', '/dashboard/loan-calculator', 'SIDEBAR', 210, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(32, 5, 'dues', 'Loan Dues', 'Loans due report.', '/dashboard/loan-dues', 'SIDEBAR', 10, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(33, 5, 'arrears', 'Loans In Arrears', 'Loans in arrears report.', '/dashboard/loans-in-arrears', 'SIDEBAR', 20, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(34, 5, 'past_maturity', 'Past Maturity', 'Past maturity report.', '/dashboard/past-maturity', 'SIDEBAR', 30, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(35, 6, 'records', 'Repayments', 'All repayments.', '/dashboard/view-repayments', 'SIDEBAR', 10, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(36, 6, 'bulk', 'Bulk Repayments', 'Bulk repayment upload and processing.', '/dashboard/bulk-repayments', 'SIDEBAR', 20, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(37, 7, 'records', 'Collateral', 'Collateral records.', '/dashboard/collaterals', 'SIDEBAR', 10, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(38, 7, 'calendar', 'Collateral Calendar', 'Collateral calendar.', '/dashboard/calendar', 'SIDEBAR', 20, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(39, 8, 'daily', 'Daily Collection', 'Daily collection sheet.', '/dashboard/collection-sheets/daily', 'SIDEBAR', 10, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(40, 8, 'missed', 'Missed Repayments', 'Missed repayments sheet.', '/dashboard/collection-sheets/missed', 'SIDEBAR', 20, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(41, 8, 'maturity', 'Past Maturity Loans', 'Past maturity collection sheet.', '/dashboard/collection-sheets/maturity', 'SIDEBAR', 30, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(42, 9, 'records', 'Expenses', 'Expense records.', '/dashboard/expenses', 'SIDEBAR', 10, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(43, 9, 'approvals', 'Expense Approvals', 'Expense approval workflow.', '/dashboard/expenses/approvals', 'SIDEBAR', 20, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(44, 9, 'categories', 'Expense Categories', 'Expense category setup.', '/dashboard/expense-categories', 'SETTINGS', 30, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(45, 9, 'vendors', 'Vendors', 'Vendor setup.', '/dashboard/vendors', 'SETTINGS', 40, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(46, 10, 'records', 'Assets', 'Fixed asset records.', '/dashboard/assets', 'SIDEBAR', 10, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(47, 10, 'categories', 'Asset Categories', 'Asset category setup.', '/dashboard/asset-categories', 'SETTINGS', 20, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(48, 10, 'reports', 'Asset Reports', 'Asset reports.', '/dashboard/assets/reports/:reportType', 'REPORT', 30, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(49, 11, 'chart_of_accounts', 'Chart of Accounts', 'Chart of accounts setup.', '/dashboard/accounting/chart-of-accounts', 'SIDEBAR', 10, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(50, 11, 'bank_accounts', 'Bank Accounts', 'Bank account setup.', '/dashboard/accounting/bank-accounts', 'SIDEBAR', 20, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(51, 11, 'journal_entries', 'Journal Entry', 'Manual journal entry.', '/dashboard/accounting/journal-entry', 'SIDEBAR', 30, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(52, 11, 'general_journal', 'General Journal', 'General journal report.', '/dashboard/accounting/general-journal', 'SIDEBAR', 40, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(53, 11, 'general_ledger', 'General Ledger', 'General ledger report.', '/dashboard/accounting/general-ledger', 'SIDEBAR', 50, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(54, 11, 'trial_balance', 'Trial Balance', 'Trial balance report.', '/dashboard/accounting/trial-balance', 'SIDEBAR', 60, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(55, 11, 'balance_sheet', 'Balance Sheet', 'Balance sheet report.', '/dashboard/accounting/balance-sheet', 'SIDEBAR', 70, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(56, 11, 'profit_loss', 'Profit / Loss', 'Profit and loss report.', '/dashboard/accounting/profit-loss', 'SIDEBAR', 80, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(57, 11, 'cash_flow', 'Cash Flow Accumulated', 'Accumulated cash flow report.', '/dashboard/accounting/cash-flow', 'SIDEBAR', 90, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(58, 11, 'cash_flow_monthly', 'Cash Flow Monthly', 'Monthly cash flow report.', '/dashboard/accounting/cash-flow-monthly', 'SIDEBAR', 100, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47');

-- --------------------------------------------------------

--
-- Table structure for table `permission_modules`
--

CREATE TABLE `permission_modules` (
  `id` bigint(20) NOT NULL,
  `code` varchar(80) NOT NULL,
  `name` varchar(120) NOT NULL,
  `description` text DEFAULT NULL,
  `sort_order` int(11) NOT NULL DEFAULT 0,
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `permission_modules`
--

INSERT INTO `permission_modules` (`id`, `code`, `name`, `description`, `sort_order`, `is_active`, `created_at`, `updated_at`) VALUES
(1, 'dashboard', 'Dashboard', 'Dashboard KPIs, alerts, and management summary.', 10, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(2, 'settings', 'Settings', 'System setup, users, roles, branches, and configuration.', 20, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(3, 'borrowers', 'Borrowers', 'Borrower registration, groups, and documents.', 30, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(4, 'loans', 'Loans', 'Loan applications, approvals, disbursement, terms, files, and tabs.', 40, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(5, 'loan_monitoring', 'Loan Monitoring', 'Loan dues, arrears, and past maturity monitoring.', 50, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(6, 'repayments', 'Repayments', 'Loan repayment recording and repayment reports.', 60, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(7, 'collateral', 'Collateral', 'Collateral records, documents, images, and collateral calendar.', 70, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(8, 'collection_sheets', 'Collection Sheets', 'Daily and missed repayment collection sheets.', 80, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(9, 'expenses', 'Expenses', 'Operational expenses, approvals, categories, and vendors.', 90, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(10, 'assets', 'Asset Management', 'Fixed assets, categories, depreciation, disposal, and reports.', 100, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47'),
(11, 'accounting', 'Accounting', 'Chart of accounts, journals, ledgers, and financial reports.', 110, 1, '2026-07-17 13:07:47', '2026-07-17 13:07:47');

-- --------------------------------------------------------

--
-- Table structure for table `repayment_approval_history`
--

CREATE TABLE `repayment_approval_history` (
  `id` bigint(20) NOT NULL,
  `repayment_id` bigint(20) DEFAULT NULL,
  `batch_id` bigint(20) DEFAULT NULL,
  `action` enum('submitted','approved','rejected') NOT NULL,
  `remarks` text DEFAULT NULL,
  `performed_by` bigint(20) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `repayment_batches`
--

CREATE TABLE `repayment_batches` (
  `id` bigint(20) NOT NULL,
  `batch_number` varchar(50) NOT NULL,
  `total_records` int(11) DEFAULT 0,
  `total_amount` decimal(15,2) DEFAULT 0.00,
  `source` enum('manual','csv_upload') DEFAULT 'manual',
  `uploaded_file` varchar(500) DEFAULT NULL,
  `status` enum('pending','approved','rejected') DEFAULT 'pending',
  `created_by` bigint(20) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `roles`
--

CREATE TABLE `roles` (
  `id` bigint(20) NOT NULL,
  `name` varchar(100) NOT NULL,
  `description` text DEFAULT NULL,
  `is_system_role` tinyint(1) NOT NULL DEFAULT 0,
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `roles`
--

INSERT INTO `roles` (`id`, `name`, `description`, `is_system_role`, `is_active`, `created_at`, `updated_at`) VALUES
(1, 'Administrator', 'Branch manager role', 0, 1, '2026-06-22 12:37:38', '2026-07-17 13:07:47'),
(2, 'Loan_officer', 'In charge of collecting loans', 0, 1, '2026-06-23 09:28:01', '2026-07-17 13:07:47'),
(3, 'Cashier', 'This will be responsible for handling the money related request for sure.', 0, 1, '2026-07-17 21:27:38', '2026-07-17 21:27:38');

-- --------------------------------------------------------

--
-- Table structure for table `role_permissions`
--

CREATE TABLE `role_permissions` (
  `role_id` bigint(20) NOT NULL,
  `permission_id` bigint(20) NOT NULL,
  `is_allowed` tinyint(1) NOT NULL DEFAULT 1,
  `granted_by` bigint(20) DEFAULT NULL,
  `granted_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `role_permissions`
--

INSERT INTO `role_permissions` (`role_id`, `permission_id`, `is_allowed`, `granted_by`, `granted_at`) VALUES
(2, 5, 1, 1, '2026-07-17 19:24:06'),
(2, 8, 1, 1, '2026-07-17 19:24:06'),
(2, 9, 1, 1, '2026-07-17 19:24:06'),
(2, 15, 1, 1, '2026-07-17 19:24:06'),
(2, 24, 1, 1, '2026-07-17 19:24:06'),
(2, 27, 1, 1, '2026-07-17 19:24:06'),
(2, 28, 1, 1, '2026-07-17 19:24:06'),
(2, 34, 1, 1, '2026-07-17 19:24:06'),
(2, 43, 1, 1, '2026-07-17 19:24:06'),
(2, 46, 1, 1, '2026-07-17 19:24:06'),
(2, 47, 1, 1, '2026-07-17 19:24:06'),
(2, 53, 1, 1, '2026-07-17 19:24:06'),
(2, 66, 1, 1, '2026-07-17 19:24:06'),
(2, 132, 1, 1, '2026-07-17 19:24:06'),
(2, 133, 1, 1, '2026-07-17 19:24:06'),
(2, 134, 1, 1, '2026-07-17 19:24:06'),
(2, 135, 1, 1, '2026-07-17 19:24:06'),
(2, 138, 1, 1, '2026-07-17 19:24:06'),
(2, 139, 1, 1, '2026-07-17 19:24:06'),
(2, 140, 1, 1, '2026-07-17 19:24:06');

-- --------------------------------------------------------

--
-- Table structure for table `settings`
--

CREATE TABLE `settings` (
  `id` bigint(20) NOT NULL,
  `setting_key` varchar(100) NOT NULL,
  `setting_value` text DEFAULT NULL,
  `description` text DEFAULT NULL,
  `updated_by` bigint(20) DEFAULT NULL,
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `sms_logs`
--

CREATE TABLE `sms_logs` (
  `id` bigint(20) NOT NULL,
  `recipient_phone` varchar(30) NOT NULL,
  `message` text NOT NULL,
  `status` enum('pending','sent','failed') DEFAULT 'pending',
  `related_type` varchar(100) DEFAULT NULL,
  `related_id` bigint(20) DEFAULT NULL,
  `sent_by` bigint(20) DEFAULT NULL,
  `sent_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` bigint(20) NOT NULL,
  `role_id` bigint(20) NOT NULL,
  `branch_id` bigint(20) DEFAULT NULL,
  `name` varchar(150) NOT NULL,
  `email` varchar(150) NOT NULL,
  `phone` varchar(30) DEFAULT NULL,
  `password` varchar(255) NOT NULL,
  `status` varchar(20) NOT NULL,
  `last_login_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `role_id`, `branch_id`, `name`, `email`, `phone`, `password`, `status`, `last_login_at`, `created_at`, `updated_at`) VALUES
(1, 1, NULL, 'System Administrator', 'admin@iamfinance.com', NULL, '$2a$10$4HceHDT6ND46ylrtZHrpK.kJ8auEsdWYLzftIjHsAyFLDYTBozqJu', 'active', '2026-08-01 12:27:13', '2026-06-22 13:01:59', '2026-08-01 12:27:14'),
(2, 1, 2, 'Jane Admin', 'jane.admin@example.com', '+250788222222', '$2a$10$dF9koXUkgtmtQUACqZz9B.qPW.HNmRjcZOd4sJDV40xfPApo6RheO', 'active', NULL, '2026-06-22 13:42:28', '2026-06-22 13:42:28'),
(3, 2, 2, 'MURANGIRA Joel', 'loan-officer@iamfinance.com', '0781796824', '$2a$10$ZNXRSip4AavAWik3SoeHQ.0eIhjxjYWAD41B3yaXgkw17FpxoYmAS', 'active', '2026-07-18 09:29:21', '2026-06-23 09:28:46', '2026-07-18 09:29:21'),
(4, 3, 2, 'MUNANIRA Onesme', 'onesme@gmail.com', '0724728389', '$2a$10$A7DfgEBW./89LzINwoGxJOlaZHDsbzKSQVd5WzFSte0aNjbyty6v2', 'active', '2026-07-17 21:28:42', '2026-07-17 21:28:15', '2026-07-17 21:28:42');

-- --------------------------------------------------------

--
-- Table structure for table `user_permission_overrides`
--

CREATE TABLE `user_permission_overrides` (
  `user_id` bigint(20) NOT NULL,
  `permission_id` bigint(20) NOT NULL,
  `effect` varchar(10) NOT NULL,
  `reason` varchar(500) DEFAULT NULL,
  `expires_at` datetime DEFAULT NULL,
  `created_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `user_roles`
--

CREATE TABLE `user_roles` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `role_id` bigint(20) NOT NULL,
  `branch_id` bigint(20) DEFAULT NULL,
  `data_scope` varchar(30) NOT NULL,
  `assigned_by` bigint(20) DEFAULT NULL,
  `assigned_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `expires_at` datetime DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `user_roles`
--

INSERT INTO `user_roles` (`id`, `user_id`, `role_id`, `branch_id`, `data_scope`, `assigned_by`, `assigned_at`, `expires_at`, `is_active`) VALUES
(1, 1, 1, NULL, 'ORGANIZATION', NULL, '2026-07-17 13:07:47', NULL, 1),
(2, 2, 1, 2, 'ORGANIZATION', NULL, '2026-07-17 13:07:47', NULL, 1),
(3, 3, 2, 2, 'BRANCH', NULL, '2026-07-17 13:07:47', NULL, 1),
(4, 1, 2, 2, 'OWN', 1, '2026-07-17 19:21:21', '2026-09-17 21:21:00', 0);

-- --------------------------------------------------------

--
-- Table structure for table `user_role_branch_access`
--

CREATE TABLE `user_role_branch_access` (
  `user_role_id` bigint(20) NOT NULL,
  `branch_id` bigint(20) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `vendors`
--

CREATE TABLE `vendors` (
  `id` bigint(20) NOT NULL,
  `address` varchar(255) DEFAULT NULL,
  `city` varchar(100) DEFAULT NULL,
  `company_name` varchar(150) DEFAULT NULL,
  `country` varchar(100) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `email` varchar(150) DEFAULT NULL,
  `first_name` varchar(100) DEFAULT NULL,
  `last_name` varchar(100) DEFAULT NULL,
  `notes` text DEFAULT NULL,
  `payment_terms` varchar(100) DEFAULT NULL,
  `phone_number` varchar(30) NOT NULL,
  `province` varchar(100) DEFAULT NULL,
  `status` enum('ACTIVE','INACTIVE') NOT NULL,
  `tax_identification_number` varchar(100) DEFAULT NULL,
  `updated_at` datetime(6) NOT NULL,
  `vendor_number` varchar(30) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `vendor_files`
--

CREATE TABLE `vendor_files` (
  `id` bigint(20) NOT NULL,
  `file_name` varchar(255) NOT NULL,
  `file_path` varchar(500) NOT NULL,
  `file_size` bigint(20) DEFAULT NULL,
  `uploaded_at` datetime(6) NOT NULL,
  `uploaded_by` bigint(20) DEFAULT NULL,
  `vendor_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Stand-in structure for view `v_role_permissions`
-- (See below for the actual view)
--
CREATE TABLE `v_role_permissions` (
`role_id` bigint(20)
,`role_name` varchar(100)
,`permission_id` bigint(20)
,`permission_code` varchar(180)
,`module_code` varchar(80)
,`feature_code` varchar(100)
,`action_code` varchar(60)
,`label` varchar(180)
,`description` text
,`route_path` varchar(255)
,`is_menu_permission` tinyint(1)
,`is_workflow_permission` tinyint(1)
,`is_accounting_sensitive` tinyint(1)
,`is_allowed` tinyint(1)
);

-- --------------------------------------------------------

--
-- Stand-in structure for view `v_user_effective_permissions`
-- (See below for the actual view)
--
CREATE TABLE `v_user_effective_permissions` (
`user_id` bigint(20)
,`user_email` varchar(150)
,`user_name` varchar(150)
,`role_id` bigint(20)
,`role_name` varchar(100)
,`branch_id` bigint(20)
,`data_scope` varchar(30)
,`permission_id` bigint(20)
,`permission_code` varchar(180)
,`module_code` varchar(80)
,`feature_code` varchar(100)
,`action_code` varchar(60)
,`label` varchar(180)
,`route_path` varchar(255)
,`source` varchar(13)
);

-- --------------------------------------------------------

--
-- Structure for view `v_role_permissions`
--
DROP TABLE IF EXISTS `v_role_permissions`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v_role_permissions`  AS SELECT `r`.`id` AS `role_id`, `r`.`name` AS `role_name`, `p`.`id` AS `permission_id`, `p`.`code` AS `permission_code`, `pm`.`code` AS `module_code`, `pf`.`code` AS `feature_code`, `pa`.`code` AS `action_code`, `p`.`label` AS `label`, `p`.`description` AS `description`, `p`.`route_path` AS `route_path`, `p`.`is_menu_permission` AS `is_menu_permission`, `p`.`is_workflow_permission` AS `is_workflow_permission`, `p`.`is_accounting_sensitive` AS `is_accounting_sensitive`, `rp`.`is_allowed` AS `is_allowed` FROM (((((`roles` `r` join `role_permissions` `rp` on(`rp`.`role_id` = `r`.`id`)) join `permissions` `p` on(`p`.`id` = `rp`.`permission_id`)) join `permission_features` `pf` on(`pf`.`id` = `p`.`feature_id`)) join `permission_modules` `pm` on(`pm`.`id` = `pf`.`module_id`)) join `permission_actions` `pa` on(`pa`.`id` = `p`.`action_id`)) WHERE `p`.`is_active` = 1 AND `r`.`is_active` = 1 AND `pm`.`is_active` = 1 AND `pf`.`is_active` = 1 AND `pa`.`is_active` = 1 ;

-- --------------------------------------------------------

--
-- Structure for view `v_user_effective_permissions`
--
DROP TABLE IF EXISTS `v_user_effective_permissions`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `v_user_effective_permissions`  AS SELECT DISTINCT `u`.`id` AS `user_id`, `u`.`email` AS `user_email`, `u`.`name` AS `user_name`, `r`.`id` AS `role_id`, `r`.`name` AS `role_name`, `ur`.`branch_id` AS `branch_id`, `ur`.`data_scope` AS `data_scope`, `p`.`id` AS `permission_id`, `p`.`code` AS `permission_code`, `pm`.`code` AS `module_code`, `pf`.`code` AS `feature_code`, `pa`.`code` AS `action_code`, `p`.`label` AS `label`, `p`.`route_path` AS `route_path`, 'ROLE' AS `source` FROM ((((((((`users` `u` join `user_roles` `ur` on(`ur`.`user_id` = `u`.`id` and `ur`.`is_active` = 1 and (`ur`.`expires_at` is null or `ur`.`expires_at` > current_timestamp()))) join `roles` `r` on(`r`.`id` = `ur`.`role_id` and `r`.`is_active` = 1)) join `role_permissions` `rp` on(`rp`.`role_id` = `r`.`id` and `rp`.`is_allowed` = 1)) join `permissions` `p` on(`p`.`id` = `rp`.`permission_id`)) join `permission_features` `pf` on(`pf`.`id` = `p`.`feature_id`)) join `permission_modules` `pm` on(`pm`.`id` = `pf`.`module_id`)) join `permission_actions` `pa` on(`pa`.`id` = `p`.`action_id`)) left join `user_permission_overrides` `deny_override` on(`deny_override`.`user_id` = `u`.`id` and `deny_override`.`permission_id` = `p`.`id` and `deny_override`.`effect` = 'DENY' and (`deny_override`.`expires_at` is null or `deny_override`.`expires_at` > current_timestamp()))) WHERE `p`.`is_active` = 1 AND `pm`.`is_active` = 1 AND `pf`.`is_active` = 1 AND `pa`.`is_active` = 1 AND `deny_override`.`permission_id` is nullunionselect distinct `u`.`id` AS `user_id`,`u`.`email` AS `user_email`,`u`.`name` AS `user_name`,NULL AS `role_id`,NULL AS `role_name`,NULL AS `branch_id`,'ORGANIZATION' AS `data_scope`,`p`.`id` AS `permission_id`,`p`.`code` AS `permission_code`,`pm`.`code` AS `module_code`,`pf`.`code` AS `feature_code`,`pa`.`code` AS `action_code`,`p`.`label` AS `label`,`p`.`route_path` AS `route_path`,'USER_OVERRIDE' AS `source` from ((((((`users` `u` join `user_permission_overrides` `allow_override` on(`allow_override`.`user_id` = `u`.`id` and `allow_override`.`effect` = 'ALLOW' and (`allow_override`.`expires_at` is null or `allow_override`.`expires_at` > current_timestamp()))) join `permissions` `p` on(`p`.`id` = `allow_override`.`permission_id`)) join `permission_features` `pf` on(`pf`.`id` = `p`.`feature_id`)) join `permission_modules` `pm` on(`pm`.`id` = `pf`.`module_id`)) join `permission_actions` `pa` on(`pa`.`id` = `p`.`action_id`)) left join `user_permission_overrides` `deny_override` on(`deny_override`.`user_id` = `u`.`id` and `deny_override`.`permission_id` = `p`.`id` and `deny_override`.`effect` = 'DENY' and (`deny_override`.`expires_at` is null or `deny_override`.`expires_at` > current_timestamp()))) where `p`.`is_active` = 1 and `pm`.`is_active` = 1 and `pf`.`is_active` = 1 and `pa`.`is_active` = 1 and `deny_override`.`permission_id` is null  ;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `account_groups`
--
ALTER TABLE `account_groups`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`);

--
-- Indexes for table `account_types`
--
ALTER TABLE `account_types`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`),
  ADD KEY `group_id` (`group_id`);

--
-- Indexes for table `acquisition_types`
--
ALTER TABLE `acquisition_types`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`),
  ADD UNIQUE KEY `uk_acquisition_types_name` (`name`);

--
-- Indexes for table `assets`
--
ALTER TABLE `assets`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `asset_number` (`asset_number`),
  ADD UNIQUE KEY `uk_assets_asset_number` (`asset_number`),
  ADD KEY `fk_assets_category` (`asset_category_id`),
  ADD KEY `fk_assets_acquisition_type` (`acquisition_type_id`),
  ADD KEY `fk_assets_offset_account` (`offset_account_id`),
  ADD KEY `fk_assets_depreciation_method` (`depreciation_method_id`),
  ADD KEY `fk_assets_status` (`asset_status_id`),
  ADD KEY `fk_assets_condition` (`asset_condition_id`),
  ADD KEY `fk_assets_acquisition_journal` (`acquisition_journal_entry_id`),
  ADD KEY `FK3n8ypo75yk73lup41ba8sltn5` (`branch_id`),
  ADD KEY `FKomivswycaxmal9hy9ou1xlj99` (`created_by`),
  ADD KEY `FKmxkdbqw5qai7o3kcwsllg1u1q` (`vendor_id`);

--
-- Indexes for table `asset_attachments`
--
ALTER TABLE `asset_attachments`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_asset_attachment_asset` (`asset_id`),
  ADD KEY `FKrup7l2y4k5nawf74ovmkwpy8h` (`uploaded_by`);

--
-- Indexes for table `asset_book_values`
--
ALTER TABLE `asset_book_values`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKq1c4jd68qvksrp688eiqaq7la` (`asset_id`);

--
-- Indexes for table `asset_categories`
--
ALTER TABLE `asset_categories`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`),
  ADD UNIQUE KEY `uk_asset_categories_name` (`name`),
  ADD KEY `fk_asset_category_asset_account` (`asset_account_id`),
  ADD KEY `fk_asset_category_accumulated_depreciation` (`accumulated_depreciation_account_id`),
  ADD KEY `fk_asset_category_depreciation_expense` (`depreciation_expense_account_id`),
  ADD KEY `fk_asset_category_disposal_gain_loss` (`disposal_gain_loss_account_id`),
  ADD KEY `fk_asset_category_depreciation_method` (`depreciation_method_id`);

--
-- Indexes for table `asset_conditions`
--
ALTER TABLE `asset_conditions`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`),
  ADD UNIQUE KEY `uk_asset_conditions_name` (`name`);

--
-- Indexes for table `asset_depreciation_history`
--
ALTER TABLE `asset_depreciation_history`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `depreciation_schedule_id` (`depreciation_schedule_id`),
  ADD KEY `fk_dep_history_asset` (`asset_id`),
  ADD KEY `fk_dep_history_journal` (`journal_entry_id`);

--
-- Indexes for table `asset_depreciation_schedules`
--
ALTER TABLE `asset_depreciation_schedules`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_asset_depreciation_period` (`asset_id`,`period_number`),
  ADD UNIQUE KEY `uq_asset_depreciation_date` (`asset_id`,`depreciation_date`),
  ADD KEY `fk_dep_schedule_journal` (`journal_entry_id`);

--
-- Indexes for table `asset_disposals`
--
ALTER TABLE `asset_disposals`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `asset_id` (`asset_id`),
  ADD UNIQUE KEY `uk_asset_disposals_asset` (`asset_id`),
  ADD KEY `fk_asset_disposal_type` (`disposal_type_id`),
  ADD KEY `fk_asset_disposal_proceeds_account` (`proceeds_account_id`),
  ADD KEY `fk_asset_disposal_journal` (`journal_entry_id`),
  ADD KEY `FKp1kxpwt4jd3xac2vkqcui0yaq` (`destination_account_id`);

--
-- Indexes for table `asset_disposal_types`
--
ALTER TABLE `asset_disposal_types`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`),
  ADD UNIQUE KEY `uk_asset_disposal_types_name` (`name`);

--
-- Indexes for table `asset_maintenance`
--
ALTER TABLE `asset_maintenance`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK8lt280q9ldafevop8uibal9oh` (`asset_id`),
  ADD KEY `FKipru4yhw8wtomuw6mqv2mbdja` (`vendor_id`);

--
-- Indexes for table `asset_statuses`
--
ALTER TABLE `asset_statuses`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`),
  ADD UNIQUE KEY `uk_asset_statuses_name` (`name`);

--
-- Indexes for table `asset_subtypes`
--
ALTER TABLE `asset_subtypes`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_asset_subtypes_type_name` (`asset_type_id`,`name`);

--
-- Indexes for table `asset_transfers`
--
ALTER TABLE `asset_transfers`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKdwv2g7tatmkpsotvlgqa5yi1y` (`asset_id`),
  ADD KEY `FK64b9153vxf9fb608kt8d9rvwh` (`from_branch_id`),
  ADD KEY `FKe9jk6reebbjqxfssq8c6n8yl7` (`to_branch_id`),
  ADD KEY `FKlujryr79y1xdkxupcds50wh20` (`transferred_by`);

--
-- Indexes for table `asset_types`
--
ALTER TABLE `asset_types`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_asset_types_name` (`name`);

--
-- Indexes for table `asset_verifications`
--
ALTER TABLE `asset_verifications`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK66d2ev6di866k2aoecu226ake` (`asset_id`),
  ADD KEY `FKi73dovgt5yw0ywuye38gndto2` (`asset_condition_id`),
  ADD KEY `FK8oh4dvd8t1mdxgjvide14n61b` (`verified_by`);

--
-- Indexes for table `bank_accounts`
--
ALTER TABLE `bank_accounts`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `account_number` (`account_number`),
  ADD UNIQUE KEY `uk_bank_accounts_account_number` (`account_number`),
  ADD KEY `fk_bank_account_chart_account` (`chart_account_id`);

--
-- Indexes for table `bank_reconciliations`
--
ALTER TABLE `bank_reconciliations`
  ADD PRIMARY KEY (`id`),
  ADD KEY `bank_account_id` (`bank_account_id`),
  ADD KEY `reconciled_by` (`reconciled_by`);

--
-- Indexes for table `bank_transactions`
--
ALTER TABLE `bank_transactions`
  ADD PRIMARY KEY (`id`),
  ADD KEY `bank_account_id` (`bank_account_id`),
  ADD KEY `journal_entry_id` (`journal_entry_id`),
  ADD KEY `created_by` (`created_by`);

--
-- Indexes for table `borrowers`
--
ALTER TABLE `borrowers`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `client_number` (`client_number`),
  ADD UNIQUE KEY `uk_borrowers_client_number` (`client_number`),
  ADD KEY `fk_borrowers_branch` (`branch_id`),
  ADD KEY `fk_borrowers_assigned_officer` (`assigned_officer`),
  ADD KEY `fk_borrowers_created_by` (`created_by`),
  ADD KEY `FKafeg3v8uo1mik3trrbw5f4u5n` (`assigned_loan_officer_id`);

--
-- Indexes for table `borrower_documents`
--
ALTER TABLE `borrower_documents`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_borrower_documents_borrower` (`borrower_id`),
  ADD KEY `fk_borrower_documents_uploaded_by` (`uploaded_by`),
  ADD KEY `fk_borrower_documents_document_type` (`document_type_id`);

--
-- Indexes for table `borrower_groups`
--
ALTER TABLE `borrower_groups`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `group_code` (`group_code`),
  ADD UNIQUE KEY `uk_borrower_groups_group_code` (`group_code`),
  ADD KEY `branch_id` (`branch_id`),
  ADD KEY `created_by` (`created_by`);

--
-- Indexes for table `borrower_group_members`
--
ALTER TABLE `borrower_group_members`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `borrower_group_id` (`borrower_group_id`,`borrower_id`),
  ADD UNIQUE KEY `uk_borrower_group_members_group_borrower` (`borrower_group_id`,`borrower_id`),
  ADD KEY `borrower_id` (`borrower_id`);

--
-- Indexes for table `branches`
--
ALTER TABLE `branches`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `code` (`code`),
  ADD UNIQUE KEY `uk_branches_code` (`code`),
  ADD UNIQUE KEY `uk_branches_email` (`email`);

--
-- Indexes for table `calendar_events`
--
ALTER TABLE `calendar_events`
  ADD PRIMARY KEY (`id`),
  ADD KEY `loan_id` (`loan_id`),
  ADD KEY `borrower_id` (`borrower_id`),
  ADD KEY `assigned_to` (`assigned_to`),
  ADD KEY `created_by` (`created_by`);

--
-- Indexes for table `cash_flow_types`
--
ALTER TABLE `cash_flow_types`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`);

--
-- Indexes for table `chart_of_accounts`
--
ALTER TABLE `chart_of_accounts`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `account_code` (`code`),
  ADD UNIQUE KEY `uk_chart_of_accounts_company_code` (`company_name`,`code`),
  ADD KEY `account_type` (`account_type`),
  ADD KEY `account_group_id` (`account_group_id`),
  ADD KEY `parent_id` (`parent_id`),
  ADD KEY `cash_flow_type_id` (`cash_flow_type_id`);

--
-- Indexes for table `collaterals`
--
ALTER TABLE `collaterals`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKkjqudqwswivftkj6ey8g57sxj` (`collateral_number`),
  ADD KEY `FKj471sj1jbggl5hc7kgn357ux8` (`collateral_type_id`),
  ADD KEY `FKmalti37724m65f04u07c0nn9h` (`loan_id`),
  ADD KEY `FKjxpa766thc0dkj99djqa0r17m` (`status_id`);

--
-- Indexes for table `collateral_documents`
--
ALTER TABLE `collateral_documents`
  ADD PRIMARY KEY (`id`),
  ADD KEY `uploaded_by` (`uploaded_by`),
  ADD KEY `fk_collateral_documents_collateral` (`collateral_id`);

--
-- Indexes for table `collateral_images`
--
ALTER TABLE `collateral_images`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_collateral_images_collateral` (`collateral_id`);

--
-- Indexes for table `collateral_statuses`
--
ALTER TABLE `collateral_statuses`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKfoa6lqh6oka6u9hm3gk5bkcta` (`name`);

--
-- Indexes for table `collateral_types`
--
ALTER TABLE `collateral_types`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UKrav4ic59sw8d3skmlhjm08vte` (`name`);

--
-- Indexes for table `collection_actions`
--
ALTER TABLE `collection_actions`
  ADD PRIMARY KEY (`id`),
  ADD KEY `loan_id` (`loan_id`),
  ADD KEY `performed_by` (`performed_by`);

--
-- Indexes for table `collection_notes`
--
ALTER TABLE `collection_notes`
  ADD PRIMARY KEY (`id`),
  ADD KEY `loan_id` (`loan_id`),
  ADD KEY `created_by` (`created_by`);

--
-- Indexes for table `depreciation_methods`
--
ALTER TABLE `depreciation_methods`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`),
  ADD UNIQUE KEY `uk_depreciation_methods_name` (`name`);

--
-- Indexes for table `disbursers`
--
ALTER TABLE `disbursers`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `document_types`
--
ALTER TABLE `document_types`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`),
  ADD UNIQUE KEY `uk_document_types_name` (`name`);

--
-- Indexes for table `email_logs`
--
ALTER TABLE `email_logs`
  ADD PRIMARY KEY (`id`),
  ADD KEY `sent_by` (`sent_by`);

--
-- Indexes for table `employees`
--
ALTER TABLE `employees`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `employee_number` (`employee_number`),
  ADD KEY `user_id` (`user_id`),
  ADD KEY `branch_id` (`branch_id`);

--
-- Indexes for table `expenses`
--
ALTER TABLE `expenses`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_expenses_expense_number` (`expense_number`),
  ADD KEY `FKsklbd5m6ec9majddc5ni7lyyy` (`branch_id`),
  ADD KEY `FKbaxwc768vgu6do6ddph98ida1` (`cash_account_id`),
  ADD KEY `FKg7aulw52en8nct0mjq8uut03q` (`category_id`),
  ADD KEY `FKko0thccfpwh1bj150j3d4kq7m` (`created_by`),
  ADD KEY `FKnacoj5xp6dlr2okcjcuhl55a0` (`loan_id`),
  ADD KEY `FK3bxuel18l0ajrn465dtmbul6n` (`vendor_id`);

--
-- Indexes for table `expense_categories`
--
ALTER TABLE `expense_categories`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_expense_categories_name` (`name`),
  ADD KEY `FKmo97899hlvcduoab37db2k1om` (`expense_account_id`);

--
-- Indexes for table `expense_files`
--
ALTER TABLE `expense_files`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKod4xb9f15ivqmu6ol1lpuuc9w` (`expense_id`),
  ADD KEY `FKcikl54q5rkk9cnwd78ce7i9qk` (`uploaded_by`);

--
-- Indexes for table `generated_loan_penalties`
--
ALTER TABLE `generated_loan_penalties`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_generated_penalty_loan` (`loan_id`),
  ADD KEY `fk_generated_penalty_schedule` (`repayment_schedule_id`),
  ADD KEY `fk_generated_penalty_created_by` (`created_by`);

--
-- Indexes for table `import_batches`
--
ALTER TABLE `import_batches`
  ADD PRIMARY KEY (`id`),
  ADD KEY `uploaded_by` (`uploaded_by`);

--
-- Indexes for table `inter_bank_transfers`
--
ALTER TABLE `inter_bank_transfers`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `transfer_number` (`transfer_number`),
  ADD KEY `from_bank_account_id` (`from_bank_account_id`),
  ADD KEY `to_bank_account_id` (`to_bank_account_id`),
  ADD KEY `created_by` (`created_by`);

--
-- Indexes for table `journal_entries`
--
ALTER TABLE `journal_entries`
  ADD PRIMARY KEY (`id`),
  ADD KEY `created_by` (`created_by`);

--
-- Indexes for table `journal_entry_lines`
--
ALTER TABLE `journal_entry_lines`
  ADD PRIMARY KEY (`id`),
  ADD KEY `journal_entry_id` (`journal_entry_id`),
  ADD KEY `account_id` (`account_id`);

--
-- Indexes for table `loans`
--
ALTER TABLE `loans`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `loan_number` (`loan_number`),
  ADD UNIQUE KEY `loan_account` (`loan_account`),
  ADD UNIQUE KEY `uk_loans_loan_number` (`loan_number`),
  ADD UNIQUE KEY `uk_loans_loan_account` (`loan_account`),
  ADD KEY `branch_id` (`branch_id`),
  ADD KEY `borrower_id` (`borrower_id`),
  ADD KEY `loan_product_id` (`loan_product_id`),
  ADD KEY `submitted_by` (`submitted_by`),
  ADD KEY `approved_by` (`approved_by`),
  ADD KEY `returned_by` (`returned_by`),
  ADD KEY `FK3lsy3k07nxu8de632keopkgcq` (`disbursed_by`),
  ADD KEY `FK82r0b66c9ji4ugq8ml6ifsrp8` (`loan_officer_id`);

--
-- Indexes for table `loan_approval_history`
--
ALTER TABLE `loan_approval_history`
  ADD PRIMARY KEY (`id`),
  ADD KEY `loan_id` (`loan_id`),
  ADD KEY `performed_by` (`performed_by`);

--
-- Indexes for table `loan_collaterals`
--
ALTER TABLE `loan_collaterals`
  ADD PRIMARY KEY (`id`),
  ADD KEY `loan_id` (`loan_id`);

--
-- Indexes for table `loan_collateral_leases`
--
ALTER TABLE `loan_collateral_leases`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKqy5sjo6cp0ytxbxqnu1cb11i2` (`loan_id`);

--
-- Indexes for table `loan_disbursements`
--
ALTER TABLE `loan_disbursements`
  ADD PRIMARY KEY (`id`),
  ADD KEY `loan_id` (`loan_id`),
  ADD KEY `disbursed_by` (`disbursed_by`),
  ADD KEY `FK8uq6fo3fdib7yavaibmi3ftkg` (`source_account_id`);

--
-- Indexes for table `loan_fees`
--
ALTER TABLE `loan_fees`
  ADD PRIMARY KEY (`id`),
  ADD KEY `loan_id` (`loan_id`);

--
-- Indexes for table `loan_files`
--
ALTER TABLE `loan_files`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKrbvxqiymi0bis8c866pyckqhm` (`folder_id`),
  ADD KEY `FKkp3j7yx9hi4tixblacj48dwob` (`loan_id`);

--
-- Indexes for table `loan_file_audit_logs`
--
ALTER TABLE `loan_file_audit_logs`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK8hvw3otlry614c6ey2eg6gcu4` (`loan_id`);

--
-- Indexes for table `loan_file_folders`
--
ALTER TABLE `loan_file_folders`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FK9gptteltg9407yiurotc4u1ke` (`loan_id`),
  ADD KEY `FKdd09whbxpwkwsd20vc1qi4scd` (`parent_folder_id`);

--
-- Indexes for table `loan_guarantors`
--
ALTER TABLE `loan_guarantors`
  ADD PRIMARY KEY (`id`),
  ADD KEY `loan_id` (`loan_id`);

--
-- Indexes for table `loan_officers`
--
ALTER TABLE `loan_officers`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKie5sra5uxdy96evogvb5fca1y` (`branch_id`),
  ADD KEY `FKg2j3bcnkccqgsa5bbpt8bfu7l` (`user_id`);

--
-- Indexes for table `loan_penalty_settings`
--
ALTER TABLE `loan_penalty_settings`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `loan_id` (`loan_id`),
  ADD UNIQUE KEY `uk_loan_penalty_settings_loan` (`loan_id`),
  ADD KEY `fk_loan_penalty_settings_income_account` (`income_account_id`),
  ADD KEY `fk_loan_penalty_settings_created_by` (`created_by`),
  ADD KEY `fk_loan_penalty_settings_updated_by` (`updated_by`);

--
-- Indexes for table `loan_products`
--
ALTER TABLE `loan_products`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`),
  ADD UNIQUE KEY `code` (`code`),
  ADD UNIQUE KEY `uk_loan_products_name` (`name`),
  ADD UNIQUE KEY `uk_loan_products_code` (`code`),
  ADD KEY `fk_loan_products_created_by` (`created_by`),
  ADD KEY `fk_loan_products_updated_by` (`updated_by`);

--
-- Indexes for table `loan_product_penalty_settings`
--
ALTER TABLE `loan_product_penalty_settings`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `loan_product_id` (`loan_product_id`),
  ADD UNIQUE KEY `uk_product_penalty_product` (`loan_product_id`),
  ADD KEY `fk_product_penalty_income_account` (`income_account_id`),
  ADD KEY `fk_product_penalty_created_by` (`created_by`),
  ADD KEY `fk_product_penalty_updated_by` (`updated_by`);

--
-- Indexes for table `loan_repayments`
--
ALTER TABLE `loan_repayments`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `receipt_number` (`receipt_number`),
  ADD KEY `loan_id` (`loan_id`),
  ADD KEY `schedule_id` (`schedule_id`),
  ADD KEY `received_by` (`received_by`),
  ADD KEY `fk_repayments_batch` (`batch_id`),
  ADD KEY `fk_loan_repayments_received_account` (`received_account_id`),
  ADD KEY `fk_loan_repayments_accounting_journal` (`accounting_journal_id`);

--
-- Indexes for table `loan_repayment_schedules`
--
ALTER TABLE `loan_repayment_schedules`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `loan_id` (`loan_id`,`installment_number`),
  ADD UNIQUE KEY `uk_schedule_loan_installment` (`loan_id`,`installment_number`);

--
-- Indexes for table `number_sequences`
--
ALTER TABLE `number_sequences`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `sequence_name` (`sequence_name`),
  ADD UNIQUE KEY `uk_number_sequences_name_branch` (`sequence_name`,`branch_id`),
  ADD KEY `FK4xnkk222vthw5sp8ysbhgtrvi` (`branch_id`);

--
-- Indexes for table `payrolls`
--
ALTER TABLE `payrolls`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `employee_id` (`employee_id`,`payroll_month`,`payroll_year`),
  ADD KEY `created_by` (`created_by`),
  ADD KEY `approved_by` (`approved_by`),
  ADD KEY `paid_by` (`paid_by`);

--
-- Indexes for table `payroll_items`
--
ALTER TABLE `payroll_items`
  ADD PRIMARY KEY (`id`),
  ADD KEY `payroll_id` (`payroll_id`);

--
-- Indexes for table `permissions`
--
ALTER TABLE `permissions`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `code` (`code`),
  ADD UNIQUE KEY `uq_permission_feature_action` (`feature_id`,`action_id`),
  ADD KEY `idx_permissions_feature` (`feature_id`),
  ADD KEY `idx_permissions_action` (`action_id`),
  ADD KEY `idx_permissions_route` (`route_path`);

--
-- Indexes for table `permission_actions`
--
ALTER TABLE `permission_actions`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `code` (`code`);

--
-- Indexes for table `permission_audit_logs`
--
ALTER TABLE `permission_audit_logs`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_permission_audit_actor` (`actor_user_id`),
  ADD KEY `fk_permission_audit_user_role` (`target_user_role_id`),
  ADD KEY `fk_permission_audit_permission` (`permission_id`),
  ADD KEY `idx_permission_audit_role` (`target_role_id`),
  ADD KEY `idx_permission_audit_user` (`target_user_id`),
  ADD KEY `idx_permission_audit_created_at` (`created_at`);

--
-- Indexes for table `permission_features`
--
ALTER TABLE `permission_features`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_permission_feature_module_code` (`module_id`,`code`),
  ADD KEY `idx_permission_features_route` (`route_path`),
  ADD KEY `idx_permission_features_location` (`ui_location`);

--
-- Indexes for table `permission_modules`
--
ALTER TABLE `permission_modules`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `code` (`code`);

--
-- Indexes for table `repayment_approval_history`
--
ALTER TABLE `repayment_approval_history`
  ADD PRIMARY KEY (`id`),
  ADD KEY `repayment_id` (`repayment_id`),
  ADD KEY `batch_id` (`batch_id`),
  ADD KEY `performed_by` (`performed_by`);

--
-- Indexes for table `repayment_batches`
--
ALTER TABLE `repayment_batches`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `batch_number` (`batch_number`),
  ADD KEY `created_by` (`created_by`);

--
-- Indexes for table `roles`
--
ALTER TABLE `roles`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`),
  ADD UNIQUE KEY `uk_roles_name` (`name`);

--
-- Indexes for table `role_permissions`
--
ALTER TABLE `role_permissions`
  ADD PRIMARY KEY (`role_id`,`permission_id`),
  ADD KEY `fk_role_permissions_permission` (`permission_id`),
  ADD KEY `fk_role_permissions_granted_by` (`granted_by`),
  ADD KEY `idx_role_permissions_allowed` (`is_allowed`);

--
-- Indexes for table `settings`
--
ALTER TABLE `settings`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `setting_key` (`setting_key`),
  ADD KEY `updated_by` (`updated_by`);

--
-- Indexes for table `sms_logs`
--
ALTER TABLE `sms_logs`
  ADD PRIMARY KEY (`id`),
  ADD KEY `sent_by` (`sent_by`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`),
  ADD UNIQUE KEY `uk_users_email` (`email`),
  ADD KEY `role_id` (`role_id`),
  ADD KEY `branch_id` (`branch_id`);

--
-- Indexes for table `user_permission_overrides`
--
ALTER TABLE `user_permission_overrides`
  ADD PRIMARY KEY (`user_id`,`permission_id`),
  ADD KEY `fk_user_permission_overrides_permission` (`permission_id`),
  ADD KEY `fk_user_permission_overrides_created_by` (`created_by`),
  ADD KEY `idx_user_permission_overrides_effect` (`effect`),
  ADD KEY `idx_user_permission_overrides_expires_at` (`expires_at`);

--
-- Indexes for table `user_roles`
--
ALTER TABLE `user_roles`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_user_role_branch` (`user_id`,`role_id`,`branch_id`),
  ADD KEY `fk_user_roles_branch` (`branch_id`),
  ADD KEY `fk_user_roles_assigned_by` (`assigned_by`),
  ADD KEY `idx_user_roles_user_active` (`user_id`,`is_active`),
  ADD KEY `idx_user_roles_role_active` (`role_id`,`is_active`),
  ADD KEY `idx_user_roles_scope` (`data_scope`),
  ADD KEY `idx_user_roles_expires_at` (`expires_at`);

--
-- Indexes for table `user_role_branch_access`
--
ALTER TABLE `user_role_branch_access`
  ADD PRIMARY KEY (`user_role_id`,`branch_id`),
  ADD KEY `idx_user_role_branch_access_branch` (`branch_id`);

--
-- Indexes for table `vendors`
--
ALTER TABLE `vendors`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_vendors_vendor_number` (`vendor_number`);

--
-- Indexes for table `vendor_files`
--
ALTER TABLE `vendor_files`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKgigc5ibx1fpchl53aktexmbtt` (`uploaded_by`),
  ADD KEY `FKsrjvfkd3eu16p9t4gca91pae0` (`vendor_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `account_groups`
--
ALTER TABLE `account_groups`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `account_types`
--
ALTER TABLE `account_types`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=31;

--
-- AUTO_INCREMENT for table `acquisition_types`
--
ALTER TABLE `acquisition_types`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `assets`
--
ALTER TABLE `assets`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `asset_attachments`
--
ALTER TABLE `asset_attachments`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `asset_book_values`
--
ALTER TABLE `asset_book_values`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `asset_categories`
--
ALTER TABLE `asset_categories`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `asset_conditions`
--
ALTER TABLE `asset_conditions`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `asset_depreciation_history`
--
ALTER TABLE `asset_depreciation_history`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `asset_depreciation_schedules`
--
ALTER TABLE `asset_depreciation_schedules`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `asset_disposals`
--
ALTER TABLE `asset_disposals`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `asset_disposal_types`
--
ALTER TABLE `asset_disposal_types`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `asset_maintenance`
--
ALTER TABLE `asset_maintenance`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `asset_statuses`
--
ALTER TABLE `asset_statuses`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `asset_subtypes`
--
ALTER TABLE `asset_subtypes`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `asset_transfers`
--
ALTER TABLE `asset_transfers`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `asset_types`
--
ALTER TABLE `asset_types`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `asset_verifications`
--
ALTER TABLE `asset_verifications`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `bank_accounts`
--
ALTER TABLE `bank_accounts`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `bank_reconciliations`
--
ALTER TABLE `bank_reconciliations`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `bank_transactions`
--
ALTER TABLE `bank_transactions`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `borrowers`
--
ALTER TABLE `borrowers`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `borrower_documents`
--
ALTER TABLE `borrower_documents`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `borrower_groups`
--
ALTER TABLE `borrower_groups`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `borrower_group_members`
--
ALTER TABLE `borrower_group_members`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `branches`
--
ALTER TABLE `branches`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `calendar_events`
--
ALTER TABLE `calendar_events`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `cash_flow_types`
--
ALTER TABLE `cash_flow_types`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `chart_of_accounts`
--
ALTER TABLE `chart_of_accounts`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=99;

--
-- AUTO_INCREMENT for table `collaterals`
--
ALTER TABLE `collaterals`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `collateral_documents`
--
ALTER TABLE `collateral_documents`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `collateral_images`
--
ALTER TABLE `collateral_images`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `collateral_statuses`
--
ALTER TABLE `collateral_statuses`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT for table `collateral_types`
--
ALTER TABLE `collateral_types`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT for table `collection_actions`
--
ALTER TABLE `collection_actions`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `collection_notes`
--
ALTER TABLE `collection_notes`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `depreciation_methods`
--
ALTER TABLE `depreciation_methods`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `disbursers`
--
ALTER TABLE `disbursers`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `document_types`
--
ALTER TABLE `document_types`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `email_logs`
--
ALTER TABLE `email_logs`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `employees`
--
ALTER TABLE `employees`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `expenses`
--
ALTER TABLE `expenses`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `expense_categories`
--
ALTER TABLE `expense_categories`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT for table `expense_files`
--
ALTER TABLE `expense_files`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `generated_loan_penalties`
--
ALTER TABLE `generated_loan_penalties`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `import_batches`
--
ALTER TABLE `import_batches`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `inter_bank_transfers`
--
ALTER TABLE `inter_bank_transfers`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `journal_entries`
--
ALTER TABLE `journal_entries`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `journal_entry_lines`
--
ALTER TABLE `journal_entry_lines`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `loans`
--
ALTER TABLE `loans`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `loan_approval_history`
--
ALTER TABLE `loan_approval_history`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `loan_collaterals`
--
ALTER TABLE `loan_collaterals`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `loan_collateral_leases`
--
ALTER TABLE `loan_collateral_leases`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `loan_disbursements`
--
ALTER TABLE `loan_disbursements`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `loan_fees`
--
ALTER TABLE `loan_fees`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `loan_files`
--
ALTER TABLE `loan_files`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `loan_file_audit_logs`
--
ALTER TABLE `loan_file_audit_logs`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `loan_file_folders`
--
ALTER TABLE `loan_file_folders`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `loan_guarantors`
--
ALTER TABLE `loan_guarantors`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `loan_officers`
--
ALTER TABLE `loan_officers`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `loan_penalty_settings`
--
ALTER TABLE `loan_penalty_settings`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `loan_products`
--
ALTER TABLE `loan_products`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `loan_product_penalty_settings`
--
ALTER TABLE `loan_product_penalty_settings`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `loan_repayments`
--
ALTER TABLE `loan_repayments`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `loan_repayment_schedules`
--
ALTER TABLE `loan_repayment_schedules`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=13;

--
-- AUTO_INCREMENT for table `number_sequences`
--
ALTER TABLE `number_sequences`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `payrolls`
--
ALTER TABLE `payrolls`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `payroll_items`
--
ALTER TABLE `payroll_items`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `permissions`
--
ALTER TABLE `permissions`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=153;

--
-- AUTO_INCREMENT for table `permission_actions`
--
ALTER TABLE `permission_actions`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=16;

--
-- AUTO_INCREMENT for table `permission_audit_logs`
--
ALTER TABLE `permission_audit_logs`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `permission_features`
--
ALTER TABLE `permission_features`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=64;

--
-- AUTO_INCREMENT for table `permission_modules`
--
ALTER TABLE `permission_modules`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=12;

--
-- AUTO_INCREMENT for table `repayment_approval_history`
--
ALTER TABLE `repayment_approval_history`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `repayment_batches`
--
ALTER TABLE `repayment_batches`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `roles`
--
ALTER TABLE `roles`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `settings`
--
ALTER TABLE `settings`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `sms_logs`
--
ALTER TABLE `sms_logs`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `user_roles`
--
ALTER TABLE `user_roles`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `vendors`
--
ALTER TABLE `vendors`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `vendor_files`
--
ALTER TABLE `vendor_files`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `account_types`
--
ALTER TABLE `account_types`
  ADD CONSTRAINT `account_types_ibfk_1` FOREIGN KEY (`group_id`) REFERENCES `account_groups` (`id`);

--
-- Constraints for table `assets`
--
ALTER TABLE `assets`
  ADD CONSTRAINT `FK3n8ypo75yk73lup41ba8sltn5` FOREIGN KEY (`branch_id`) REFERENCES `branches` (`id`),
  ADD CONSTRAINT `FKmxkdbqw5qai7o3kcwsllg1u1q` FOREIGN KEY (`vendor_id`) REFERENCES `vendors` (`id`),
  ADD CONSTRAINT `FKomivswycaxmal9hy9ou1xlj99` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `fk_assets_acquisition_journal` FOREIGN KEY (`acquisition_journal_entry_id`) REFERENCES `journal_entries` (`id`),
  ADD CONSTRAINT `fk_assets_acquisition_type` FOREIGN KEY (`acquisition_type_id`) REFERENCES `acquisition_types` (`id`),
  ADD CONSTRAINT `fk_assets_category` FOREIGN KEY (`asset_category_id`) REFERENCES `asset_categories` (`id`),
  ADD CONSTRAINT `fk_assets_condition` FOREIGN KEY (`asset_condition_id`) REFERENCES `asset_conditions` (`id`),
  ADD CONSTRAINT `fk_assets_depreciation_method` FOREIGN KEY (`depreciation_method_id`) REFERENCES `depreciation_methods` (`id`),
  ADD CONSTRAINT `fk_assets_offset_account` FOREIGN KEY (`offset_account_id`) REFERENCES `chart_of_accounts` (`id`),
  ADD CONSTRAINT `fk_assets_status` FOREIGN KEY (`asset_status_id`) REFERENCES `asset_statuses` (`id`);

--
-- Constraints for table `asset_attachments`
--
ALTER TABLE `asset_attachments`
  ADD CONSTRAINT `FKrup7l2y4k5nawf74ovmkwpy8h` FOREIGN KEY (`uploaded_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `fk_asset_attachment_asset` FOREIGN KEY (`asset_id`) REFERENCES `assets` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `asset_book_values`
--
ALTER TABLE `asset_book_values`
  ADD CONSTRAINT `FKq1c4jd68qvksrp688eiqaq7la` FOREIGN KEY (`asset_id`) REFERENCES `assets` (`id`);

--
-- Constraints for table `asset_categories`
--
ALTER TABLE `asset_categories`
  ADD CONSTRAINT `fk_asset_category_accumulated_depreciation` FOREIGN KEY (`accumulated_depreciation_account_id`) REFERENCES `chart_of_accounts` (`id`),
  ADD CONSTRAINT `fk_asset_category_asset_account` FOREIGN KEY (`asset_account_id`) REFERENCES `chart_of_accounts` (`id`),
  ADD CONSTRAINT `fk_asset_category_depreciation_expense` FOREIGN KEY (`depreciation_expense_account_id`) REFERENCES `chart_of_accounts` (`id`),
  ADD CONSTRAINT `fk_asset_category_depreciation_method` FOREIGN KEY (`depreciation_method_id`) REFERENCES `depreciation_methods` (`id`),
  ADD CONSTRAINT `fk_asset_category_disposal_gain_loss` FOREIGN KEY (`disposal_gain_loss_account_id`) REFERENCES `chart_of_accounts` (`id`);

--
-- Constraints for table `asset_depreciation_history`
--
ALTER TABLE `asset_depreciation_history`
  ADD CONSTRAINT `fk_dep_history_asset` FOREIGN KEY (`asset_id`) REFERENCES `assets` (`id`),
  ADD CONSTRAINT `fk_dep_history_journal` FOREIGN KEY (`journal_entry_id`) REFERENCES `journal_entries` (`id`),
  ADD CONSTRAINT `fk_dep_history_schedule` FOREIGN KEY (`depreciation_schedule_id`) REFERENCES `asset_depreciation_schedules` (`id`);

--
-- Constraints for table `asset_depreciation_schedules`
--
ALTER TABLE `asset_depreciation_schedules`
  ADD CONSTRAINT `fk_dep_schedule_asset` FOREIGN KEY (`asset_id`) REFERENCES `assets` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `fk_dep_schedule_journal` FOREIGN KEY (`journal_entry_id`) REFERENCES `journal_entries` (`id`);

--
-- Constraints for table `asset_disposals`
--
ALTER TABLE `asset_disposals`
  ADD CONSTRAINT `FKp1kxpwt4jd3xac2vkqcui0yaq` FOREIGN KEY (`destination_account_id`) REFERENCES `chart_of_accounts` (`id`),
  ADD CONSTRAINT `fk_asset_disposal_asset` FOREIGN KEY (`asset_id`) REFERENCES `assets` (`id`),
  ADD CONSTRAINT `fk_asset_disposal_journal` FOREIGN KEY (`journal_entry_id`) REFERENCES `journal_entries` (`id`),
  ADD CONSTRAINT `fk_asset_disposal_proceeds_account` FOREIGN KEY (`proceeds_account_id`) REFERENCES `chart_of_accounts` (`id`),
  ADD CONSTRAINT `fk_asset_disposal_type` FOREIGN KEY (`disposal_type_id`) REFERENCES `asset_disposal_types` (`id`);

--
-- Constraints for table `asset_maintenance`
--
ALTER TABLE `asset_maintenance`
  ADD CONSTRAINT `FK8lt280q9ldafevop8uibal9oh` FOREIGN KEY (`asset_id`) REFERENCES `assets` (`id`),
  ADD CONSTRAINT `FKipru4yhw8wtomuw6mqv2mbdja` FOREIGN KEY (`vendor_id`) REFERENCES `vendors` (`id`);

--
-- Constraints for table `asset_subtypes`
--
ALTER TABLE `asset_subtypes`
  ADD CONSTRAINT `FK4vwe33hait834bflvxcei5olg` FOREIGN KEY (`asset_type_id`) REFERENCES `asset_types` (`id`);

--
-- Constraints for table `asset_transfers`
--
ALTER TABLE `asset_transfers`
  ADD CONSTRAINT `FK64b9153vxf9fb608kt8d9rvwh` FOREIGN KEY (`from_branch_id`) REFERENCES `branches` (`id`),
  ADD CONSTRAINT `FKdwv2g7tatmkpsotvlgqa5yi1y` FOREIGN KEY (`asset_id`) REFERENCES `assets` (`id`),
  ADD CONSTRAINT `FKe9jk6reebbjqxfssq8c6n8yl7` FOREIGN KEY (`to_branch_id`) REFERENCES `branches` (`id`),
  ADD CONSTRAINT `FKlujryr79y1xdkxupcds50wh20` FOREIGN KEY (`transferred_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `asset_verifications`
--
ALTER TABLE `asset_verifications`
  ADD CONSTRAINT `FK66d2ev6di866k2aoecu226ake` FOREIGN KEY (`asset_id`) REFERENCES `assets` (`id`),
  ADD CONSTRAINT `FK8oh4dvd8t1mdxgjvide14n61b` FOREIGN KEY (`verified_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `FKi73dovgt5yw0ywuye38gndto2` FOREIGN KEY (`asset_condition_id`) REFERENCES `asset_conditions` (`id`);

--
-- Constraints for table `bank_accounts`
--
ALTER TABLE `bank_accounts`
  ADD CONSTRAINT `fk_bank_account_chart_account` FOREIGN KEY (`chart_account_id`) REFERENCES `chart_of_accounts` (`id`);

--
-- Constraints for table `bank_reconciliations`
--
ALTER TABLE `bank_reconciliations`
  ADD CONSTRAINT `bank_reconciliations_ibfk_1` FOREIGN KEY (`bank_account_id`) REFERENCES `bank_accounts` (`id`),
  ADD CONSTRAINT `bank_reconciliations_ibfk_2` FOREIGN KEY (`reconciled_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `bank_transactions`
--
ALTER TABLE `bank_transactions`
  ADD CONSTRAINT `bank_transactions_ibfk_1` FOREIGN KEY (`bank_account_id`) REFERENCES `bank_accounts` (`id`),
  ADD CONSTRAINT `bank_transactions_ibfk_2` FOREIGN KEY (`journal_entry_id`) REFERENCES `journal_entries` (`id`),
  ADD CONSTRAINT `bank_transactions_ibfk_3` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `borrowers`
--
ALTER TABLE `borrowers`
  ADD CONSTRAINT `FKafeg3v8uo1mik3trrbw5f4u5n` FOREIGN KEY (`assigned_loan_officer_id`) REFERENCES `loan_officers` (`id`),
  ADD CONSTRAINT `fk_borrowers_assigned_officer` FOREIGN KEY (`assigned_officer`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `fk_borrowers_branch` FOREIGN KEY (`branch_id`) REFERENCES `branches` (`id`),
  ADD CONSTRAINT `fk_borrowers_created_by` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `borrower_documents`
--
ALTER TABLE `borrower_documents`
  ADD CONSTRAINT `fk_borrower_documents_borrower` FOREIGN KEY (`borrower_id`) REFERENCES `borrowers` (`id`),
  ADD CONSTRAINT `fk_borrower_documents_document_type` FOREIGN KEY (`document_type_id`) REFERENCES `document_types` (`id`),
  ADD CONSTRAINT `fk_borrower_documents_uploaded_by` FOREIGN KEY (`uploaded_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `borrower_groups`
--
ALTER TABLE `borrower_groups`
  ADD CONSTRAINT `borrower_groups_ibfk_1` FOREIGN KEY (`branch_id`) REFERENCES `branches` (`id`),
  ADD CONSTRAINT `borrower_groups_ibfk_2` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `borrower_group_members`
--
ALTER TABLE `borrower_group_members`
  ADD CONSTRAINT `borrower_group_members_ibfk_1` FOREIGN KEY (`borrower_group_id`) REFERENCES `borrower_groups` (`id`),
  ADD CONSTRAINT `borrower_group_members_ibfk_2` FOREIGN KEY (`borrower_id`) REFERENCES `borrowers` (`id`);

--
-- Constraints for table `calendar_events`
--
ALTER TABLE `calendar_events`
  ADD CONSTRAINT `calendar_events_ibfk_1` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`id`),
  ADD CONSTRAINT `calendar_events_ibfk_2` FOREIGN KEY (`borrower_id`) REFERENCES `borrowers` (`id`),
  ADD CONSTRAINT `calendar_events_ibfk_3` FOREIGN KEY (`assigned_to`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `calendar_events_ibfk_4` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `chart_of_accounts`
--
ALTER TABLE `chart_of_accounts`
  ADD CONSTRAINT `chart_of_accounts_ibfk_1` FOREIGN KEY (`account_type`) REFERENCES `account_types` (`id`),
  ADD CONSTRAINT `chart_of_accounts_ibfk_2` FOREIGN KEY (`account_group_id`) REFERENCES `account_groups` (`id`),
  ADD CONSTRAINT `chart_of_accounts_ibfk_3` FOREIGN KEY (`parent_id`) REFERENCES `chart_of_accounts` (`id`),
  ADD CONSTRAINT `chart_of_accounts_ibfk_4` FOREIGN KEY (`cash_flow_type_id`) REFERENCES `cash_flow_types` (`id`);

--
-- Constraints for table `collaterals`
--
ALTER TABLE `collaterals`
  ADD CONSTRAINT `FKj471sj1jbggl5hc7kgn357ux8` FOREIGN KEY (`collateral_type_id`) REFERENCES `collateral_types` (`id`),
  ADD CONSTRAINT `FKjxpa766thc0dkj99djqa0r17m` FOREIGN KEY (`status_id`) REFERENCES `collateral_statuses` (`id`),
  ADD CONSTRAINT `FKmalti37724m65f04u07c0nn9h` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`id`);

--
-- Constraints for table `collateral_documents`
--
ALTER TABLE `collateral_documents`
  ADD CONSTRAINT `FKsn0x00blfklv2vdlewjrtobqn` FOREIGN KEY (`collateral_id`) REFERENCES `collaterals` (`id`),
  ADD CONSTRAINT `collateral_documents_ibfk_3` FOREIGN KEY (`uploaded_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `fk_collateral_documents_collateral` FOREIGN KEY (`collateral_id`) REFERENCES `collaterals` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `collateral_images`
--
ALTER TABLE `collateral_images`
  ADD CONSTRAINT `fk_collateral_images_collateral` FOREIGN KEY (`collateral_id`) REFERENCES `collaterals` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `collection_actions`
--
ALTER TABLE `collection_actions`
  ADD CONSTRAINT `collection_actions_ibfk_1` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`id`),
  ADD CONSTRAINT `collection_actions_ibfk_2` FOREIGN KEY (`performed_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `collection_notes`
--
ALTER TABLE `collection_notes`
  ADD CONSTRAINT `collection_notes_ibfk_1` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`id`),
  ADD CONSTRAINT `collection_notes_ibfk_2` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `email_logs`
--
ALTER TABLE `email_logs`
  ADD CONSTRAINT `email_logs_ibfk_1` FOREIGN KEY (`sent_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `employees`
--
ALTER TABLE `employees`
  ADD CONSTRAINT `employees_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `employees_ibfk_2` FOREIGN KEY (`branch_id`) REFERENCES `branches` (`id`);

--
-- Constraints for table `expenses`
--
ALTER TABLE `expenses`
  ADD CONSTRAINT `FK3bxuel18l0ajrn465dtmbul6n` FOREIGN KEY (`vendor_id`) REFERENCES `vendors` (`id`),
  ADD CONSTRAINT `FKbaxwc768vgu6do6ddph98ida1` FOREIGN KEY (`cash_account_id`) REFERENCES `chart_of_accounts` (`id`),
  ADD CONSTRAINT `FKg7aulw52en8nct0mjq8uut03q` FOREIGN KEY (`category_id`) REFERENCES `expense_categories` (`id`),
  ADD CONSTRAINT `FKko0thccfpwh1bj150j3d4kq7m` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `FKnacoj5xp6dlr2okcjcuhl55a0` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`id`),
  ADD CONSTRAINT `FKsklbd5m6ec9majddc5ni7lyyy` FOREIGN KEY (`branch_id`) REFERENCES `branches` (`id`);

--
-- Constraints for table `expense_categories`
--
ALTER TABLE `expense_categories`
  ADD CONSTRAINT `FKmo97899hlvcduoab37db2k1om` FOREIGN KEY (`expense_account_id`) REFERENCES `chart_of_accounts` (`id`);

--
-- Constraints for table `expense_files`
--
ALTER TABLE `expense_files`
  ADD CONSTRAINT `FKcikl54q5rkk9cnwd78ce7i9qk` FOREIGN KEY (`uploaded_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `FKod4xb9f15ivqmu6ol1lpuuc9w` FOREIGN KEY (`expense_id`) REFERENCES `expenses` (`id`);

--
-- Constraints for table `generated_loan_penalties`
--
ALTER TABLE `generated_loan_penalties`
  ADD CONSTRAINT `fk_generated_penalty_created_by` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `fk_generated_penalty_loan` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`id`),
  ADD CONSTRAINT `fk_generated_penalty_schedule` FOREIGN KEY (`repayment_schedule_id`) REFERENCES `loan_repayment_schedules` (`id`);

--
-- Constraints for table `import_batches`
--
ALTER TABLE `import_batches`
  ADD CONSTRAINT `import_batches_ibfk_1` FOREIGN KEY (`uploaded_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `inter_bank_transfers`
--
ALTER TABLE `inter_bank_transfers`
  ADD CONSTRAINT `inter_bank_transfers_ibfk_1` FOREIGN KEY (`from_bank_account_id`) REFERENCES `bank_accounts` (`id`),
  ADD CONSTRAINT `inter_bank_transfers_ibfk_2` FOREIGN KEY (`to_bank_account_id`) REFERENCES `bank_accounts` (`id`),
  ADD CONSTRAINT `inter_bank_transfers_ibfk_3` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `journal_entries`
--
ALTER TABLE `journal_entries`
  ADD CONSTRAINT `journal_entries_ibfk_1` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `journal_entry_lines`
--
ALTER TABLE `journal_entry_lines`
  ADD CONSTRAINT `journal_entry_lines_ibfk_1` FOREIGN KEY (`journal_entry_id`) REFERENCES `journal_entries` (`id`),
  ADD CONSTRAINT `journal_entry_lines_ibfk_2` FOREIGN KEY (`account_id`) REFERENCES `chart_of_accounts` (`id`);

--
-- Constraints for table `loans`
--
ALTER TABLE `loans`
  ADD CONSTRAINT `FK3lsy3k07nxu8de632keopkgcq` FOREIGN KEY (`disbursed_by`) REFERENCES `disbursers` (`id`),
  ADD CONSTRAINT `FK82r0b66c9ji4ugq8ml6ifsrp8` FOREIGN KEY (`loan_officer_id`) REFERENCES `loan_officers` (`id`),
  ADD CONSTRAINT `loans_ibfk_1` FOREIGN KEY (`branch_id`) REFERENCES `branches` (`id`),
  ADD CONSTRAINT `loans_ibfk_2` FOREIGN KEY (`borrower_id`) REFERENCES `borrowers` (`id`),
  ADD CONSTRAINT `loans_ibfk_3` FOREIGN KEY (`loan_product_id`) REFERENCES `loan_products` (`id`),
  ADD CONSTRAINT `loans_ibfk_4` FOREIGN KEY (`loan_officer_id`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `loans_ibfk_5` FOREIGN KEY (`approved_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `loans_ibfk_6` FOREIGN KEY (`disbursed_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `loans_ibfk_7` FOREIGN KEY (`submitted_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `loans_ibfk_8` FOREIGN KEY (`returned_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `loan_approval_history`
--
ALTER TABLE `loan_approval_history`
  ADD CONSTRAINT `loan_approval_history_ibfk_1` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`id`),
  ADD CONSTRAINT `loan_approval_history_ibfk_2` FOREIGN KEY (`performed_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `loan_collaterals`
--
ALTER TABLE `loan_collaterals`
  ADD CONSTRAINT `loan_collaterals_ibfk_1` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`id`);

--
-- Constraints for table `loan_collateral_leases`
--
ALTER TABLE `loan_collateral_leases`
  ADD CONSTRAINT `FKqy5sjo6cp0ytxbxqnu1cb11i2` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`id`);

--
-- Constraints for table `loan_disbursements`
--
ALTER TABLE `loan_disbursements`
  ADD CONSTRAINT `FK8uq6fo3fdib7yavaibmi3ftkg` FOREIGN KEY (`source_account_id`) REFERENCES `chart_of_accounts` (`id`),
  ADD CONSTRAINT `loan_disbursements_ibfk_1` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`id`),
  ADD CONSTRAINT `loan_disbursements_ibfk_2` FOREIGN KEY (`disbursed_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `loan_fees`
--
ALTER TABLE `loan_fees`
  ADD CONSTRAINT `loan_fees_ibfk_1` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`id`);

--
-- Constraints for table `loan_files`
--
ALTER TABLE `loan_files`
  ADD CONSTRAINT `FKkp3j7yx9hi4tixblacj48dwob` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`id`),
  ADD CONSTRAINT `FKrbvxqiymi0bis8c866pyckqhm` FOREIGN KEY (`folder_id`) REFERENCES `loan_file_folders` (`id`);

--
-- Constraints for table `loan_file_audit_logs`
--
ALTER TABLE `loan_file_audit_logs`
  ADD CONSTRAINT `FK8hvw3otlry614c6ey2eg6gcu4` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`id`);

--
-- Constraints for table `loan_file_folders`
--
ALTER TABLE `loan_file_folders`
  ADD CONSTRAINT `FK9gptteltg9407yiurotc4u1ke` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`id`),
  ADD CONSTRAINT `FKdd09whbxpwkwsd20vc1qi4scd` FOREIGN KEY (`parent_folder_id`) REFERENCES `loan_file_folders` (`id`);

--
-- Constraints for table `loan_guarantors`
--
ALTER TABLE `loan_guarantors`
  ADD CONSTRAINT `loan_guarantors_ibfk_1` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`id`);

--
-- Constraints for table `loan_officers`
--
ALTER TABLE `loan_officers`
  ADD CONSTRAINT `FKg2j3bcnkccqgsa5bbpt8bfu7l` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `FKie5sra5uxdy96evogvb5fca1y` FOREIGN KEY (`branch_id`) REFERENCES `branches` (`id`);

--
-- Constraints for table `loan_penalty_settings`
--
ALTER TABLE `loan_penalty_settings`
  ADD CONSTRAINT `fk_loan_penalty_settings_created_by` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `fk_loan_penalty_settings_income_account` FOREIGN KEY (`income_account_id`) REFERENCES `chart_of_accounts` (`id`),
  ADD CONSTRAINT `fk_loan_penalty_settings_loan` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`id`),
  ADD CONSTRAINT `fk_loan_penalty_settings_updated_by` FOREIGN KEY (`updated_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `loan_products`
--
ALTER TABLE `loan_products`
  ADD CONSTRAINT `fk_loan_products_created_by` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `fk_loan_products_updated_by` FOREIGN KEY (`updated_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `loan_product_penalty_settings`
--
ALTER TABLE `loan_product_penalty_settings`
  ADD CONSTRAINT `fk_product_penalty_created_by` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `fk_product_penalty_income_account` FOREIGN KEY (`income_account_id`) REFERENCES `chart_of_accounts` (`id`),
  ADD CONSTRAINT `fk_product_penalty_product` FOREIGN KEY (`loan_product_id`) REFERENCES `loan_products` (`id`),
  ADD CONSTRAINT `fk_product_penalty_updated_by` FOREIGN KEY (`updated_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `loan_repayments`
--
ALTER TABLE `loan_repayments`
  ADD CONSTRAINT `fk_loan_repayments_accounting_journal` FOREIGN KEY (`accounting_journal_id`) REFERENCES `journal_entries` (`id`),
  ADD CONSTRAINT `fk_loan_repayments_received_account` FOREIGN KEY (`received_account_id`) REFERENCES `chart_of_accounts` (`id`),
  ADD CONSTRAINT `fk_repayments_batch` FOREIGN KEY (`batch_id`) REFERENCES `repayment_batches` (`id`),
  ADD CONSTRAINT `loan_repayments_ibfk_1` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`id`),
  ADD CONSTRAINT `loan_repayments_ibfk_2` FOREIGN KEY (`schedule_id`) REFERENCES `loan_repayment_schedules` (`id`),
  ADD CONSTRAINT `loan_repayments_ibfk_3` FOREIGN KEY (`received_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `loan_repayment_schedules`
--
ALTER TABLE `loan_repayment_schedules`
  ADD CONSTRAINT `loan_repayment_schedules_ibfk_1` FOREIGN KEY (`loan_id`) REFERENCES `loans` (`id`);

--
-- Constraints for table `number_sequences`
--
ALTER TABLE `number_sequences`
  ADD CONSTRAINT `FK4xnkk222vthw5sp8ysbhgtrvi` FOREIGN KEY (`branch_id`) REFERENCES `branches` (`id`);

--
-- Constraints for table `payrolls`
--
ALTER TABLE `payrolls`
  ADD CONSTRAINT `payrolls_ibfk_1` FOREIGN KEY (`employee_id`) REFERENCES `employees` (`id`),
  ADD CONSTRAINT `payrolls_ibfk_2` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `payrolls_ibfk_3` FOREIGN KEY (`approved_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `payrolls_ibfk_4` FOREIGN KEY (`paid_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `payroll_items`
--
ALTER TABLE `payroll_items`
  ADD CONSTRAINT `payroll_items_ibfk_1` FOREIGN KEY (`payroll_id`) REFERENCES `payrolls` (`id`);

--
-- Constraints for table `permissions`
--
ALTER TABLE `permissions`
  ADD CONSTRAINT `fk_permissions_action` FOREIGN KEY (`action_id`) REFERENCES `permission_actions` (`id`),
  ADD CONSTRAINT `fk_permissions_feature` FOREIGN KEY (`feature_id`) REFERENCES `permission_features` (`id`);

--
-- Constraints for table `permission_audit_logs`
--
ALTER TABLE `permission_audit_logs`
  ADD CONSTRAINT `fk_permission_audit_actor` FOREIGN KEY (`actor_user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL,
  ADD CONSTRAINT `fk_permission_audit_permission` FOREIGN KEY (`permission_id`) REFERENCES `permissions` (`id`) ON DELETE SET NULL,
  ADD CONSTRAINT `fk_permission_audit_role` FOREIGN KEY (`target_role_id`) REFERENCES `roles` (`id`) ON DELETE SET NULL,
  ADD CONSTRAINT `fk_permission_audit_user` FOREIGN KEY (`target_user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL,
  ADD CONSTRAINT `fk_permission_audit_user_role` FOREIGN KEY (`target_user_role_id`) REFERENCES `user_roles` (`id`) ON DELETE SET NULL;

--
-- Constraints for table `permission_features`
--
ALTER TABLE `permission_features`
  ADD CONSTRAINT `fk_permission_features_module` FOREIGN KEY (`module_id`) REFERENCES `permission_modules` (`id`);

--
-- Constraints for table `repayment_approval_history`
--
ALTER TABLE `repayment_approval_history`
  ADD CONSTRAINT `repayment_approval_history_ibfk_1` FOREIGN KEY (`repayment_id`) REFERENCES `loan_repayments` (`id`),
  ADD CONSTRAINT `repayment_approval_history_ibfk_2` FOREIGN KEY (`batch_id`) REFERENCES `repayment_batches` (`id`),
  ADD CONSTRAINT `repayment_approval_history_ibfk_3` FOREIGN KEY (`performed_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `repayment_batches`
--
ALTER TABLE `repayment_batches`
  ADD CONSTRAINT `repayment_batches_ibfk_1` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `role_permissions`
--
ALTER TABLE `role_permissions`
  ADD CONSTRAINT `fk_role_permissions_granted_by` FOREIGN KEY (`granted_by`) REFERENCES `users` (`id`) ON DELETE SET NULL,
  ADD CONSTRAINT `fk_role_permissions_permission` FOREIGN KEY (`permission_id`) REFERENCES `permissions` (`id`),
  ADD CONSTRAINT `fk_role_permissions_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`);

--
-- Constraints for table `settings`
--
ALTER TABLE `settings`
  ADD CONSTRAINT `settings_ibfk_1` FOREIGN KEY (`updated_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `sms_logs`
--
ALTER TABLE `sms_logs`
  ADD CONSTRAINT `sms_logs_ibfk_1` FOREIGN KEY (`sent_by`) REFERENCES `users` (`id`);

--
-- Constraints for table `users`
--
ALTER TABLE `users`
  ADD CONSTRAINT `users_ibfk_1` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`),
  ADD CONSTRAINT `users_ibfk_2` FOREIGN KEY (`branch_id`) REFERENCES `branches` (`id`);

--
-- Constraints for table `user_permission_overrides`
--
ALTER TABLE `user_permission_overrides`
  ADD CONSTRAINT `fk_user_permission_overrides_created_by` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`) ON DELETE SET NULL,
  ADD CONSTRAINT `fk_user_permission_overrides_permission` FOREIGN KEY (`permission_id`) REFERENCES `permissions` (`id`),
  ADD CONSTRAINT `fk_user_permission_overrides_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `user_roles`
--
ALTER TABLE `user_roles`
  ADD CONSTRAINT `fk_user_roles_assigned_by` FOREIGN KEY (`assigned_by`) REFERENCES `users` (`id`) ON DELETE SET NULL,
  ADD CONSTRAINT `fk_user_roles_branch` FOREIGN KEY (`branch_id`) REFERENCES `branches` (`id`) ON DELETE SET NULL,
  ADD CONSTRAINT `fk_user_roles_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`),
  ADD CONSTRAINT `fk_user_roles_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `user_role_branch_access`
--
ALTER TABLE `user_role_branch_access`
  ADD CONSTRAINT `fk_user_role_branch_access_branch` FOREIGN KEY (`branch_id`) REFERENCES `branches` (`id`),
  ADD CONSTRAINT `fk_user_role_branch_access_user_role` FOREIGN KEY (`user_role_id`) REFERENCES `user_roles` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `vendor_files`
--
ALTER TABLE `vendor_files`
  ADD CONSTRAINT `FKgigc5ibx1fpchl53aktexmbtt` FOREIGN KEY (`uploaded_by`) REFERENCES `users` (`id`),
  ADD CONSTRAINT `FKsrjvfkd3eu16p9t4gca91pae0` FOREIGN KEY (`vendor_id`) REFERENCES `vendors` (`id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
