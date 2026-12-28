package facade;

import dao.BranchDao;
import dao.ContactRequestDao;
import dao.Database;
import dao.LaptopDao;
import dao.RatingDao;
import data.DataGenerator;
import exceptions.AuthenticationException;
import exceptions.BranchFullException;
import exceptions.BranchNotFoundException;
import exceptions.DataFileException;
import exceptions.DuplicateBranchException;
import exceptions.DuplicateLaptopException;
import exceptions.InvalidDataException;
import exceptions.InvalidPriceException;
import exceptions.LaptopNotAvailableException;
import exceptions.LaptopNotFoundException;
import exceptions.StoreException;
import io.BinaryStorage;
import io.CsvMapper;
import io.StoreSnapshot;
import model.Branch;
import model.ConditionStat;
import model.ContactRequest;
import model.Laptop;
import model.LaptopCondition;
import model.Rating;
import org.hibernate.Session;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class StoreFacade {
    private final Database db;
    private final CsvMapper<Laptop> laptopCsv = new CsvMapper<>(Laptop.class);
    private boolean sortByLoad;

    private final Map<String, String> passwords = Map.of("admin", "admin", "klient", "klient");
    private final Map<String, Role> roles = Map.of("admin", Role.ADMIN, "klient", Role.CLIENT);

    public StoreFacade(Database db) {
        this.db = db;
    }

    public boolean seedIfEmpty(DataGenerator generator) throws StoreException {
        return db.inTransaction(s -> {
            BranchDao branches = new BranchDao(s);
            if (branches.count() > 0) {
                return false;
            }
            List<Branch> list = generator.createBranches();
            for (Branch b : list) {
                branches.persist(b);
            }
            RatingDao ratings = new RatingDao(s);
            for (Rating r : generator.createRatings(list)) {
                ratings.persist(r);
            }
            return true;
        });
    }

    public Role login(String user, String password) throws AuthenticationException {
        if (user == null || password == null || !password.equals(passwords.get(user))) {
            throw new AuthenticationException("Niepoprawny login lub hasło");
        }
        return roles.get(user);
    }

    public List<Branch> getBranches() throws StoreException {
        return db.inTransaction(s -> new BranchDao(s).findAll(sortByLoad));
    }

    public Branch getBranch(Long id) throws StoreException {
        return db.inTransaction(s -> {
            Branch b = new BranchDao(s).findWithLaptops(id);
            if (b == null) {
                throw new BranchNotFoundException("Nie ma oddziału o id " + id);
            }
            return b;
        });
    }

    public Laptop getLaptop(Long id) throws StoreException {
        return db.inTransaction(s -> {
            Laptop l = new LaptopDao(s).findById(id);
            if (l == null) {
                throw new LaptopNotFoundException("Nie ma laptopa o id " + id);
            }
            return l;
        });
    }

    public List<Laptop> getLaptops(Branch branch) throws StoreException {
        return filterLaptops(branch, "", null, false);
    }

    public List<Laptop> filterLaptops(Branch branch, String text, LaptopCondition condition) throws StoreException {
        return filterLaptops(branch, text, condition, false);
    }

    public List<Laptop> filterLaptops(Branch branch, String text, LaptopCondition condition, boolean sortByPrice)
            throws StoreException {
        if (branch == null || branch.getId() == null) {
            return List.of();
        }
        return db.inTransaction(s -> new LaptopDao(s).filter(branch.getId(), text, condition, sortByPrice));
    }

    public Laptop mostExpensive(Branch branch) throws StoreException {
        return db.inTransaction(s -> {
            Branch b = managed(s, branch);
            Laptop max = new LaptopDao(s).mostExpensive(b.getId());
            if (max == null) {
                throw new LaptopNotFoundException("Oddział " + b.getBranchName() + " nie ma żadnych laptopów");
            }
            return max;
        });
    }

    public List<ConditionStat> conditionStats(Branch branch) throws StoreException {
        if (branch == null || branch.getId() == null) {
            return List.of();
        }
        return db.inTransaction(s -> new LaptopDao(s).countByCondition(branch.getId()));
    }

    public void sortBranchesByLoad() {
        sortByLoad = true;
    }

    public Branch addBranch(String name, int capacity) throws StoreException {
        return db.inTransaction(s -> {
            BranchDao dao = new BranchDao(s);
            if (name != null && dao.findByName(name) != null) {
                throw new DuplicateBranchException("Oddział " + name.trim() + " już istnieje");
            }
            Branch branch = new Branch(name, capacity);
            dao.persist(branch);
            return branch;
        });
    }

    public void removeBranch(Branch branch) throws StoreException {
        db.inTransaction(s -> {
            new BranchDao(s).remove(managed(s, branch));
            return null;
        });
    }

    public Laptop addLaptop(Branch branch, String model, String brand, LaptopCondition condition,
                            int year, double price, int ramGb, String processor,
                            int batteryHealth, String serialNumber)
            throws InvalidDataException, InvalidPriceException, DuplicateLaptopException,
            BranchFullException, BranchNotFoundException, StoreException {
        Laptop laptop = new Laptop(model, brand, condition, year, price,
                ramGb, processor, batteryHealth, serialNumber);
        return db.inTransaction(s -> {
            Branch b = managed(s, branch);
            b.addLaptop(laptop);
            s.persist(laptop);
            return laptop;
        });
    }

    public void removeLaptop(Branch branch, Laptop laptop) throws StoreException {
        db.inTransaction(s -> {
            Branch b = managed(s, branch);
            Laptop l = managed(s, b, laptop);
            new ContactRequestDao(s).deleteByLaptop(l);
            b.removeLaptop(l);
            return null;
        });
    }

    public void changeCondition(Branch branch, Laptop laptop, LaptopCondition condition) throws StoreException {
        db.inTransaction(s -> {
            Branch b = managed(s, branch);
            b.changeCondition(managed(s, b, laptop), condition);
            return null;
        });
    }

    public void changePrice(Branch branch, Laptop laptop, double price) throws StoreException {
        db.inTransaction(s -> {
            Branch b = managed(s, branch);
            b.changePrice(managed(s, b, laptop), price);
            return null;
        });
    }

    public List<ContactRequest> getContactRequests() throws StoreException {
        return db.inTransaction(s -> new ContactRequestDao(s).findAll());
    }

    public long countContactRequests() throws StoreException {
        return db.inTransaction(s -> new ContactRequestDao(s).count());
    }

    public void closeContactRequest(ContactRequest request) throws StoreException {
        if (request == null) {
            return;
        }
        db.inTransaction(s -> {
            new ContactRequestDao(s).deleteById(request.getId());
            return null;
        });
    }

    public List<Rating> getRatings(Branch branch) throws StoreException {
        return db.inTransaction(s -> new RatingDao(s).findByBranch(managed(s, branch).getId()));
    }

    public void reserveLaptop(Branch branch, Laptop laptop)
            throws LaptopNotFoundException, LaptopNotAvailableException, BranchNotFoundException, StoreException {
        db.inTransaction(s -> {
            Branch b = managed(s, branch);
            b.reserveLaptop(managed(s, b, laptop));
            return null;
        });
    }

    public ContactRequest requestContact(Branch branch, Laptop laptop, String customer,
                                         String contact, String message) throws StoreException {
        return db.inTransaction(s -> {
            Branch b = managed(s, branch);
            Laptop l = managed(s, b, laptop);
            if (customer == null || customer.isBlank() || contact == null || contact.isBlank()) {
                throw new InvalidDataException("Podaj imię i dane kontaktowe (telefon lub e-mail)");
            }
            ContactRequest request = new ContactRequest(customer.trim(), contact.trim(), l,
                    message == null ? "" : message.trim(), LocalDateTime.now());
            new ContactRequestDao(s).persist(request);
            return request;
        });
    }

    public Rating rateBranch(Branch branch, int score, String comment) throws StoreException {
        return db.inTransaction(s -> {
            Rating rating = new Rating(score, managed(s, branch), LocalDateTime.now(), comment);
            new RatingDao(s).persist(rating);
            return rating;
        });
    }

    public int saveBinary(Path file) throws StoreException {
        List<Branch> branches = db.inTransaction(s -> new BranchDao(s).findAll(false));
        BinaryStorage.save(branches, file);
        return branches.size();
    }

    public int loadBinary(Path file) throws StoreException {
        StoreSnapshot snapshot = BinaryStorage.load(file);
        return db.inTransaction(s -> {
            BranchDao dao = new BranchDao(s);
            dao.deleteAll();
            s.flush();
            for (Branch b : snapshot.branches()) {
                dao.persist(b);
            }
            return snapshot.branches().size();
        });
    }

    public int exportCsv(Branch branch, Path file) throws StoreException {
        List<Laptop> laptops = db.inTransaction(s -> new LaptopDao(s).findByBranch(managed(s, branch).getId()));
        laptopCsv.writeFile(laptops, file);
        return laptops.size();
    }

    public int importCsv(Branch branch, Path file) throws StoreException {
        List<Laptop> laptops = laptopCsv.readFile(file);
        for (int i = 0; i < laptops.size(); i++) {
            try {
                laptops.get(i).validate();
            } catch (StoreException e) {
                throw new DataFileException("Wiersz " + (i + 2) + " pliku CSV: " + e.getMessage(), e);
            }
        }
        return db.inTransaction(s -> {
            Branch b = managed(s, branch);
            new ContactRequestDao(s).deleteByBranch(b);
            b.clearLaptops();
            s.flush();
            for (Laptop l : laptops) {
                b.addLaptop(l);
                s.persist(l);
            }
            return laptops.size();
        });
    }

    private static Branch managed(Session s, Branch branch) throws BranchNotFoundException {
        Branch b = branch == null ? null : new BranchDao(s).findById(branch.getId());
        if (b == null) {
            throw new BranchNotFoundException(branch == null ? "Najpierw wybierz oddział"
                    : "Oddziału " + branch.getBranchName() + " nie ma już w bazie");
        }
        return b;
    }

    private static Laptop managed(Session s, Branch b, Laptop laptop) throws LaptopNotFoundException {
        Laptop l = laptop == null ? null : new LaptopDao(s).findById(laptop.getId());
        if (l == null || !l.getBranch().getId().equals(b.getId())) {
            throw new LaptopNotFoundException("Wybierz laptop z oddziału " + b.getBranchName());
        }
        return l;
    }
}
