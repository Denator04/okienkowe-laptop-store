package model;

import exceptions.BranchFullException;
import exceptions.DuplicateLaptopException;
import exceptions.InvalidDataException;
import exceptions.InvalidPriceException;
import exceptions.LaptopNotAvailableException;
import exceptions.LaptopNotFoundException;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Entity
@Table(name = "branch")
public class Branch implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "branch_name", nullable = false, unique = true, length = 100)
    private String branchName;

    @Column(name = "max_capacity", nullable = false)
    private int maxCapacity;

    @OneToMany(mappedBy = "branch", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<Laptop> laptopList = new ArrayList<>();

    @Transient
    private long ratingCount;

    @Transient
    private Double ratingAverage;

    protected Branch() {
    }

    public Branch(String branchName, int maxCapacity) throws InvalidDataException {
        if (branchName == null || branchName.isBlank()) {
            throw new InvalidDataException("Nazwa oddziału nie może być pusta");
        }
        if (maxCapacity <= 0) {
            throw new InvalidDataException("Pojemność oddziału musi być dodatnia");
        }
        this.branchName = branchName.trim();
        this.maxCapacity = maxCapacity;
    }

    public void addLaptop(Laptop laptop) throws DuplicateLaptopException, BranchFullException {
        for (Laptop l : laptopList) {
            if (l.compareTo(laptop) == 0) {
                throw new DuplicateLaptopException("Laptop " + laptop.getBrand() + " " + laptop.getModel()
                        + " (" + laptop.getYear() + ") już istnieje w oddziale " + branchName);
            }
        }
        if (isFull()) {
            throw new BranchFullException("Oddział " + branchName + " jest pełny ("
                    + maxCapacity + " szt.). Nie można dodać: " + laptop.getModel());
        }
        laptopList.add(laptop);
        laptop.setBranch(this);
    }

    public void removeLaptop(Laptop laptop) throws LaptopNotFoundException {
        if (!laptopList.remove(laptop)) {
            throw new LaptopNotFoundException("Nie znaleziono laptopa " + laptop.getModel()
                    + " w oddziale " + branchName);
        }
    }

    public void clearLaptops() {
        laptopList.clear();
    }

    public void changeCondition(Laptop laptop, LaptopCondition condition)
            throws LaptopNotFoundException, InvalidDataException {
        requireLaptop(laptop);
        laptop.setCondition(condition);
    }

    public void changePrice(Laptop laptop, double price)
            throws LaptopNotFoundException, InvalidPriceException {
        requireLaptop(laptop);
        laptop.setPrice(price);
    }

    public void reserveLaptop(Laptop laptop)
            throws LaptopNotFoundException, LaptopNotAvailableException {
        requireLaptop(laptop);
        if (laptop.getCondition() != LaptopCondition.WORKING) {
            throw new LaptopNotAvailableException("Nie można zarezerwować laptopa w stanie: "
                    + laptop.getCondition());
        }
        try {
            laptop.setCondition(LaptopCondition.RESERVED);
        } catch (InvalidDataException e) {
        }
    }

    private void requireLaptop(Laptop laptop) throws LaptopNotFoundException {
        if (laptop == null || !laptopList.contains(laptop)) {
            throw new LaptopNotFoundException("Brak laptopa w oddziale " + branchName);
        }
    }

    public List<Laptop> filter(String text, LaptopCondition condition) {
        List<Laptop> result = new ArrayList<>();
        for (Laptop l : laptopList) {
            if (l.matches(text) && (condition == null || l.getCondition() == condition)) {
                result.add(l);
            }
        }
        return result;
    }

    public int countByCondition(LaptopCondition condition) {
        int count = 0;
        for (Laptop l : laptopList) {
            if (l.getCondition() == condition) {
                count++;
            }
        }
        return count;
    }

    public List<Laptop> sortByName() {
        List<Laptop> sorted = new ArrayList<>(laptopList);
        Collections.sort(sorted);
        return sorted;
    }

    public List<Laptop> sortByPrice() {
        List<Laptop> sorted = new ArrayList<>(laptopList);
        sorted.sort(Comparator.comparingDouble(Laptop::getPrice));
        return sorted;
    }

    public Laptop max() throws LaptopNotFoundException {
        if (laptopList.isEmpty()) {
            throw new LaptopNotFoundException("Oddział " + branchName + " nie ma żadnych laptopów");
        }
        return Collections.max(laptopList, Comparator.comparingDouble(Laptop::getPrice));
    }

    public double totalValue() {
        double sum = 0;
        for (Laptop l : laptopList) {
            sum += l.getPrice();
        }
        return sum;
    }

    public double fillPercent() {
        return 100.0 * laptopList.size() / maxCapacity;
    }

    public boolean isFull() { return laptopList.size() >= maxCapacity; }
    public boolean isEmpty() { return laptopList.isEmpty(); }
    public int getLaptopCount() { return laptopList.size(); }
    public Long getId() { return id; }
    public String getBranchName() { return branchName; }
    public int getMaxCapacity() { return maxCapacity; }

    public List<Laptop> getLaptopList() { return Collections.unmodifiableList(laptopList); }

    public long getRatingCount() { return ratingCount; }
    public Double getRatingAverage() { return ratingAverage; }

    public void setRatingStats(long count, Double average) {
        this.ratingCount = count;
        this.ratingAverage = average;
    }

    @Serial
    private void writeObject(ObjectOutputStream out) throws IOException {
        out.writeObject(branchName);
        out.writeInt(maxCapacity);
        out.writeObject(new ArrayList<>(laptopList));
    }

    @Serial
    @SuppressWarnings("unchecked")
    private void readObject(ObjectInputStream in) throws IOException, ClassNotFoundException {
        branchName = (String) in.readObject();
        maxCapacity = in.readInt();
        laptopList = (List<Laptop>) in.readObject();
        for (Laptop l : laptopList) {
            l.setBranch(this);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Branch other)) return false;
        return branchName.equalsIgnoreCase(other.branchName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(branchName.toLowerCase(Locale.ROOT));
    }

    @Override
    public String toString() {
        return branchName;
    }
}
