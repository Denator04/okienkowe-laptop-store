import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Branch {
    private String branchName;
    private List<Laptop> laptopList;
    private int maxCapacity;

    public Branch(String branchName, int maxCapacity) {
        this.branchName = branchName;
        this.maxCapacity = maxCapacity;
        this.laptopList = new ArrayList<>();
    }

    public boolean addLaptop(Laptop laptop) {
        for (Laptop l : laptopList) {
            if (l.compareTo(laptop) == 0) {
                System.out.println("Laptop " + laptop.getBrand() + " " + laptop.getModel()
                        + " (" + laptop.getYear() + ") już istnieje w oddziale " + branchName);
                return false;
            }
        }
        if (laptopList.size() >= maxCapacity) {
            System.err.println("Oddział " + branchName + " jest pełny! Nie można dodać: " + laptop.getModel());
            return false;
        }
        laptopList.add(laptop);
        return true;
    }

    public boolean removeLaptop(Laptop laptop) {
        if (laptopList.remove(laptop)) {
            System.out.println("Usunięto (utylizacja/zwrot): " + laptop.getModel());
            return true;
        }
        System.out.println("Nie znaleziono laptopa: " + laptop.getModel());
        return false;
    }

    public boolean sellLaptop(Laptop laptop) {
        if (laptopList.remove(laptop)) {
            System.out.println("Sprzedano/przeniesiono: " + laptop.getModel() + " za " + laptop.getPrice() + " zł");
            return true;
        }
        System.out.println("Nie znaleziono laptopa: " + laptop.getModel());
        return false;
    }

    public void changeCondition(Laptop laptop, LaptopCondition condition) {
        if (laptopList.contains(laptop)) {
            laptop.setCondition(condition);
        } else {
            System.out.println("Brak laptopa w oddziale: " + laptop.getModel());
        }
    }

    public void changeYear(Laptop laptop, int year) {
        if (laptopList.contains(laptop)) {
            laptop.setYear(year);
        } else {
            System.out.println("Brak laptopa w oddziale: " + laptop.getModel());
        }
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

    public Laptop search(String model) {
        Comparator<Laptop> byModel = Comparator.comparing(Laptop::getModel);
        Laptop key = new Laptop(model, "", null, 0, 0);
        for (Laptop l : laptopList) {
            if (byModel.compare(l, key) == 0) {
                return l;
            }
        }
        return null;
    }

    public List<Laptop> searchPartial(String text) {
        List<Laptop> result = new ArrayList<>();
        String t = text.toLowerCase();
        for (Laptop l : laptopList) {
            if (l.getModel().toLowerCase().contains(t) || l.getBrand().toLowerCase().contains(t)) {
                result.add(l);
            }
        }
        return result;
    }

    public void summary() {
        System.out.println("=== Oddział: " + branchName + " (" + laptopList.size() + "/" + maxCapacity + ") ===");
        for (Laptop l : laptopList) {
            l.print();
        }
    }

    public Laptop max() {
        if (laptopList.isEmpty()) {
            return null;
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

    public boolean isEmpty() { return laptopList.isEmpty(); }
    public String getBranchName() { return branchName; }
    public List<Laptop> getLaptopList() { return laptopList; }
    public int getMaxCapacity() { return maxCapacity; }
}
