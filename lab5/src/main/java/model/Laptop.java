package model;

import exceptions.InvalidDataException;
import exceptions.InvalidPriceException;
import io.CsvColumn;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.time.Year;
import java.util.Objects;

@Entity
@Table(name = "laptop")
public class Laptop implements Comparable<Laptop>, Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CsvColumn(name = "model", order = 2)
    @Column(nullable = false, length = 100)
    private String model;

    @CsvColumn(name = "marka", order = 1)
    @Column(nullable = false, length = 50)
    private String brand;

    @CsvColumn(name = "stan", order = 3)
    @Enumerated(EnumType.STRING)
    @Column(name = "laptop_condition", nullable = false, length = 20)
    private LaptopCondition condition;

    @CsvColumn(name = "rok", order = 4)
    @Column(name = "production_year", nullable = false)
    private int year;

    @CsvColumn(name = "cena", order = 5)
    @Column(nullable = false)
    private double price;

    @CsvColumn(name = "ram_gb", order = 6)
    @Column(name = "ram_gb")
    private int ramGb;

    @CsvColumn(name = "procesor", order = 7)
    private String processor;

    @CsvColumn(name = "bateria", order = 8)
    @Column(name = "battery_health")
    private int batteryHealth;

    @CsvColumn(name = "nr_seryjny", order = 9)
    @Column(name = "serial_number", length = 50)
    private String serialNumber;

    @ManyToOne(optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    protected Laptop() {
    }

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

    public void validate() throws InvalidDataException, InvalidPriceException {
        new Laptop(model, brand, condition, year, price, ramGb, processor, batteryHealth, serialNumber);
        this.model = model.trim();
        this.brand = brand.trim();
    }

    @Serial
    private void writeObject(ObjectOutputStream out) throws IOException {
        out.writeObject(model);
        out.writeObject(brand);
        out.writeObject(condition);
        out.writeInt(year);
        out.writeDouble(price);
        out.writeInt(ramGb);
        out.writeObject(processor);
        out.writeInt(batteryHealth);
        out.writeObject(serialNumber);
    }

    @Serial
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        model = (String) in.readObject();
        brand = (String) in.readObject();
        condition = (LaptopCondition) in.readObject();
        year = in.readInt();
        price = in.readDouble();
        ramGb = in.readInt();
        processor = (String) in.readObject();
        batteryHealth = in.readInt();
        serialNumber = (String) in.readObject();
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

    public Long getId() { return id; }
    public String getModel() { return model; }
    public String getBrand() { return brand; }
    public LaptopCondition getCondition() { return condition; }
    public int getYear() { return year; }
    public double getPrice() { return price; }
    public int getRamGb() { return ramGb; }
    public String getProcessor() { return processor; }
    public int getBatteryHealth() { return batteryHealth; }
    public String getSerialNumber() { return serialNumber; }
    public Branch getBranch() { return branch; }

    void setBranch(Branch branch) { this.branch = branch; }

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
