package model;

import exceptions.BranchFullException;
import exceptions.DuplicateLaptopException;
import exceptions.InvalidDataException;
import exceptions.InvalidPriceException;
import exceptions.LaptopNotAvailableException;
import exceptions.LaptopNotFoundException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Branch {
    private final String branchName;
    private final List<Laptop> laptopList = new ArrayList<>();
    private final int maxCapacity;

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
    }

    public void removeLaptop(Laptop laptop) throws LaptopNotFoundException {
        if (!laptopList.remove(laptop)) {
            throw new LaptopNotFoundException("Nie znaleziono laptopa " + laptop.getModel()
                    + " w oddziale " + branchName);
        }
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
    public String getBranchName() { return branchName; }
    public int getMaxCapacity() { return maxCapacity; }

    public List<Laptop> getLaptopList() { return Collections.unmodifiableList(laptopList); }

    @Override
    public String toString() {
        return branchName;
    }
}
