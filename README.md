# Rajat Bajar – Supermarket Inventory & POS Management System

A Java-based web application for managing supermarket inventory, staff access, point-of-sale billing, invoices and sales reporting.

## 🌐 Live Demo

🚀 **[View Live Website](https://rajat-bajar-inventory.onrender.com/)**

## Project Overview

Rajat Bajar is a supermarket management application designed to support daily store operations through a centralized system.

The application provides two staff roles:

- **SUPER_ADMIN** – Manages products, categories, suppliers, inventory, staff accounts, reports, settings and administrative operations.
- **CASHIER** – Handles POS billing, customer details, payment recording, invoice generation and permitted billing history.

Customers are recorded during billing and do not require application login accounts.

## Technologies Used

### Backend
- Java
- Jakarta Servlets
- JSP and JSTL
- JDBC
- Maven

### Frontend
- HTML5 and CSS3
- JavaScript
- Bootstrap 5
- Chart.js
- JsBarcode

### Database
- MySQL 8.x

### Security
- BCrypt password hashing
- Session-based authentication
- Role-Based Access Control (RBAC)
- Server-side route authorization
- JDBC PreparedStatements

### Reporting and Export
- Apache POI for Excel exports
- OpenPDF for PDF generation
- Gson for JSON processing

### Server
- Apache Tomcat 10.1.x

## Key Features

### 1. Authentication and Role Management
- Email and password-based login
- Role selection for Super Admin and Cashier
- BCrypt password hashing
- Session management and authorization checks
- Super Admin can create and manage cashier accounts
- Cashier accounts can be activated or deactivated
- Password management and forgot-password functionality

### 2. Super Admin Dashboard
- Centralized supermarket management
- Sales and inventory overview
- Product and supplier information
- Administrative reports and system settings

### 3. Inventory Management
- Product catalog management
- Category management
- Supplier management
- Stock updates and inventory adjustments
- Low-stock monitoring
- Inventory activity logs
- Barcode label generation

### 4. POS Billing
- Product search and selection
- Shopping cart management
- GST and discount calculations
- Customer details during billing
- Cash, UPI and card payment options
- Invoice generation and printing

### 5. Cashier Dashboard
- Access to permitted billing operations
- POS checkout
- Customer details for invoices
- Own permitted billing history
- Profile management

### 6. Reports and Analytics
- Sales reports
- Dashboard analytics
- Payment breakdowns
- PDF and Excel exports

### 7. Administration and Security
- Role-based access restrictions
- Audit logging
- Database backup and restore
- System settings
- Dark and light theme support

## Application Architecture

The application follows an MVC-style architecture.

| Layer | Responsibility |
|---|---|
| View | JSP pages, HTML, CSS and JavaScript |
| Controller | Servlets and authentication filters |
| Model | Java model classes |
| DAO | JDBC database operations |
| Database | MySQL |

## Screenshots

### Login
![Login](screenshots/login.png)

### Super Admin Dashboard
![Dashboard](screenshots/super-admin-dashboard.png)

### Product Management
![Products](screenshots/products.png)

### Sales Reports
![Sales Reports](screenshots/sales-reports.png)

### Cashier Dashboard
![Cashier Dashboard](screenshots/cashier-dashboard.png)

### POS Billing
![POS Billing](screenshots/pos-billing1.png)

### Invoice
![Invoice](screenshots/invoice.png)

## Installation and Setup

### Prerequisites

- JDK compatible with the project's Maven compiler configuration
- Apache Maven 3.x
- Apache Tomcat 10.1.x
- MySQL 8.x

### 1. Clone the Repository

```bash
git clone https://github.com/girijakadam/RajatBajarInventoryManagementSystem.git
cd RajatBajarInventoryManagementSystem
```

### 2. Create the Database

Open MySQL and execute the database script:

```sql
SOURCE src/main/resources/schema.sql;
```

For an existing database, review the migration script before applying it:

```text
src/main/resources/schema_update.sql
```

Do not blindly execute migrations against a database containing important records. Back up the database first.

### 3. Configure Database Connection

Copy:

```text
src/main/resources/db.properties.example
```

to:

```text
src/main/resources/db.properties
```

Update the local database credentials:

```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/rajat_bajar?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.username=YOUR_DB_USERNAME
db.password=YOUR_DB_PASSWORD
```

Keep your actual `db.properties` file private. Never commit database passwords or production credentials.

### 4. Build the Project

Run:

```bash
mvn clean package
```

The generated WAR file will be available inside:

```text
target/RajatBajarInventoryManagementSystem.war
```

### 5. Deploy on Apache Tomcat

1. Copy the generated WAR file.
2. Place it inside Tomcat's `webapps` directory.
3. Start the Tomcat server.
4. Open the application in your browser.

```text
http://localhost:8080/RajatBajarInventoryManagementSystem/
```

## Role-Based Access

| Functionality | SUPER_ADMIN | CASHIER |
|---|:---:|:---:|
| Dashboard | ✓ | ✓ |
| POS Billing | ✓ | ✓ |
| Product Management | ✓ | — |
| Category Management | ✓ | — |
| Supplier Management | ✓ | — |
| Inventory Management | ✓ | — |
| Cashier Account Management | ✓ | — |
| Administrative Reports | ✓ | — |
| Audit Logs | ✓ | — |
| Backup and Restore | ✓ | — |
| Billing History | ✓ | Permitted history |
| Profile Management | ✓ | ✓ |

Access restrictions are enforced on the server, not only by hiding menu options.

## Security

- Passwords are stored using BCrypt hashing.
- Login sessions are validated through authentication filters.
- Role-based permissions restrict access to administrative operations.
- JDBC PreparedStatements are used for database queries.
- Application JSP views are stored under `WEB-INF` to prevent direct access.

## Future Enhancements

- Sales returns and refund management
- Supplier purchase order management
- Database connection pooling
- CSRF protection
- Automated low-stock notifications
- Payment gateway integration

## Project Status

The project has been built and packaged as a deployable WAR application. Refer to the latest source code and test results for the current implementation status.

## Author

**Girija Kadam**

Computer Engineering Student
