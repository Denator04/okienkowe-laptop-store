package model;

import exceptions.BranchNotFoundException;
import exceptions.BranchFullException;
import exceptions.DuplicateBranchException;
import exceptions.DuplicateLaptopException;
import exceptions.InvalidDataException;
import exceptions.LaptopNotFoundException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class StoreManager {
    private final List<Branch> branches = new ArrayList<>();
    private final List<ContactRequest> contactRequests = new ArrayList<>();

    public Branch addBranch(String name, int capacity) throws DuplicateBranchException, InvalidDataException {
        if (name != null && findBranch(name.trim()) != null) {
            throw new DuplicateBranchException("Oddział " + name + " już istnieje");
        }
        Branch branch = new Branch(name, capacity);
        branches.add(branch);
        return branch;
    }

    public void removeBranch(Branch branch) throws BranchNotFoundException {
        if (!branches.remove(branch)) {
            throw new BranchNotFoundException("Brak oddziału: " + branch);
        }
    }

    public Branch getBranch(String name) throws BranchNotFoundException {
        Branch b = findBranch(name);
        if (b == null) {
            throw new BranchNotFoundException("Brak oddziału: " + name);
        }
        return b;
    }

    private Branch findBranch(String name) {
        for (Branch b : branches) {
            if (b.getBranchName().equalsIgnoreCase(name)) {
                return b;
            }
        }
        return null;
    }

    public void sortBranchesByLoad() {
        branches.sort(Comparator.comparingDouble(Branch::fillPercent).reversed());
    }

    public List<Branch> findEmpty() {
        List<Branch> empty = new ArrayList<>();
        for (Branch b : branches) {
            if (b.isEmpty()) {
                empty.add(b);
            }
        }
        return empty;
    }

    public void transferLaptop(Laptop laptop, Branch from, Branch to)
            throws LaptopNotFoundException, DuplicateLaptopException, BranchFullException {
        if (!from.getLaptopList().contains(laptop)) {
            throw new LaptopNotFoundException("Laptopa nie ma w oddziale " + from.getBranchName());
        }
        to.addLaptop(laptop);
        from.removeLaptop(laptop);
    }

    public double totalValue() {
        double sum = 0;
        for (Branch b : branches) {
            sum += b.totalValue();
        }
        return sum;
    }

    public void addContactRequest(ContactRequest request) {
        contactRequests.add(request);
    }

    public void removeContactRequest(ContactRequest request) {
        contactRequests.remove(request);
    }

    public List<Branch> getBranches() {
        return Collections.unmodifiableList(branches);
    }

    public List<ContactRequest> getContactRequests() {
        return Collections.unmodifiableList(contactRequests);
    }
}
