package service;

import java.util.ArrayList;
import model.Vehicle;

public class RentalService {
    private ArrayList<Vehicle> vehicles = new ArrayList<>();

    public boolean addVehicle(Vehicle vehicle) {
        if (searchVehicle(vehicle.getVehicleId()) != null) {
            return false;
        }
        vehicles.add(vehicle);
        return true;
    }

    public ArrayList<Vehicle> getAllVehicles() {
        return vehicles;
    }

    public Vehicle searchVehicle(String id) {
        for (Vehicle v : vehicles) {
            if (v.getVehicleId().equalsIgnoreCase(id)) {
                return v;
            }
        }
        return null;
    }

    public void deleteVehicle(Vehicle vehicle) {
        vehicles.remove(vehicle);
    }
}
