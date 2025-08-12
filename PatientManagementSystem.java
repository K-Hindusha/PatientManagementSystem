import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class PatientManagementSystem {


    public static void main(String[] args) {
	Connection connection =MySQLConnection.getConnection();
        try  {
            Scanner scanner = new Scanner(System.in);

            while (true) {
                System.out.println("Patient Management System");
                System.out.println("1. Add Patient");
                System.out.println("2. Display Patients");
                System.out.println("3. Exit");
                System.out.print("Select an option: ");

                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline

                switch (choice) {
                    case 1:
                        System.out.print("Enter patient name: ");
                        String name = scanner.nextLine();
                        System.out.print("Enter patient age: ");
                        int age = scanner.nextInt();
                        scanner.nextLine(); // Consume newline
                        System.out.print("Enter medical record: ");
                        String medicalRecord = scanner.nextLine();
                        addPatient(connection, name, age, medicalRecord);
                        System.out.println("Patient added successfully.");
                        break;
                    case 2:
                        System.out.println("List of Patients:");
                        displayPatients(connection);
                        break;
                    case 3:
                        System.out.println("Exiting the program.");
                        System.exit(0);
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private static void createPatientTable(Connection connection) throws SQLException {
        String createTableSQL = "CREATE TABLE IF NOT EXISTS patients (id INTEGER PRIMARY KEY, name TEXT, age INTEGER, medical_record TEXT)";
        try (PreparedStatement stmt = connection.prepareStatement(createTableSQL)) {
            stmt.executeUpdate();
        }
    }

    private static void addPatient(Connection connection, String name, int age, String medicalRecord) throws SQLException {
        String insertSQL = "INSERT INTO patients (name, age, medical_record) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.prepareStatement(insertSQL)) {
            stmt.setString(1, name);
            stmt.setInt(2, age);
            stmt.setString(3, medicalRecord);
            stmt.executeUpdate();
        }
    }

    private static void displayPatients(Connection connection) throws SQLException {
        String selectSQL = "SELECT * FROM patients";
        try (PreparedStatement stmt = connection.prepareStatement(selectSQL);
             ResultSet resultSet = stmt.executeQuery()) {
            List<Patient> patients = new ArrayList<>();
            while (resultSet.next()) {
                int id = resultSet.getInt("id");
                String name = resultSet.getString("name");
                int age = resultSet.getInt("age");
                String medicalRecord = resultSet.getString("medical_record");
                patients.add(new Patient(id, name, age, medicalRecord));
            }

            for (Patient patient : patients) {
                System.out.println(patient);
            }
        }
    }
}
class MySQLConnection {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/Management";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "9292";

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.jdbc.Driver"); // Loading the MySQL JDBC driver
            return DriverManager.getConnection(DB_URL, USERNAME, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to connect to the database.");
        }
    }
}
class Patient {
    private int id;
    private String name;
    private int age;
    private String medicalRecord;

    public Patient(int id, String name, int age, String medicalRecord) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.medicalRecord = medicalRecord;
    }

    @Override
    public String toString() {
        return "ID: " + id + ", Name: " + name + ", Age: " + age + ", Medical Record: " + medicalRecord;
    }
}


