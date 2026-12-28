import java.util.Objects;

public class Laptop implements Comparable<Laptop> {
    private String model;
    private String brand;
    private LaptopCondition condition;
    private int year;
    private double price;

    private int ramGb;
    private String processor;
    private int batteryHealth;
    private String serialNumber;

    public Laptop(String model, String brand, LaptopCondition condition, int year, double price) {
        this.model = model;
        this.brand = brand;
        this.condition = condition;
        this.year = year;
        this.price = price;
    }

    public Laptop(String model, String brand, LaptopCondition condition, int year, double price,
                  int ramGb, String processor, int batteryHealth, String serialNumber) {
        this(model, brand, condition, year, price);
        this.ramGb = ramGb;
        this.processor = processor;
        this.batteryHealth = batteryHealth;
        this.serialNumber = serialNumber;
    }

    public void print() {
        System.out.println(this);
    }

    @Override
    public String toString() {
        return String.format("%s %s | stan: %s | rok: %d | cena: %.2f zł | RAM: %d GB | CPU: %s | bateria: %d%% | S/N: %s",
                brand, model, condition, year, price, ramGb, processor, batteryHealth, serialNumber);
    }

    @Override
    public int compareTo(Laptop other) {
        int result = this.model.compareTo(other.model);
        if (result != 0) {
            return result;
        }
        result = this.brand.compareTo(other.brand);
        if (result != 0) {
            return result;
        }
        return Integer.compare(this.year, other.year);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Laptop)) return false;
        return compareTo((Laptop) o) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(model, brand, year);
    }

    public String getModel() { return model; }
    public String getBrand() { return brand; }
    public LaptopCondition getCondition() { return condition; }
    public int getYear() { return year; }
    public double getPrice() { return price; }
    public int getRamGb() { return ramGb; }
    public String getProcessor() { return processor; }
    public int getBatteryHealth() { return batteryHealth; }
    public String getSerialNumber() { return serialNumber; }

    public void setCondition(LaptopCondition condition) { this.condition = condition; }
    public void setYear(int year) { this.year = year; }
    public void setPrice(double price) { this.price = price; }
}
