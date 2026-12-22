package model;

public class Car extends Vehicle {
    private int seats;

    public Car(String vehicleId, String modelName, double ratePerDay, int seats) {
        super(vehicleId, modelName, ratePerDay);
        this.seats = seats;
    }

    @Override
    public String getType() {
        return "Car";
    }

    @Override
    public int getExtra() {
        return seats;
    }

    @Override
    public void setExtra(int extra) {
        seats = extra;
    }

    @Override
    public double calculateBill(int days) {
        return getRatePerDay() * days + 500;
    }
}
