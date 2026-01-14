# Pharmaceutical Inventory Management System

**A Java Swing–based CROSS-Platform Desktop Application**

<img width="1283" height="715" alt="Pharmaceutical Inventory Management System Screenshot" src="https://github.com/user-attachments/assets/1bfb0a6e-5aa1-43b8-aeac-f687cfe4d349" />

This application is designed to manage pharmacy inventory efficiently. It allows users to track stock levels, products, suppliers, GRNs, invoices, and more. The system is built to support admin and cashier roles with features to streamline day-to-day pharmacy operations.

SQL is used to interact with the database, performing CRUD operations (Create, Read, Update, Delete) and join queries to manage and retrieve data efficiently. All database tables are interconnected to ensure data integrity and consistency.

--------------------------------------------------------

## 🎯 Key Features


- **Add, update, and delete inventory items**  
- **Efficient stock quantity management**  
- **Generate professional reports** using JasperReports  
- **Calendar-based date selection** using JCalendar  
- **Modern UI** with FlatLaf themes  
- **Real-time alert notifications** using Swing Toast Notifications  

----------------------------------------------------------

## 👥 Roles

- **Admin:** Full access to manage inventory, users, suppliers, and reports  
- **Cashier:** Access to perform sales, manage invoices, and view stock  

-----

## 🛠️ Technologies & Tools Used

- **Programming Language:** Java  
- **JDK Version:** 11  
- **IDE:** NetBeans  
- **Operating System:** Windows  
- **UI Framework:** Java Swing  
- **Themes:** FlatLaf  
- **Reporting:** JasperStudio (JasperReports)  
- **Libraries:**  
  - JCalendar  
  - Swing Toast Notifications  

-----------

## 🚀 How to Run the Project

1. Install **JDK 11**  
2. Install **NetBeans IDE**  
3. Clone the repository:  
   ```bash
   git clone https://github.com/yourusername/inventory-management-system.git

Open NetBeans → Open Project → Select the project folder

# Build and run the project

------------------------

## 📁 Project Structure

```bash
 Medicom_Pharmacy/
  │
  ├── src/                     # Java source code
  │   └── lk.jiat.medicom/
  │       ├── component/       # UI components
  │       ├── connection/      # Database connection
  │       ├── dialog/          # Dialog windows
  │       ├── gui/             # Main UI classes
  │       ├── icons/           # Icons used in the UI
  │       ├── images/          # Image assets
  │       ├── modal/           # Modal windows
  │       ├── panels/          # Panel layouts
  │       ├── reports/         # JasperReports templates
  │       └── validation/      # Input validation classes
  ├── lib/                     # External libraries / JARs
  ├── build.xml                # Ant build file
  ├── README.md
  └── .gitignore               # Exclude IDE and build files

```

## 🗄️ Database

<img width="1134" height="1122" alt="Database Screenshot" src="https://github.com/user-attachments/assets/27ec98fc-691e-4b40-b6e4-b0d170e82872" />

-------
## 📸 Few Screenshots 

<img width="1919" height="1018" alt="Screenshot 2024-08-18 082515" src="https://github.com/user-attachments/assets/5e3cd593-7aff-4c0b-8554-3d2fbb1459d4" />
<img width="1919" height="1016" alt="Screenshot 2024-08-18 091233" src="https://github.com/user-attachments/assets/a3c5eace-5116-4099-9334-a90b9b078820" />
<img width="1136" height="634" alt="image" src="https://github.com/user-attachments/assets/50007035-f0e8-4d1a-acaf-db4982c7764e" />
<img width="1144" height="638" alt="image" src="https://github.com/user-attachments/assets/9dd29dce-14eb-41d2-b07f-fc87f6dc8d5a" />


----------

📌 Notes

Make sure all libraries in the lib/ folder are included in the project build path.

The system is optimized for Windows OS but Java Swing allows it to run on any OS with JDK 11 installed.

Reports require JasperReports templates located in src/lk/jiat/medicom/reports/.

ENJOYYYYYYYYYYY 🌿☕
