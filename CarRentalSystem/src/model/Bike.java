package model;

public class Bike extends Vehicle {
    private int engineCc;

    public Bike(String vehicleId, String modelName, double ratePerDay, int engineCc) {
        super(vehicleId, modelName, ratePerDay);
        this.engineCc = engineCc;
    }

    @Override
    public String getType() {
        return "Bike";
    }

    @Override
    public int getExtra() {
        return engineCc;
    }

    @Override
    public void setExtra(int extra) {
        engineCc = extra;
    }

    @Override
    public double calculateBill(int days) {
        return getRatePerDay() * days;
    }
}
