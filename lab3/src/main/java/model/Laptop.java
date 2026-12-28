package model;

import exceptions.InvalidDataException;
import exceptions.InvalidPriceException;

import java.time.Year;
import java.util.Objects;

public class Laptop implements Comparable<Laptop> {
    private final String model;
    private final String brand;
    private LaptopCondition condition;
    private int year;
    private double price;

    private int ramGb;
    private String processor;
    private int batteryHealth;
    private String serialNumber;

    public Laptop(String model, String brand, LaptopCondition condition, int year, double price)
            throws InvalidPriceException, InvalidDataException {
        if (model == null || model.isBlank()) {
            throw new InvalidDataException("Model nie może być pusty");
        }
        if (brand == null || brand.isBlank()) {
            throw new InvalidDataException("Marka nie może być pusta");
        }
        if (condition == null) {
            throw new InvalidDataException("Stan laptopa jest wymagany");
        }
        this.model = model.trim();
        this.brand = brand.trim();
        this.condition = condition;
        setYear(year);
        setPrice(price);
    }

    public Laptop(String model, String brand, LaptopCondition condition, int year, double price,
                  int ramGb, String processor, int batteryHealth, String serialNumber)
            throws InvalidPriceException, InvalidDataException {
        this(model, brand, condition, year, price);
        if (ramGb < 0) {
            throw new InvalidDataException("RAM nie może być ujemny");
        }
        if (batteryHealth < 0 || batteryHealth > 100) {
            throw new InvalidDataException("Kondycja baterii musi być w zakresie 0-100%");
        }
        this.ramGb = ramGb;
        this.processor = processor;
        this.batteryHealth = batteryHealth;
        this.serialNumber = serialNumber;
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

    public boolean matches(String text) {
        if (text == null || text.isBlank()) {
            return true;
        }
        String t = text.trim().toLowerCase();
        return model.toLowerCase().contains(t) || brand.toLowerCase().contains(t);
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

    public void setCondition(LaptopCondition condition) throws InvalidDataException {
        if (condition == null) {
            throw new InvalidDataException("Stan laptopa jest wymagany");
        }
        this.condition = condition;
    }

    public void setYear(int year) throws InvalidDataException {
        if (year < 1980 || year > Year.now().getValue()) {
            throw new InvalidDataException("Niepoprawny rok produkcji: " + year);
        }
        this.year = year;
    }

    public void setPrice(double price) throws InvalidPriceException {
        if (price <= 0 || Double.isNaN(price) || Double.isInfinite(price)) {
            throw new InvalidPriceException("Cena musi być dodatnia (podano: " + price + ")");
        }
        this.price = price;
    }
}
