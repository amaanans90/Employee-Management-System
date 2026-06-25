package com.management;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class EmployeeManagement {

    // Database configurations
	private static final String DB_URL = "jdbc:mysql://localhost:3306/employee_management?allowPublicKeyRetrieval=true&useSSL=false";
    private static final String DB_USER = "root"; // Change to your MySQL username
    private static final String DB_PASSWORD = "root"; // Change to your MySQL password

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n=== EMPLOYEE MANAGEMENT SYSTEM ===");
            System.out.println("1. Add a New Employee");
            System.out.println("2. Update Employee Details");
            System.out.println("3. Delete an Employee");
            System.out.println("4. Display All Employees");
            System.out.println("5. Exit");
            System.out.print("Select an option (1-5): ");

            int choice;
            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number between 1 and 5.");
                continue;
            }

            switch (choice) {
                case 1:
                    addEmployee(scanner);
                    break;
                case 2:
                    updateEmployee(scanner);
                    break;
                case 3:
                    deleteEmployee(scanner);
                    break;
                case 4:
                    displayEmployees();
                    break;
                case 5:
                    System.out.println("Exiting application. Goodbye!");
                    scanner.close();
                    System.exit(0);
                default:
                    System.out.println("Invalid choice. Please select from options 1 to 5.");
            }
        }
    }

    // Establish database connection
    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    // a) Add a new employee
    private static void addEmployee(Scanner scanner) {
        try {
            System.out.print("Enter Employee ID: ");
            int id = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter Department: ");
            String department = scanner.nextLine();
            System.out.print("Enter Salary: ");
            double salary = Double.parseDouble(scanner.nextLine());

            String sql = "INSERT INTO employees (id, name, department, salary) VALUES (?, ?, ?, ?)";
            
            try (Connection conn = getConnection(); 
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setInt(1, id);
                pstmt.setString(2, name);
                pstmt.setString(3, department);
                pstmt.setDouble(4, salary);

                int rowsInserted = pstmt.executeUpdate();
                if (rowsInserted > 0) {
                    System.out.println("Employee added successfully!");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Input Error: ID and Salary must be numeric values.");
        } catch (SQLException e) {
            System.out.println("Database Error while adding employee: " + e.getMessage());
        }
    }

    // b) Update employee details
    private static void updateEmployee(Scanner scanner) {
        try {
            System.out.print("Enter Employee ID to update: ");
            int id = Integer.parseInt(scanner.nextLine());
            System.out.print("Enter New Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter New Department: ");
            String department = scanner.nextLine();
            System.out.print("Enter New Salary: ");
            double salary = Double.parseDouble(scanner.nextLine());

            String sql = "UPDATE employees SET name = ?, department = ?, salary = ? WHERE id = ?";
            
            try (Connection conn = getConnection(); 
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setString(1, name);
                pstmt.setString(2, department);
                pstmt.setDouble(3, salary);
                pstmt.setInt(4, id);

                int rowsUpdated = pstmt.executeUpdate();
                if (rowsUpdated > 0) {
                    System.out.println("Employee details updated successfully!");
                } else {
                    System.out.println("Employee with ID " + id + " not found.");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Input Error: Numeric parsing failed.");
        } catch (SQLException e) {
            System.out.println("Database Error while updating employee: " + e.getMessage());
        }
    }

    // c) Delete an employee
    private static void deleteEmployee(Scanner scanner) {
        try {
            System.out.print("Enter Employee ID to delete: ");
            int id = Integer.parseInt(scanner.nextLine());

            String sql = "DELETE FROM employees WHERE id = ?";
            
            try (Connection conn = getConnection(); 
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setInt(1, id);

                int rowsDeleted = pstmt.executeUpdate();
                if (rowsDeleted > 0) {
                    System.out.println("Employee deleted successfully!");
                } else {
                    System.out.println("Employee with ID " + id + " not found.");
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Input Error: ID must be an integer.");
        } catch (SQLException e) {
            System.out.println("Database Error while deleting employee: " + e.getMessage());
        }
    }

    // d) Display all employees
    private static void displayEmployees() {
        String sql = "SELECT * FROM employees";
        
        try (Connection conn = getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql); 
             ResultSet rs = pstmt.executeQuery()) {
            
            System.out.println("\n--- Employee List ---");
            System.out.printf("%-10s %-20s %-20s %-10s\n", "ID", "Name", "Department", "Salary");
            System.out.println("---------------------------------------------------------------");
            
            boolean hasData = false;
            while (rs.next()) {
                hasData = true;
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String department = rs.getString("department");
                double salary = rs.getDouble("salary");
                
                System.out.printf("%-10d %-20s %-20s %-10.2f\n", id, name, department, salary);
            }
            
            if (!hasData) {
                System.out.println("No records found in the database.");
            }
        } catch (SQLException e) {
            System.out.println("Database Error while retrieving employees: " + e.getMessage());
        }
    }
}






