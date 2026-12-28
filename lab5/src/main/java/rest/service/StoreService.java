package rest.service;

import exceptions.InvalidDataException;
import exceptions.StoreException;
import facade.StoreFacade;
import io.CsvMapper;
import model.Branch;
import model.ConditionStat;
import model.Laptop;
import model.LaptopCondition;
import org.springframework.stereotype.Service;
import rest.dto.BranchCsvRow;
import rest.dto.BranchRequest;
import rest.dto.BranchResponse;
import rest.dto.FillResponse;
import rest.dto.LaptopPatchRequest;
import rest.dto.LaptopRequest;
import rest.dto.LaptopResponse;
import rest.dto.RatingRequest;
import rest.dto.RatingResponse;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

@Service
public class StoreService {
    private final StoreFacade facade;
    private final CsvMapper<Laptop> laptopCsv = new CsvMapper<>(Laptop.class);
    private final CsvMapper<BranchCsvRow> branchCsv = new CsvMapper<>(BranchCsvRow.class);

    public StoreService(StoreFacade facade) {
        this.facade = facade;
    }

    public List<BranchResponse> getBranches() throws StoreException {
        return facade.getBranches().stream().map(BranchResponse::from).toList();
    }

    public BranchResponse getBranch(long id) throws StoreException {
        return BranchResponse.from(facade.getBranch(id));
    }

    public BranchResponse addBranch(BranchRequest request) throws StoreException {
        if (request == null) {
            throw new InvalidDataException("Brak danych oddziału");
        }
        return BranchResponse.from(facade.addBranch(request.name(), required(request.maxCapacity(), "maxCapacity")));
    }

    public void removeBranch(long id) throws StoreException {
        facade.removeBranch(facade.getBranch(id));
    }

    public List<LaptopResponse> getLaptops(long branchId, String text, LaptopCondition condition,
                                           boolean sortByPrice) throws StoreException {
        Branch branch = facade.getBranch(branchId);
        return facade.filterLaptops(branch, text, condition, sortByPrice).stream()
                .map(LaptopResponse::from).toList();
    }

    public LaptopResponse mostExpensive(long branchId) throws StoreException {
        return LaptopResponse.from(facade.mostExpensive(facade.getBranch(branchId)));
    }

    public FillResponse fill(long branchId) throws StoreException {
        Branch b = facade.getBranch(branchId);
        int count = b.getLaptopCount();
        int capacity = b.getMaxCapacity();
        return new FillResponse(b.getId(), b.getBranchName(), count, capacity,
                Math.max(0, capacity - count), round(100.0 * count / capacity), count >= capacity);
    }

    public List<ConditionStat> conditionStats(long branchId) throws StoreException {
        return facade.conditionStats(facade.getBranch(branchId));
    }

    public List<RatingResponse> getRatings(long branchId) throws StoreException {
        return facade.getRatings(facade.getBranch(branchId)).stream().map(RatingResponse::from).toList();
    }

    public String branchCsv(long branchId) throws StoreException {
        Branch branch = facade.getBranch(branchId);
        StringWriter out = new StringWriter();
        laptopCsv.write(new ArrayList<>(branch.getLaptopList()), out);
        return out.toString();
    }

    public String allBranchesCsv() throws StoreException {
        List<BranchCsvRow> rows = new ArrayList<>();
        for (Branch b : facade.getBranches()) {
            List<Double> prices = b.getLaptopList().stream().map(Laptop::getPrice).toList();
            rows.add(new BranchCsvRow(b.getId(), b.getBranchName(), b.getMaxCapacity(), b.getLaptopCount(),
                    round(100.0 * b.getLaptopCount() / b.getMaxCapacity()),
                    round(prices.stream().mapToDouble(Double::doubleValue).sum()),
                    prices.stream().min(Double::compare).orElse(null),
                    prices.stream().max(Double::compare).orElse(null)));
        }
        StringWriter out = new StringWriter();
        branchCsv.write(rows, out);
        return out.toString();
    }

    public LaptopResponse getLaptop(long id) throws StoreException {
        return LaptopResponse.from(facade.getLaptop(id));
    }

    public LaptopResponse addLaptop(LaptopRequest r) throws StoreException {
        if (r == null) {
            throw new InvalidDataException("Brak danych laptopa");
        }
        Branch branch = facade.getBranch(required(r.branchId(), "branchId"));
        Laptop laptop = facade.addLaptop(branch, r.model(), r.brand(), r.condition(),
                required(r.year(), "year"), required(r.price(), "price"),
                r.ramGb() == null ? 0 : r.ramGb(), r.processor(),
                r.batteryHealth() == null ? 100 : r.batteryHealth(), r.serialNumber());
        return LaptopResponse.from(laptop);
    }

    public LaptopResponse updateLaptop(long id, LaptopPatchRequest r) throws StoreException {
        if (r == null || (r.price() == null && r.condition() == null)) {
            throw new InvalidDataException("Podaj price lub condition");
        }
        Laptop laptop = facade.getLaptop(id);
        if (r.price() != null) {
            facade.changePrice(laptop.getBranch(), laptop, r.price());
        }
        if (r.condition() != null) {
            facade.changeCondition(laptop.getBranch(), laptop, r.condition());
        }
        return getLaptop(id);
    }

    public LaptopResponse reserveLaptop(long id) throws StoreException {
        Laptop laptop = facade.getLaptop(id);
        facade.reserveLaptop(laptop.getBranch(), laptop);
        return getLaptop(id);
    }

    public void removeLaptop(long id) throws StoreException {
        Laptop laptop = facade.getLaptop(id);
        facade.removeLaptop(laptop.getBranch(), laptop);
    }

    public RatingResponse addRating(RatingRequest r) throws StoreException {
        if (r == null) {
            throw new InvalidDataException("Brak danych oceny");
        }
        Branch branch = facade.getBranch(required(r.branchId(), "branchId"));
        return RatingResponse.from(facade.rateBranch(branch, required(r.score(), "score"), r.comment()));
    }

    private static <T> T required(T value, String field) throws InvalidDataException {
        if (value == null) {
            throw new InvalidDataException("Pole " + field + " jest wymagane");
        }
        return value;
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
