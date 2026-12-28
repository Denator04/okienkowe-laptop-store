import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StoreManager {
    private Map<String, Branch> branches = new LinkedHashMap<>();

    public void addBranch(String name, int capacity) {
        if (branches.containsKey(name)) {
            System.out.println("Oddział " + name + " już istnieje");
            return;
        }
        branches.put(name, new Branch(name, capacity));
    }

    public void removeBranch(String name) {
        if (branches.remove(name) == null) {
            System.out.println("Brak oddziału: " + name);
        }
    }

    public Branch getBranch(String name) {
        return branches.get(name);
    }

    public List<Branch> findEmpty() {
        List<Branch> empty = new ArrayList<>();
        for (Branch b : branches.values()) {
            if (b.isEmpty()) {
                empty.add(b);
            }
        }
        return empty;
    }

    public void summary() {
        System.out.println("=== Podsumowanie sieci ===");
        for (Branch b : branches.values()) {
            System.out.printf("%s: %.1f%% zapełnienia%n", b.getBranchName(), b.fillPercent());
        }
    }

    public boolean transferLaptop(Laptop laptop, String fromBranch, String toBranch) {
        Branch from = branches.get(fromBranch);
        Branch to = branches.get(toBranch);
        if (from == null || to == null) {
            System.out.println("Nieprawidłowa nazwa oddziału");
            return false;
        }
        if (!from.getLaptopList().contains(laptop)) {
            System.out.println("Laptopa nie ma w oddziale " + fromBranch);
            return false;
        }
        if (to.addLaptop(laptop)) {
            from.sellLaptop(laptop);
            return true;
        }
        return false;
    }

    public double totalValue() {
        double sum = 0;
        for (Branch b : branches.values()) {
            sum += b.totalValue();
        }
        return sum;
    }

    public List<Laptop> finishTesting() {
        List<Laptop> updated = new ArrayList<>();
        for (Branch b : branches.values()) {
            for (Laptop l : b.getLaptopList()) {
                if (l.getCondition() == LaptopCondition.IN_TESTING) {
                    l.setPrice(l.getPrice() * 1.10);
                    l.setCondition(LaptopCondition.WORKING);
                    updated.add(l);
                }
            }
        }
        return updated;
    }
}
