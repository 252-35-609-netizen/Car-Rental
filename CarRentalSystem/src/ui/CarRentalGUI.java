package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import model.Vehicle;
import model.Car;
import model.Bike;
import service.RentalService;

public class CarRentalGUI extends JFrame {
    private JTextField txtId;
    private JTextField txtModel;
    private JTextField txtRate;
    private JTextField txtExtra;
    private JComboBox<String> cmbType;
    private JLabel lblExtra;
    private JTable vehicleTable;
    private DefaultTableModel tableModel;
    private RentalService rentalService;

    public CarRentalGUI() {
        rentalService = new RentalService();

        setTitle("Car Rental System");
        setSize(1100, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));

        JLabel heading = new JLabel("CAR RENTAL SYSTEM", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        mainPanel.add(heading, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 15));
        formPanel.setBorder(BorderFactory.createTitledBorder("Vehicle Information"));

        formPanel.add(new JLabel("Vehicle ID:"));
        txtId = new JTextField();
        formPanel.add(txtId);

        formPanel.add(new JLabel("Vehicle Type:"));
        cmbType = new JComboBox<>(new String[] {"Car", "Bike"});
        formPanel.add(cmbType);

        formPanel.add(new JLabel("Model:"));
        txtModel = new JTextField();
        formPanel.add(txtModel);

        formPanel.add(new JLabel("Rate Per Day (Tk):"));
        txtRate = new JTextField();
        formPanel.add(txtRate);

        lblExtra = new JLabel("Seats:");
        formPanel.add(lblExtra);
        txtExtra = new JTextField();
        formPanel.add(txtExtra);

