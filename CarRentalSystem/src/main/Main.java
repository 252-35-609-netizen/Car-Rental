package main;

import javax.swing.SwingUtilities;
import ui.CarRentalGUI;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new CarRentalGUI();
        });
    }
}
