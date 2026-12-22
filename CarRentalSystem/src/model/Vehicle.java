package model;

public abstract class Vehicle {
    private String vehicleId;
    private String modelName;
    private double ratePerDay;
    private String renterName;

    public Vehicle(String vehicleId, String modelName, double ratePerDay) {
        this.vehicleId = vehicleId;
        this.modelName = modelName;
        this.ratePerDay = ratePerDay;
        this.renterName = "";
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public String getModelName() {
        return modelName;
    }

    public double getRatePerDay() {
        return ratePerDay;
    }

    public String getRenterName() {
        return renterName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public void setRatePerDay(double ratePerDay) {
        this.ratePerDay = ratePerDay;
    }

    public boolean isRented() {
        return !renterName.isEmpty();
    }

    public void rentTo(String renterName) {
        this.renterName = renterName;
    }

    public void giveBack() {
        this.renterName = "";
    }

    public abstract String getType();

    public abstract int getExtra();

    public abstract void setExtra(int extra);

    public abstract double calculateBill(int days);
}
