package facade;

import exceptions.AuthenticationException;
import exceptions.BranchFullException;
import exceptions.BranchNotFoundException;
import exceptions.DuplicateBranchException;
import exceptions.DuplicateLaptopException;
import exceptions.InvalidDataException;
import exceptions.InvalidPriceException;
import exceptions.LaptopNotAvailableException;
import exceptions.LaptopNotFoundException;
import model.Branch;
import model.ContactRequest;
import model.Laptop;
import model.LaptopCondition;
import model.StoreManager;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class StoreFacade {
    private final StoreManager manager;

    private final Map<String, String> passwords = Map.of("admin", "admin", "klient", "klient");
    private final Map<String, Role> roles = Map.of("admin", Role.ADMIN, "klient", Role.CLIENT);

    public StoreFacade(StoreManager manager) {
        this.manager = manager;
    }

    public Role login(String user, String password) throws AuthenticationException {
        if (user == null || password == null || !password.equals(passwords.get(user))) {
            throw new AuthenticationException("Niepoprawny login lub hasło");
        }
        return roles.get(user);
    }

    public List<Branch> getBranches() {
        return manager.getBranches();
    }

    public List<Laptop> getLaptops(Branch branch) {
        return branch == null ? List.of() : branch.getLaptopList();
    }

    public List<Laptop> filterLaptops(Branch branch, String text, LaptopCondition condition) {
        return branch == null ? List.of() : branch.filter(text, condition);
    }

    public List<Laptop> filterLaptops(Branch branch, String text, LaptopCondition condition, boolean sortByPrice) {
        List<Laptop> result = new ArrayList<>(filterLaptops(branch, text, condition));
        if (sortByPrice) {
            result.sort(Comparator.comparingDouble(Laptop::getPrice));
        }
        return result;
    }

    public Laptop mostExpensive(Branch branch) throws BranchNotFoundException, LaptopNotFoundException {
        requireBranch(branch);
        return branch.max();
    }

    public void sortBranchesByLoad() {
        manager.sortBranchesByLoad();
    }

    public Branch addBranch(String name, int capacity) throws DuplicateBranchException, InvalidDataException {
        return manager.addBranch(name, capacity);
    }

    public void removeBranch(Branch branch) throws BranchNotFoundException {
        manager.removeBranch(branch);
    }

    public Laptop addLaptop(Branch branch, String model, String brand, LaptopCondition condition,
                            int year, double price, int ramGb, String processor,
                            int batteryHealth, String serialNumber)
            throws InvalidDataException, InvalidPriceException, DuplicateLaptopException,
            BranchFullException, BranchNotFoundException {
        requireBranch(branch);
        Laptop laptop = new Laptop(model, brand, condition, year, price,
                ramGb, processor, batteryHealth, serialNumber);
        branch.addLaptop(laptop);
        return laptop;
    }

    public void removeLaptop(Branch branch, Laptop laptop) throws LaptopNotFoundException, BranchNotFoundException {
        requireBranch(branch);
        branch.removeLaptop(laptop);
    }

    public void changeCondition(Branch branch, Laptop laptop, LaptopCondition condition)
            throws LaptopNotFoundException, InvalidDataException, BranchNotFoundException {
        requireBranch(branch);
        branch.changeCondition(laptop, condition);
    }

    public void changePrice(Branch branch, Laptop laptop, double price)
            throws LaptopNotFoundException, InvalidPriceException, BranchNotFoundException {
        requireBranch(branch);
        branch.changePrice(laptop, price);
    }

    public List<ContactRequest> getContactRequests() {
        return manager.getContactRequests();
    }

    public void closeContactRequest(ContactRequest request) {
        manager.removeContactRequest(request);
    }

    public void reserveLaptop(Branch branch, Laptop laptop)
            throws LaptopNotFoundException, LaptopNotAvailableException, BranchNotFoundException {
        requireBranch(branch);
        branch.reserveLaptop(laptop);
    }

    public ContactRequest requestContact(Branch branch, Laptop laptop, String customer,
                                         String contact, String message)
            throws InvalidDataException, LaptopNotFoundException, BranchNotFoundException {
        requireBranch(branch);
        if (laptop == null || !branch.getLaptopList().contains(laptop)) {
            throw new LaptopNotFoundException("Wybierz laptop z oddziału " + branch.getBranchName());
        }
        if (customer == null || customer.isBlank() || contact == null || contact.isBlank()) {
            throw new InvalidDataException("Podaj imię i dane kontaktowe (telefon lub e-mail)");
        }
        ContactRequest request = new ContactRequest(customer.trim(), contact.trim(),
                branch.getBranchName(), laptop, message == null ? "" : message.trim(), LocalDateTime.now());
        manager.addContactRequest(request);
        return request;
    }

    private void requireBranch(Branch branch) throws BranchNotFoundException {
        if (branch == null || !manager.getBranches().contains(branch)) {
            throw new BranchNotFoundException("Najpierw wybierz oddział");
        }
    }
}
