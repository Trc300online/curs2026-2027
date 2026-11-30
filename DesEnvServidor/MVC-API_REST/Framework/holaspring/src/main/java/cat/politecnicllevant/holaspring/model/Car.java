package cat.politecnicllevant.holaspring.model;

public class Car {
    private String model;
    private int wheels;

    public Car(String model, int wheels) {
        this.model = model;
        this.wheels = wheels;
    }

    public String getModel() {
        return model;
    }

    public int getWheels() {
        return wheels;
    }
}
