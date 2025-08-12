import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class RegistrationForm extends JFrame {
    private JFrame frame;
    private PatientForm patientForm;
    private DoctorDetails doctorDetails;
    private AppointmentConfirmation appointmentConfirmation;

    // Database variables
    private Connection connection;

    public RegistrationForm() {
        // Frame setup
        frame = new JFrame("Registration Form");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 400);
        frame.setLayout(new CardLayout());

        // Initialize database connection
        initializeDatabase();

        // Initialize components
        patientForm = new PatientForm();
        doctorDetails = new DoctorDetails();
        appointmentConfirmation = new AppointmentConfirmation();

        // Add components to the frame
        frame.add(patientForm.getPanel(), "PatientForm");
        frame.add(doctorDetails.getPanel(), "DoctorDetails");
        frame.add(appointmentConfirmation.getPanel(), "AppointmentConfirmation");

        // Set frame visibility
        frame.setVisible(true);
    }

    private void initializeDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Replace "jdbc:sqlite:your-database-path.db" with your actual SQLite database path
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/mydb", "root", "9292");

            // Create tables if they don't exist
            String createPatientsTableQuery = "CREATE TABLE IF NOT EXISTS patient (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(255) NOT NULL, age INT NOT NULL, contact VARCHAR(15) NOT NULL, problem TEXT NOT NULL)";
            String createDoctorsTableQuery = "CREATE TABLE IF NOT EXISTS doctor (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(255) NOT NULL, specialist VARCHAR(50) NOT NULL)";
            String createAppointmentsTableQuery = "CREATE TABLE IF NOT EXISTS appointment (id INT AUTO_INCREMENT PRIMARY KEY, patient_id INT NOT NULL, doctor_id INT NOT NULL, date DATE NOT NULL, time TIME NOT NULL, confirmationMessage TEXT, FOREIGN KEY (patient_id) REFERENCES patient(id), FOREIGN KEY (doctor_id) REFERENCES doctor(id))";
            try (PreparedStatement preparedStatement1 = connection.prepareStatement(createPatientsTableQuery);
                 PreparedStatement preparedStatement2 = connection.prepareStatement(createDoctorsTableQuery);
                 PreparedStatement preparedStatement3 = connection.prepareStatement(createAppointmentsTableQuery)) {
                preparedStatement1.executeUpdate();
                preparedStatement2.executeUpdate();
                preparedStatement3.executeUpdate();
            }
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error connecting to the database", "Database Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    // Inner class for PatientForm
    private class PatientForm {
        private JPanel panel;
        private JLabel nameLabel, ageLabel, contactLabel, problemLabel;
        private JTextField nameTextField, ageTextField, contactTextField, problemTextField;
        private JButton nextButton;

        public PatientForm() {
            // Panel setup
            panel = new JPanel();
            panel.setLayout(new GridBagLayout());

            // Labels
            nameLabel = new JLabel("Patient Name:");
            ageLabel = new JLabel("Age:");
            contactLabel = new JLabel("Contact Number:");
            problemLabel = new JLabel("Problem:");

            // Set font size if needed
            Font labelFont = nameLabel.getFont();
            nameLabel.setFont(new Font(labelFont.getName(), Font.PLAIN, 16)); // Example: set font size 16
            ageLabel.setFont(new Font(labelFont.getName(), Font.PLAIN, 16)); // Example: set font size 16
            contactLabel.setFont(new Font(labelFont.getName(), Font.PLAIN, 16)); // Example: set font size 16
            problemLabel.setFont(new Font(labelFont.getName(), Font.PLAIN, 16)); // Example: set font size 16

            // TextFields
            nameTextField = new JTextField();
            ageTextField = new JTextField();
            contactTextField = new JTextField();
            problemTextField = new JTextField();

            // Set preferred size for text fields
            nameTextField.setPreferredSize(new Dimension(300, 30));
            ageTextField.setPreferredSize(new Dimension(300, 30));
            contactTextField.setPreferredSize(new Dimension(300, 30));
            problemTextField.setPreferredSize(new Dimension(300, 30));

            // Next Button
            nextButton = new JButton("Next");

            // Set preferred size for the button
            nextButton.setPreferredSize(new Dimension(150, 40));

            // Add components to the panel using GridBagConstraints
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.insets = new Insets(10, 10, 5, 5);
            panel.add(nameLabel, gbc);

            gbc.gridx = 1;
            gbc.insets = new Insets(10, 5, 5, 10);
            panel.add(nameTextField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            panel.add(ageLabel, gbc);

            gbc.gridx = 1;
            panel.add(ageTextField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 2;
            panel.add(contactLabel, gbc);

            gbc.gridx = 1;
            panel.add(contactTextField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 3;
            panel.add(problemLabel, gbc);

            gbc.gridx = 1;
            panel.add(problemTextField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 4;
            gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            panel.add(nextButton, gbc);

            nextButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    // Handle the submission logic here
                    String patientName = nameTextField.getText();
                    String age = ageTextField.getText();
                    String contactNumber = contactTextField.getText();
                    String problem = problemTextField.getText();

                    // Insert the patient data into the database
                    insertPatientData(patientName, age, contactNumber, problem);

                    // Switch to the next panel (DoctorDetails)
                    CardLayout cardLayout = (CardLayout) frame.getContentPane().getLayout();
                    cardLayout.show(frame.getContentPane(), "DoctorDetails");
                }
            });
        }

        public JPanel getPanel() {
            return panel;
        }
    }

    // Inner class for DoctorDetails
    private class DoctorDetails {
        private JPanel panel;
        private JLabel doctorLabel, specialistLabel;
        private JTextField doctorTextField;
        private JComboBox<String> specialistComboBox;
        private JButton confirmButton;

        public DoctorDetails() {
            // Panel setup
            panel = new JPanel();
            panel.setLayout(new GridBagLayout());

            // Labels
            doctorLabel = new JLabel("Doctor Name:");
            specialistLabel = new JLabel("Specialist:");

            // Set font size if needed
            Font labelFont = doctorLabel.getFont();
            doctorLabel.setFont(new Font(labelFont.getName(), Font.PLAIN, 16)); // Example: set font size 16
            specialistLabel.setFont(new Font(labelFont.getName(), Font.PLAIN, 16)); // Example: set font size 16

            // TextFields
            doctorTextField = new JTextField();
            doctorTextField.setPreferredSize(new Dimension(300, 30));
            // ComboBox for Specialist options
            String[] specialties = {"Cardiologist", "Dermatologist", "Orthopedic", "Neurologist", "Other"};
            specialistComboBox = new JComboBox<>(specialties);

            // Confirm Button
            confirmButton = new JButton("Confirm");

            // Set preferred size for the button
            confirmButton.setPreferredSize(new Dimension(150, 40));

            // Add components to the panel using GridBagConstraints
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.insets = new Insets(10, 10, 5, 5);
            panel.add(doctorLabel, gbc);

            gbc.gridx = 1;
            gbc.insets = new Insets(10, 5, 5, 10);
            panel.add(doctorTextField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            panel.add(specialistLabel, gbc);

            gbc.gridx = 1;
            panel.add(specialistComboBox, gbc);

            gbc.gridx = 0;
            gbc.gridy = 2;
            gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            panel.add(confirmButton, gbc);

            confirmButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    // Handle the submission logic here
                    String doctorName = doctorTextField.getText();
                    String specialist = (String) specialistComboBox.getSelectedItem();

                    // Insert the doctor data into the database
                    insertDoctorData(doctorName, specialist);

                    // Switch to the next panel (AppointmentConfirmation)
                    CardLayout cardLayout = (CardLayout) frame.getContentPane().getLayout();
                    cardLayout.show(frame.getContentPane(), "AppointmentConfirmation");
                }
            });
        }

        public JPanel getPanel() {
            return panel;
        }
    }

    // Inner class for AppointmentConfirmation
    private class AppointmentConfirmation {
        private JPanel panel;
        private JLabel dateLabel, timeLabel, confirmationLabel;
        private JTextField dateTextField, timeTextField, confirmationTextField;
        private JButton finishButton;

        public AppointmentConfirmation() {
            // Panel setup
            panel = new JPanel();
            panel.setLayout(new GridBagLayout());

            // Labels
            dateLabel = new JLabel("Date:");
            timeLabel = new JLabel("Time:");
            confirmationLabel = new JLabel("Confirmation Message:");

            // Set font size if needed
            Font labelFont = dateLabel.getFont();
            dateLabel.setFont(new Font(labelFont.getName(), Font.PLAIN, 16)); // Example: set font size 16
            timeLabel.setFont(new Font(labelFont.getName(), Font.PLAIN, 16)); // Example: set font size 16
            confirmationLabel.setFont(new Font(labelFont.getName(), Font.PLAIN, 16)); // Example: set font size 16

            // TextFields
            dateTextField = new JTextField();
            dateTextField.setPreferredSize(new Dimension(300, 30));
            timeTextField = new JTextField();
            timeTextField.setPreferredSize(new Dimension(300, 30));
            confirmationTextField = new JTextField();
            confirmationTextField.setPreferredSize(new Dimension(300, 30));

            // Finish Button
            finishButton = new JButton("Finish");

            // Set preferred size for the button
            finishButton.setPreferredSize(new Dimension(150, 40));

            // Add components to the panel using GridBagConstraints
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.gridy = 0;
            gbc.anchor = GridBagConstraints.WEST;
            gbc.insets = new Insets(10, 10, 5, 5);
            panel.add(dateLabel, gbc);

            gbc.gridx = 1;
            gbc.insets = new Insets(10, 5, 5, 10);
            panel.add(dateTextField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 1;
            panel.add(timeLabel, gbc);

            gbc.gridx = 1;
            panel.add(timeTextField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 2;
            panel.add(confirmationLabel, gbc);

            gbc.gridx = 1;
            panel.add(confirmationTextField, gbc);

            gbc.gridx = 0;
            gbc.gridy = 3;
            gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.CENTER;
            panel.add(finishButton, gbc);

            finishButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    // Handle the submission logic here
                    String date = dateTextField.getText();
                    String time = timeTextField.getText();
                    String confirmationMessage = confirmationTextField.getText();

                    // Insert the appointment data into the database
                    insertAppointmentData(date, time, confirmationMessage);

                    // Show a confirmation message
                    String message = "Appointment Confirmed!\nDate: " + date + "\nTime: " + time +
                            "\nConfirmation Message: " + confirmationMessage;
                    JOptionPane.showMessageDialog(frame, message, "Appointment Confirmed", JOptionPane.INFORMATION_MESSAGE);
                }
            });
        }

        public JPanel getPanel() {
            return panel;
        }
    }


    // Insert the patient data into the database
    private void insertPatientData(String name, String age, String contact, String problem) {
        try {
            // Insert data into the patients table
            String insertQuery = "INSERT INTO patient (name, age, contact, problem) VALUES (?, ?, ?, ?)";
            try (PreparedStatement preparedStatement = connection.prepareStatement(insertQuery)) {
                preparedStatement.setString(1, name);
                preparedStatement.setString(2, age);
                preparedStatement.setString(3, contact);
                preparedStatement.setString(4, problem);
                preparedStatement.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error inserting patient data into the database", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Insert the doctor data into the database
    private void insertDoctorData(String name, String specialist) {
        try {
            // Insert data into the doctors table
            String insertQuery = "INSERT INTO doctor (name, specialist) VALUES (?, ?)";
            try (PreparedStatement preparedStatement = connection.prepareStatement(insertQuery)) {
                preparedStatement.setString(1, name);
                preparedStatement.setString(2, specialist);
                preparedStatement.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error inserting doctor data into the database", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Insert the appointment data into the database
    private void insertAppointmentData(String date, String time, String confirmationMessage) {
        try {
            // Insert data into the appointments table
            String insertQuery = "INSERT INTO appointment (date, time, confirmationMessage) VALUES (?, ?, ?)";
            try (PreparedStatement preparedStatement = connection.prepareStatement(insertQuery)) {
                preparedStatement.setString(1, date);
                preparedStatement.setString(2, time);
                preparedStatement.setString(3, confirmationMessage);
                preparedStatement.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Error inserting appointment data into the database", "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Run the GUI in the Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> new RegistrationForm());
    }
}