        String[] columns = {"ID", "Type", "Model", "Rate/Day", "Seats/CC", "Status", "Rented By"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        vehicleTable = new JTable(tableModel);
        vehicleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(vehicleTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Vehicle Records"));

        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        formPanel.setPreferredSize(new Dimension(350, 0));
        centerPanel.add(formPanel, BorderLayout.WEST);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 7, 10, 10));
        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnSearch = new JButton("Search");
        JButton btnRent = new JButton("Rent");
        JButton btnReturn = new JButton("Return");
        JButton btnClear = new JButton("Clear");
        buttonPanel.add(btnAdd);
        buttonPanel.add(btnUpdate);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnRent);
        buttonPanel.add(btnReturn);
        buttonPanel.add(btnClear);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        btnAdd.addActionListener(e -> addVehicle());
        btnUpdate.addActionListener(e -> updateVehicle());
        btnDelete.addActionListener(e -> deleteVehicle());
        btnSearch.addActionListener(e -> searchVehicle());
        btnRent.addActionListener(e -> rentVehicle());
        btnReturn.addActionListener(e -> returnVehicle());
        btnClear.addActionListener(e -> clearFields());

        cmbType.addActionListener(e -> {
            if (cmbType.getSelectedItem().equals("Car")) {
                lblExtra.setText("Seats:");
            } else {
                lblExtra.setText("Engine CC:");
            }
        });

        vehicleTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedVehicle();
            }
        });

        setVisible(true);
    }

    private void addVehicle() {
        if (!validateFields()) {
            return;
        }
        String id = txtId.getText().trim();
        String model = txtModel.getText().trim();
        double rate = Double.parseDouble(txtRate.getText().trim());
        int extra = Integer.parseInt(txtExtra.getText().trim());

        Vehicle vehicle;
        if (cmbType.getSelectedItem().equals("Car")) {
            vehicle = new Car(id, model, rate, extra);
        } else {
            vehicle = new Bike(id, model, rate, extra);
        }

        if (rentalService.addVehicle(vehicle)) {
            refreshTable();
            showMessage("Vehicle added successfully!");
            clearFields();
        } else {
            showMessage("Vehicle ID already exists!");
        }
    }

    private void updateVehicle() {
        if (!validateFields()) {
            return;
        }
        Vehicle vehicle = findVehicle();
        if (vehicle == null) {
            return;
        }
        if (!vehicle.getType().equals(cmbType.getSelectedItem())) {
            showMessage("Vehicle type cannot be changed.");
            return;
        }
        vehicle.setModelName(txtModel.getText().trim());
        vehicle.setRatePerDay(Double.parseDouble(txtRate.getText().trim()));
        vehicle.setExtra(Integer.parseInt(txtExtra.getText().trim()));
        refreshTable();
        showMessage("Vehicle updated successfully!");
        clearFields();
    }

    private void deleteVehicle() {
        Vehicle vehicle = findVehicle();
        if (vehicle == null) {
            return;
        }
        if (vehicle.isRented()) {
            showMessage("A rented vehicle cannot be deleted.");
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this vehicle?",
                "Delete Confirmation", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            rentalService.deleteVehicle(vehicle);
            refreshTable();
            showMessage("Vehicle deleted successfully!");
            clearFields();
        }
    }

    private void searchVehicle() {
        Vehicle vehicle = findVehicle();
        if (vehicle != null) {
            fillFields(vehicle);
            showMessage("Vehicle found!");
        }
    }

    private void rentVehicle() {
        Vehicle vehicle = findVehicle();
        if (vehicle == null) {
            return;
        }
        if (vehicle.isRented()) {
            showMessage("This vehicle is already rented.");
            return;
        }
        String renter = JOptionPane.showInputDialog(this, "Customer name:");
        if (renter == null) {
            return;
        }
        if (renter.trim().isEmpty()) {
            showMessage("Customer name cannot be empty.");
            return;
        }
        String daysText = JOptionPane.showInputDialog(this, "Number of days:");
        if (daysText == null) {
            return;
        }
        try {
            int days = Integer.parseInt(daysText.trim());
            if (days <= 0) {
                showMessage("Days must be more than 0.");
                return;
            }
            double bill = vehicle.calculateBill(days);
            int choice = JOptionPane.showConfirmDialog(this,
                    "Total bill: Tk " + bill + "\nConfirm rent?",
                    "Rent Confirmation", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                vehicle.rentTo(renter.trim());
                refreshTable();
                showMessage("Vehicle rented successfully!");
                clearFields();
            }
        } catch (NumberFormatException ex) {
            showMessage("Please enter a valid number of days.");
        }
    }

    private void returnVehicle() {
        Vehicle vehicle = findVehicle();
        if (vehicle == null) {
            return;
        }
        if (!vehicle.isRented()) {
            showMessage("This vehicle is not rented.");
            return;
        }
        vehicle.giveBack();
        refreshTable();
        showMessage("Vehicle returned successfully!");
        clearFields();
    }

    private Vehicle findVehicle() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            showMessage("Please enter Vehicle ID.");
            return null;
        }
        Vehicle vehicle = rentalService.searchVehicle(id);
        if (vehicle == null) {
            showMessage("Vehicle not found!");
        }
        return vehicle;
    }

    private boolean validateFields() {
        if (txtId.getText().trim().isEmpty() || txtModel.getText().trim().isEmpty()
                || txtRate.getText().trim().isEmpty() || txtExtra.getText().trim().isEmpty()) {
            showMessage("Please fill in all fields.");
            return false;
        }
        try {
            double rate = Double.parseDouble(txtRate.getText().trim());
            int extra = Integer.parseInt(txtExtra.getText().trim());
            if (rate <= 0 || extra <= 0) {
                showMessage("Numbers must be more than 0.");
                return false;
            }
        } catch (NumberFormatException ex) {
            showMessage("Please enter valid numbers.");
            return false;
        }
        return true;
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Vehicle v : rentalService.getAllVehicles()) {
            Object[] row = {
                v.getVehicleId(),
                v.getType(),
                v.getModelName(),
                v.getRatePerDay(),
                v.getExtra(),
                v.isRented() ? "Rented" : "Available",
                v.getRenterName()
            };
            tableModel.addRow(row);
        }
    }

    private void loadSelectedVehicle() {
        int row = vehicleTable.getSelectedRow();
        if (row >= 0) {
            String id = tableModel.getValueAt(row, 0).toString();
            fillFields(rentalService.searchVehicle(id));
        }
    }

    private void fillFields(Vehicle vehicle) {
        txtId.setText(vehicle.getVehicleId());
        cmbType.setSelectedItem(vehicle.getType());
        txtModel.setText(vehicle.getModelName());
        txtRate.setText(String.valueOf(vehicle.getRatePerDay()));
        txtExtra.setText(String.valueOf(vehicle.getExtra()));
    }

    private void clearFields() {
        txtId.setText("");
        txtModel.setText("");
        txtRate.setText("");
        txtExtra.setText("");
        cmbType.setSelectedIndex(0);
        vehicleTable.clearSelection();
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message);
    }
}
