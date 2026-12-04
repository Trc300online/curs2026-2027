package cat.politecnicllevant.holaspring.model;

public class Car {
    private int id;
    private String model;
    private int wheels;

    public Car(int id, String model, int wheels) {
        this.id = id;
        this.model = model;
        this.wheels = wheels;
    }

    public int getId() {
        return id;
    }

    public String getModel() {
        return model;
    }

    public int getWheels() {
        return wheels;
    }

    public void setId(int id) {
        this.id = id;
    }
}
