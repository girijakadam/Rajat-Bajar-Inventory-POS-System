-- Create Database if not exists
CREATE DATABASE IF NOT EXISTS rajat_bajar;
USE rajat_bajar;

-- Drop Tables if they exist in reverse dependency order
DROP TABLE IF EXISTS sale_items;
DROP TABLE IF EXISTS sales;
DROP TABLE IF EXISTS audit_logs;
DROP TABLE IF EXISTS inventory_logs;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS suppliers;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS system_settings;
DROP TABLE IF EXISTS admins;

-- 1. Admins / Accounts Table (Supports SUPER_ADMIN and CASHIER)
CREATE TABLE admins (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(20) UNIQUE,
    role VARCHAR(20) NOT NULL DEFAULT 'CASHIER', -- SUPER_ADMIN, CASHIER
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, INACTIVE
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NULL
) ENGINE=InnoDB;

-- 2. Categories Table
CREATE TABLE categories (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) UNIQUE NOT NULL,
    description TEXT
) ENGINE=InnoDB;

-- 3. Suppliers Table
CREATE TABLE suppliers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    contact_person VARCHAR(100),
    phone VARCHAR(20),
    email VARCHAR(100),
    address TEXT
) ENGINE=InnoDB;

-- 4. Customers Table
CREATE TABLE customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    mobile VARCHAR(20) UNIQUE,
    email VARCHAR(100),
    user_id INT NULL,
    FOREIGN KEY (user_id) REFERENCES admins(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 5. Products Table
CREATE TABLE products (
    id INT AUTO_INCREMENT PRIMARY KEY,
    barcode VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(150) NOT NULL,
    category_id INT,
    brand VARCHAR(100),
    purchase_price DECIMAL(10,2) NOT NULL,
    selling_price DECIMAL(10,2) NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    expiry_date DATE,
    supplier_id INT,
    description TEXT,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL,
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 6. Inventory Logs Table
CREATE TABLE inventory_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL,
    quantity_changed INT NOT NULL,
    type ENUM('STOCK_IN', 'STOCK_OUT', 'SALE', 'ADJUSTMENT') NOT NULL,
    remarks TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 7. Audit Logs Table
CREATE TABLE audit_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    admin_id INT,
    action_type VARCHAR(50) NOT NULL, -- UPDATE, DELETE, INSERT, LOGIN, STATUS_CHANGE, etc.
    target_table VARCHAR(50) NOT NULL,
    record_id INT NOT NULL,
    details TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (admin_id) REFERENCES admins(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 8. Sales Table
CREATE TABLE sales (
    id INT AUTO_INCREMENT PRIMARY KEY,
    invoice_number VARCHAR(50) UNIQUE NOT NULL,
    sale_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    discount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    gst DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(10,2) NOT NULL,
    payment_mode VARCHAR(50) NOT NULL,
    customer_id INT,
    cashier_id INT,
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE SET NULL,
    FOREIGN KEY (cashier_id) REFERENCES admins(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 9. Sale Items Table
CREATE TABLE sale_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sale_id INT NOT NULL,
    product_id INT,
    quantity INT NOT NULL,
    selling_price DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (sale_id) REFERENCES sales(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- 10. System Settings Table
CREATE TABLE system_settings (
    setting_key VARCHAR(100) PRIMARY KEY,
    setting_value TEXT,
    setting_group VARCHAR(50) NOT NULL DEFAULT 'GENERAL',
    description VARCHAR(255),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    updated_by INT,
    FOREIGN KEY (updated_by) REFERENCES admins(id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- ==========================================
-- INSERT SAMPLE DATA
-- ==========================================

-- Default Staff & Demo Accounts (Hashed using BCrypt)
-- Super Admin: demo.admin@rajatbajar.com / DemoAdmin@123
-- Cashier: demo.cashier@rajatbajar.com / DemoCashier@123
INSERT INTO admins (username, password_hash, full_name, email, phone, role, status) VALUES
('admin', '$2a$10$AndRLCZE.I7aeCQPVRurGuSi.RQ9IpPrD3iioFAyyaM8UTzJ3y6WS', 'System Administrator', 'admin@rajatbajar.com', '9876543200', 'SUPER_ADMIN', 'ACTIVE'),
('demo_admin', '$2a$10$UNbMQR8uCYSCNjo1OJFBaeP6Y2gRY58lzZXNLPUaMC93yru/T3gKu', 'Demo Super Admin', 'demo.admin@rajatbajar.com', '9800000001', 'SUPER_ADMIN', 'ACTIVE'),
('demo_cashier', '$2a$10$d3Q5f4vwreJk8GsJhXB0U.26s7m3YxrKLtuhPfBiY8DVRDDfvedpO', 'Demo Cashier Staff', 'demo.cashier@rajatbajar.com', '9800000002', 'CASHIER', 'ACTIVE'),
('cashier1', '$2a$10$AndRLCZE.I7aeCQPVRurGuSi.RQ9IpPrD3iioFAyyaM8UTzJ3y6WS', 'Ramesh Cashier', 'cashier1@rajatbajar.com', '9876543209', 'CASHIER', 'ACTIVE');

-- Default System Settings
INSERT INTO system_settings (setting_key, setting_value, setting_group, description) VALUES
('store_name', 'Rajat Bajar Supermarket', 'GENERAL', 'Official Supermarket Business Name'),
('store_address', 'Main Road, Market Yard, Central Plaza', 'GENERAL', 'Store Physical Address for Invoices'),
('store_phone', '9876543210', 'GENERAL', 'Store Contact Phone Number'),
('store_email', 'contact@rajatbajar.com', 'GENERAL', 'Store Support Email Address'),
('store_gst_number', '27AABCR1234F1Z5', 'FINANCIAL', 'Store GSTIN Number for Invoices'),
('default_gst_rate', '18.0', 'FINANCIAL', 'Default GST tax rate percentage'),
('currency_symbol', '₹', 'FINANCIAL', 'Store currency symbol'),
('allow_customer_registration', 'true', 'SECURITY', 'Allow public customer account self-registration'),
('session_timeout_minutes', '30', 'SECURITY', 'User session inactivity timeout in minutes'),
('password_min_length', '6', 'SECURITY', 'Minimum password length required');

-- 10 Categories
INSERT INTO categories (name, description) VALUES
('Grocery', 'Grains, oils, sugar, flour, and spices'),
('Beverages', 'Soft drinks, juices, tea, coffee, and water'),
('Dairy & Bakery', 'Milk, butter, cheese, bread, and eggs'),
('Snacks', 'Chips, cookies, chocolates, and namkeen'),
('Personal Care', 'Shampoo, soap, toothpaste, and creams'),
('Household', 'Detergents, cleaners, garbage bags, and utilities'),
('Baby Care', 'Diapers, baby food, baby soap, and wipes'),
('Pet Care', 'Dog food, cat food, and pet accessories'),
('Electronics & Home', 'Batteries, light bulbs, extension cords, and kitchen utilities'),
('Stationery & General', 'Pens, notebooks, adhesive tape, and general items');

-- 10 Suppliers
INSERT INTO suppliers (name, contact_person, phone, email, address) VALUES
('Pristine Foods Ltd', 'Rajesh Kumar', '9876543210', 'rajesh@pristine.com', '12, Industrial Area, Sector 5, Delhi'),
('Apex Beverages Co', 'Sanjay Dutt', '9812345678', 'sanjay@apexbev.com', 'Plot 45, Phase III, Okhla, Delhi'),
('Dairy Fresh Farms', 'Anita Sharma', '9911223344', 'anita@dairyfresh.com', 'Village Khera, near NH-24, Ghaziabad'),
('Snack Delight Distributors', 'Vikas Gupta', '9845612300', 'vikas@snackdelight.com', '45/B, GIDC Industrial Estate, Ahmedabad'),
('Hygienic Care Brands', 'Meera Nair', '9711882233', 'meera@hygieniccare.com', 'Block C, Whitefield, Bangalore'),
('Clean & Bright Utilities', 'Amit Patel', '9611224455', 'amit@cleanbright.com', 'Pimpri Industrial Area, Pune'),
('Tiny Tots Essentials', 'Neha Kapoor', '9511667788', 'neha@tinytots.com', 'Sector 18, Noida, Uttar Pradesh'),
('Pet Palace Wholesalers', 'Rahul Verma', '9411998877', 'rahul@petpalace.com', 'Lajpat Nagar II, New Delhi'),
('Volt & Ray Electronics', 'Karan Johar', '9311445566', 'karan@voltray.com', 'Chandni Chowk, Delhi'),
('Apex Stationery House', 'Sunil Mehta', '9211002233', 'sunil@apexstationery.com', 'Sadar Bazar, Delhi');

-- Sample Customers
INSERT INTO customers (name, mobile, email) VALUES
('Rohan Malhotra', '9876543201', 'rohan@example.com'),
('Priya Singh', '9876543202', 'priya@example.com'),
('Vikram Rathore', '9876543203', 'vikram@example.com'),
('Anjali Gupta', '9876543204', 'anjali@example.com'),
('Siddharth Sen', '9876543205', 'siddharth@example.com');

-- 100 Products
INSERT INTO products (barcode, name, category_id, brand, purchase_price, selling_price, quantity, expiry_date, supplier_id, description) VALUES
-- Category 1: Grocery (1-12)
('8901001', 'Basmati Rice Premium 5kg', 1, 'Daawat', 450.00, 520.00, 50, '2027-12-31', 1, 'Long grain premium basmati rice'),
('8901002', 'Refined Sunflower Oil 1L', 1, 'Fortune', 110.00, 135.00, 120, '2027-06-30', 1, 'Healthy cooking oil'),
('8901003', 'Tata Salt 1kg', 1, 'Tata', 20.00, 25.00, 200, '2028-12-31', 1, 'Iodized table salt'),
('8901004', 'Sugar White 1kg', 1, 'Local', 40.00, 48.00, 150, '2028-01-01', 1, 'Refined sugar granules'),
('8901005', 'Wheat Flour (Atta) 10kg', 1, 'Aashirvaad', 380.00, 440.00, 80, '2027-02-15', 1, 'Shudh chakki atta'),
('8901006', 'Toor Dal 1kg', 1, 'Organic Tatva', 140.00, 170.00, 60, '2027-08-30', 1, 'Pigeon peas polished'),
('8901007', 'Red Chilli Powder 200g', 1, 'Catch', 45.00, 55.00, 45, '2027-10-30', 1, 'Spicy red pepper powder'),
('8901008', 'Turmeric Powder 200g', 1, 'Catch', 35.00, 42.00, 50, '2027-10-30', 1, 'Pure turmeric powder'),
('8901009', 'Coriander Powder 200g', 1, 'Catch', 30.00, 38.00, 40, '2027-10-30', 1, 'Ground coriander seeds'),
('8901010', 'Pure Ghee 1L', 1, 'Amul', 580.00, 650.00, 35, '2027-04-18', 3, 'Cow pure ghee'),
('8901011', 'Mustard Oil 1L', 1, 'Engine', 135.00, 160.00, 75, '2027-09-30', 1, 'Kachi ghani mustard oil'),
('8901012', 'Poha (Flattended Rice) 1kg', 1, 'Rajdhani', 50.00, 65.00, 50, '2027-05-20', 1, 'Thick poha for breakfast'),

-- Category 2: Beverages (13-22)
('8902001', 'Coca Cola 2.25L', 2, 'Coca Cola', 80.00, 95.00, 100, '2026-12-31', 2, 'Carbonated soft drink'),
('8902002', 'Sprite 2.25L', 2, 'Coca Cola', 80.00, 95.00, 90, '2026-12-31', 2, 'Lemon-lime soft drink'),
('8902003', 'Pepsi 2.25L', 2, 'PepsiCo', 78.00, 95.00, 80, '2026-12-15', 2, 'Carbonated cola beverage'),
('8902004', 'Real Fruit Power Orange 1L', 2, 'Dabur', 90.00, 115.00, 60, '2027-01-30', 2, '100% orange juice pack'),
('8902005', 'Mineral Water 1L', 2, 'Kinley', 12.00, 20.00, 300, '2027-11-30', 2, 'Purified drinking water'),
('8902006', 'Red Label Tea 1kg', 2, 'Brooke Bond', 280.00, 340.00, 45, '2028-05-30', 2, 'Strong black tea powder'),
('8902007', 'Classic Instant Coffee 100g', 2, 'Nescafe', 220.00, 265.00, 55, '2028-06-30', 2, 'Rich taste instant coffee'),
('8902008', 'Thums Up 250ml Can', 2, 'Coca Cola', 32.00, 40.00, 150, '2027-02-28', 2, 'Strong carbonated drink'),
('8902009', 'Monster Energy Drink 350ml', 2, 'Monster', 95.00, 110.00, 40, '2027-08-30', 2, 'Energy drink with taurine'),
('8902010', 'Appy Fizz 1.5L', 2, 'Parle Agro', 75.00, 90.00, 50, '2027-03-31', 2, 'Sparkling apple juice drink'),

-- Category 3: Dairy & Bakery (23-32)
('8903001', 'Taza Milk 1L Pack', 3, 'Amul', 60.00, 66.00, 15, '2026-07-20', 3, 'UHT treated milk pack'),
('8903002', 'Amul Butter 500g', 3, 'Amul', 230.00, 255.00, 40, '2026-10-15', 3, 'Pasteurized salted butter'),
('8903003', 'Brown Bread 400g', 3, 'Harvest Gold', 35.00, 45.00, 8, '2026-07-15', 3, 'Whole wheat brown bread'),
('8903004', 'White Bread Large 400g', 3, 'Harvest Gold', 30.00, 40.00, 6, '2026-07-15', 3, 'Soft sandwich bread'),
('8903005', 'Paneer Block 200g', 3, 'Mother Dairy', 75.00, 88.00, 25, '2026-07-25', 3, 'Fresh cottage cheese block'),
('8903006', 'Cheese Slices 200g', 3, 'Amul', 115.00, 130.00, 30, '2026-11-30', 3, 'Processed cheese slices'),
('8903007', 'Fresh Curd 400g Cup', 3, 'Mother Dairy', 40.00, 50.00, 20, '2026-07-25', 3, 'Creamy fresh curd cup'),
('8903008', 'Fresh Eggs 10pcs Tray', 3, 'Farm Choice', 55.00, 70.00, 15, '2026-07-22', 3, 'Table eggs farm fresh'),
('8903009', 'Chocolate Cake Eggless 400g', 3, 'Bakers', 180.00, 220.00, 5, '2026-07-18', 3, 'Rich chocolate sponge cake'),
('8903010', 'Greek Yogurt Strawberry 100g', 3, 'Epigamia', 32.00, 40.00, 18, '2026-08-05', 3, 'High protein greek yogurt'),

-- Category 4: Snacks (33-44)
('8904001', 'Potato Chips Salted 100g', 4, 'Lays', 15.00, 20.00, 150, '2027-01-30', 4, 'Classic salted chips'),
('8904002', 'Kurkure Masala Munch 100g', 4, 'PepsiCo', 15.00, 20.00, 140, '2027-01-30', 4, 'Spicy puffed corn snack'),
('8904003', 'Oreo Chocolate Biscuits 120g', 4, 'Cadbury', 25.00, 30.00, 110, '2027-04-30', 4, 'Chocolate sandwich biscuits'),
('8904004', 'Good Day Cashew Cookies 200g', 4, 'Britannia', 32.00, 40.00, 95, '2027-03-31', 4, 'Crispy cashew butter cookies'),
('8904005', 'Dairy Milk Silk 150g', 4, 'Cadbury', 140.00, 175.00, 60, '2027-06-30', 4, 'Smooth milk chocolate bar'),
('8904006', 'Aloo Bhujia Namkeen 400g', 4, 'Haldirams', 85.00, 110.00, 75, '2027-05-30', 4, 'Spicy potato noodle snack'),
('8904007', 'Hide & Seek Chocolate Chip 100g', 4, 'Parle', 24.00, 30.00, 100, '2027-03-31', 4, 'Choco chip cookies'),
('8904008', 'Maggi Noodles 2-Min 280g Pack', 4, 'Nestle', 42.00, 50.00, 120, '2027-08-30', 4, 'Instant noodles with masala'),
('8904009', 'Roasted Almonds Salted 200g', 4, 'Nutty', 160.00, 210.00, 45, '2027-09-30', 4, 'Premium roasted almonds'),
('8904010', 'KitKat Share Bag 4-Finger', 4, 'Nestle', 50.00, 60.00, 80, '2027-05-15', 4, 'Crispy wafer fingers in chocolate'),
('8904011', 'Popcorn Butter Salted 60g', 4, 'Act II', 16.00, 22.00, 130, '2027-07-30', 4, 'Instant microwave popcorn'),
('8904012', 'Choco Chocochip Muffin 2pcs', 4, 'Bakers', 30.00, 40.00, 12, '2026-07-20', 3, 'Soft muffins with chocolate chips'),

-- Category 5: Personal Care (45-56)
('8905001', 'Dettol Liquid Handwash 200ml', 5, 'Dettol', 70.00, 85.00, 90, '2028-12-31', 5, 'Antibacterial liquid soap'),
('8905002', 'Colgate MaxFresh Gel 150g', 5, 'Colgate', 85.00, 105.00, 110, '2028-06-30', 5, 'Peppermint cooling toothpaste'),
('8905003', 'Clinic Plus Shampoo 650ml', 5, 'Unilever', 260.00, 320.00, 40, '2028-02-28', 5, 'Strong health shampoo with milk protein'),
('8905004', 'Lifebuoy Total Soap 125g 3in1', 5, 'Unilever', 90.00, 115.00, 65, '2028-08-30', 5, 'Germ protection bath soap pack'),
('8905005', 'Dove Cream Bar 75g', 5, 'Unilever', 48.00, 60.00, 80, '2028-09-30', 5, 'Moisturizing bathing bar'),
('8905006', 'Pears Pure Gentle Soap 125g', 5, 'Unilever', 62.00, 75.00, 50, '2028-11-30', 5, 'Transparent glycerin soap'),
('8905007', 'Nivea Soft Cream 100ml', 5, 'Nivea', 150.00, 190.00, 45, '2028-05-31', 5, 'Light moisturizing cream'),
('8905008', 'Head & Shoulders Cool Menthol 340ml', 5, 'P&G', 220.00, 275.00, 35, '2028-03-31', 5, 'Anti dandruff shampoo'),
('8905009', 'Parachute Coconut Hair Oil 250ml', 5, 'Marico', 85.00, 105.00, 80, '2029-01-01', 5, '100% pure coconut oil'),
('8905010', 'Sensodyne Fresh Gel 100g', 5, 'Sensodyne', 120.00, 150.00, 50, '2028-07-31', 5, 'Sensitivity relief toothpaste'),
('8905011', 'Gillette Mach 3 Razor', 5, 'Gillette', 180.00, 220.00, 25, '2030-01-01', 5, '3-blade shaving razor for men'),
('8905012', 'Vaseline Cocoa Body Lotion 400ml', 5, 'Unilever', 290.00, 360.00, 30, '2028-10-30', 5, 'Deep restoring skin lotion'),

-- Category 6: Household (57-68)
('8906001', 'Surf Excel Easy Wash 1kg', 6, 'Unilever', 120.00, 145.00, 80, '2029-01-01', 6, 'Detergent powder for machine & hand'),
('8906002', 'Vim Liquid Dishwash 500ml', 6, 'Unilever', 90.00, 110.00, 100, '2029-01-01', 6, 'Lemon dishwashing gel'),
('8906003', 'Harpic Toilet Cleaner 1L', 6, 'Reckitt Benckiser', 145.00, 180.00, 70, '2029-01-01', 6, 'Disinfectant toilet cleaner gel'),
('8906004', 'Lizol Floor Cleaner 1L Citrus', 6, 'Reckitt Benckiser', 160.00, 205.00, 60, '2029-01-01', 6, 'Disinfectant surface cleaner'),
('8906005', 'Comfort Fabric Conditioner 860ml', 6, 'Unilever', 190.00, 235.00, 45, '2028-12-31', 6, 'Softener and shine after wash'),
('8906006', 'Garbage Bags Medium 30pcs', 6, 'EcoClean', 60.00, 85.00, 120, '2030-01-01', 6, 'Biodegradable garbage bags black'),
('8906007', 'Colin Glass Cleaner 500ml Spray', 6, 'Reckitt Benckiser', 85.00, 105.00, 50, '2029-01-01', 6, 'Glass and multi-surface spray'),
('8906008', 'Hit Mosquito Spray 400ml Lime', 6, 'Godrej', 170.00, 210.00, 40, '2028-10-31', 6, 'Crawling and flying insect killer'),
('8906009', 'Pril Dishwash Bar 300g 3in1', 6, 'Jyothy Labs', 25.00, 32.00, 150, '2029-05-30', 6, 'Dish wash bar soap'),
('8906010', 'Ariel Matic Front Load 2kg', 6, 'P&G', 380.00, 460.00, 35, '2029-01-01', 6, 'Premium detergent for front load washing machine'),
('8906011', 'Scotch Brite Scrub Pad 3pcs', 6, '3M', 35.00, 45.00, 200, '2030-01-01', 6, 'Heavy duty kitchen scrub sponge'),
('8906012', 'Odonil Air Freshener Jasmine 50g', 6, 'Dabur', 40.00, 55.00, 95, '2028-06-30', 6, 'Air deodorizer block for toilet'),

-- Category 7: Baby Care (69-78)
('8907001', 'Pampers Active Baby Diapers Large 50', 7, 'P&G', 650.00, 799.00, 30, '2029-12-31', 7, 'Taped baby diapers large size'),
('8907002', 'Himalaya Baby Wipes 72s Pack', 7, 'Himalaya', 140.00, 185.00, 60, '2028-06-30', 7, 'Gentle baby wet wipes with aloe vera'),
('8907003', 'Cerelac Wheat Apple 300g Stage 1', 7, 'Nestle', 240.00, 285.00, 25, '2027-05-20', 7, 'Baby cereal milk powder food'),
('8907004', 'Johnson Baby Powder 200g', 7, 'J&J', 160.00, 195.00, 50, '2029-03-31', 7, 'Classic gentle baby dusting powder'),
('8907005', 'Himalaya Baby Shampoo 200ml', 7, 'Himalaya', 135.00, 165.00, 45, '2028-09-30', 7, 'No tears gentle shampoo'),
('8907006', 'MamyPoko Pants Standard Medium 40s', 7, 'Unicharm', 450.00, 550.00, 35, '2029-07-31', 7, 'Pant style diaper pants standard'),
('8907007', 'Johnson Baby Massage Oil 200ml', 7, 'J&J', 170.00, 210.00, 40, '2029-05-31', 7, 'Mild baby massage oil with vitamin E'),
('8907008', 'Lactogen 1 Infant Formula 400g', 7, 'Nestle', 390.00, 440.00, 20, '2027-04-15', 7, 'Spray dried infant formula milk'),
('8907009', 'Baby Dove Bathing Bar 75g', 7, 'Unilever', 50.00, 65.00, 50, '2028-11-30', 7, 'Mild baby soap bar'),
('8907010', 'Himalaya Baby Lotion 200ml', 7, 'Himalaya', 130.00, 160.00, 30, '2028-10-31', 7, 'Soft and soothing baby lotion'),

-- Category 8: Pet Care (79-88)
('8908001', 'Pedigree Dry Dog Food Chicken 3kg', 8, 'Mars Petcare', 580.00, 690.00, 25, '2027-10-30', 8, 'Nutritious dry food for adult dogs'),
('8908002', 'Whiskas Wet Cat Food Chicken Gravy', 8, 'Mars Petcare', 35.00, 45.00, 120, '2027-11-30', 8, 'Wet cat food pouch gravy style'),
('8908003', 'Drools Focus Adult Dog Food 4kg', 8, 'Drools', 850.00, 999.00, 15, '2027-08-30', 8, 'Super premium dog food formula'),
('8908004', 'Purepet Cat Dry Food Tuna 1.2kg', 8, 'Purepet', 220.00, 280.00, 30, '2027-09-30', 8, 'Dry cat food rich in taurine'),
('8908005', 'Dog Chew Bones Medium 4pcs Pack', 8, 'Pet Choice', 110.00, 150.00, 45, '2029-12-31', 8, 'Rawhide munchies chew bones for dogs'),
('8908006', 'Whiskas Dry Cat Food Salmon 450g', 8, 'Mars Petcare', 160.00, 200.00, 40, '2027-05-31', 8, 'Complete diet for kittens'),
('8908007', 'Drools Chicken Sausage Treat 120g', 8, 'Drools', 60.00, 80.00, 50, '2027-12-31', 8, 'Premium dog sausage snack treat'),
('8908008', 'Pet Shampoo Herbal 200ml', 8, 'CleanPet', 120.00, 160.00, 30, '2028-09-30', 8, 'Herbal tick protection dog shampoo'),
('8908009', 'Dog Leash Rope Heavy Duty', 8, 'Local', 90.00, 150.00, 20, '2035-01-01', 8, 'Nylon durable lead leash for adult dogs'),
('8908010', 'Cat Litter Bentonite Clay 5kg', 8, 'CleanPet', 280.00, 370.00, 18, '2030-01-01', 8, 'Odor control clumping cat litter sand'),

-- Category 9: Electronics & Home (89-94)
('8909001', 'Philips LED Bulb 9W Cool White', 9, 'Philips', 75.00, 110.00, 80, '2030-01-01', 9, 'Energy saving LED bulb base B22'),
('8909002', 'Duracell AA Batteries 4pcs Pack', 9, 'Duracell', 120.00, 160.00, 100, '2032-12-31', 9, 'Alkaline high power double A batteries'),
('8909003', 'Extension Cord 3-Pin Multi 3m', 9, 'Anchor', 190.00, 280.00, 25, '2035-01-01', 9, 'Heavy duty surge protector socket board'),
('8909004', 'Syska Mosquito Bat Rechargeable', 9, 'Syska', 240.00, 350.00, 40, '2028-12-31', 9, 'Electric fly mosquito killer racquet'),
('8909005', 'Kitchen Knife Stainless Steel', 9, 'Pigeon', 45.00, 75.00, 60, '2035-01-01', 9, 'Sharp vegetable peeling chopping knife'),
('8909006', 'Duracell AAA Batteries 4pcs Pack', 9, 'Duracell', 120.00, 160.00, 90, '2032-12-31', 9, 'Triple A battery alkaline pack'),

-- Category 10: Stationery & General (95-100)
('8910001', 'Classmate Notebook A4 Single 120p', 10, 'ITC', 40.00, 55.00, 150, '2030-01-01', 10, 'Ruled single line notebook A4 size'),
('8910002', 'Reynolds Blue Ball Pen Box 5pcs', 10, 'Reynolds', 35.00, 50.00, 80, '2030-01-01', 10, 'Smooth ink fluid blue ballpoint pens'),
('8910003', 'Fevicol MR Adhesive 100g Tube', 10, 'Pidilite', 35.00, 45.00, 70, '2029-12-31', 10, 'White synthetic wood glue paste'),
('8910004', 'Cello Gripper Ball Pen Box 10pcs', 10, 'Cello', 70.00, 100.00, 60, '2030-01-01', 10, 'Fine writing grip ball pens box'),
('8910005', 'Double Sided Foam Tape 1 inch', 10, '3M', 35.00, 60.00, 55, '2030-01-01', 10, 'Strong mounting adhesive double side tape'),
('8910006', 'Doms Pastel Colour Pencil Set 12', 10, 'Doms', 70.00, 90.00, 45, '2030-01-01', 10, 'Smooth color wooden pencils pack');
