package rest.service;

import dao.TestDatabase;
import exceptions.BranchFullException;
import exceptions.BranchNotFoundException;
import exceptions.DuplicateBranchException;
import exceptions.InvalidDataException;
import exceptions.InvalidPriceException;
import exceptions.LaptopNotAvailableException;
import exceptions.LaptopNotFoundException;
import facade.StoreFacade;
import model.LaptopCondition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rest.dto.BranchRequest;
import rest.dto.BranchResponse;
import rest.dto.FillResponse;
import rest.dto.LaptopPatchRequest;
import rest.dto.LaptopRequest;
import rest.dto.LaptopResponse;
import rest.dto.RatingRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class StoreServiceTest {
    private StoreService service;
    private long branchId;

    @BeforeEach
    void setUp() throws Exception {
        service = new StoreService(new StoreFacade(TestDatabase.clean()));
        branchId = service.addBranch(new BranchRequest("Gdańsk", 2)).id();
    }

    private LaptopRequest laptop(String model, double price) {
        return new LaptopRequest(branchId, "Dell", model, LaptopCondition.WORKING, 2022, price, 16, "i7", 90, "S1");
    }

    @Test
    void addAndGetLaptop() throws Exception {
        LaptopResponse added = service.addLaptop(laptop("XPS", 4000));
        LaptopResponse read = service.getLaptop(added.id());
        assertEquals("XPS", read.model());
        assertEquals(branchId, read.branchId());
        assertEquals("Gdańsk", read.branchName());
    }

    @Test
    void optionalFieldsHaveDefaults() throws Exception {
        LaptopResponse added = service.addLaptop(new LaptopRequest(branchId, "HP", "ProBook",
                LaptopCondition.WORKING, 2020, 1500.0, null, null, null, null));
        assertEquals(0, added.ramGb());
        assertEquals(100, added.batteryHealth());
    }

    @Test
    void invalidLaptopDataIsRejected() {
        assertThrows(InvalidPriceException.class, () -> service.addLaptop(laptop("XPS", -1)));
        assertThrows(InvalidDataException.class, () -> service.addLaptop(null));
        assertThrows(InvalidDataException.class, () -> service.addLaptop(new LaptopRequest(null, "Dell", "XPS",
                LaptopCondition.WORKING, 2022, 100.0, 8, "", 90, "")));
        assertThrows(InvalidDataException.class, () -> service.addLaptop(new LaptopRequest(branchId, "Dell", "XPS",
                LaptopCondition.WORKING, 2022, null, 8, "", 90, "")));
        assertThrows(BranchNotFoundException.class, () -> service.addLaptop(new LaptopRequest(999L, "Dell", "XPS",
                LaptopCondition.WORKING, 2022, 100.0, 8, "", 90, "")));
    }

    @Test
    void fullBranchRejectsLaptop() throws Exception {
        service.addLaptop(laptop("A", 100));
        service.addLaptop(laptop("B", 200));
        assertThrows(BranchFullException.class, () -> service.addLaptop(laptop("C", 300)));
    }

    @Test
    void removeLaptop() throws Exception {
        long id = service.addLaptop(laptop("XPS", 4000)).id();
        service.removeLaptop(id);
        assertThrows(LaptopNotFoundException.class, () -> service.getLaptop(id));
        assertThrows(LaptopNotFoundException.class, () -> service.removeLaptop(id));
    }

    @Test
    void fillIsCalculated() throws Exception {
        assertEquals(new FillResponse(branchId, "Gdańsk", 0, 2, 2, 0.0, false), service.fill(branchId));
        service.addLaptop(laptop("A", 100));
        assertEquals(50.0, service.fill(branchId).fillPercent());
        service.addLaptop(laptop("B", 100));
        FillResponse full = service.fill(branchId);
        assertTrue(full.full());
        assertEquals(0, full.freeSlots());
        assertThrows(BranchNotFoundException.class, () -> service.fill(999));
    }

    @Test
    void getMethodsDoNotChangeState() throws Exception {
        service.addLaptop(laptop("A", 100));
        BranchResponse before = service.getBranch(branchId);
        service.getLaptops(branchId, null, null, false);
        service.fill(branchId);
        service.branchCsv(branchId);
        service.allBranchesCsv();
        service.conditionStats(branchId);
        assertEquals(before, service.getBranch(branchId));
    }

    @Test
    void branchCrud() throws Exception {
        BranchResponse b = service.addBranch(new BranchRequest("Łódź", 4));
        assertEquals(2, service.getBranches().size());
        assertThrows(DuplicateBranchException.class, () -> service.addBranch(new BranchRequest("łódź", 1)));
        assertThrows(InvalidDataException.class, () -> service.addBranch(new BranchRequest("Opole", null)));
        assertThrows(InvalidDataException.class, () -> service.addBranch(new BranchRequest("Opole", -1)));
        service.removeBranch(b.id());
        assertThrows(BranchNotFoundException.class, () -> service.getBranch(b.id()));
        assertThrows(BranchNotFoundException.class, () -> service.removeBranch(b.id()));
    }

    @Test
    void laptopsAreFilteredAndSorted() throws Exception {
        service.addLaptop(laptop("Drogi", 900));
        service.addLaptop(laptop("Tani", 100));
        List<LaptopResponse> byPrice = service.getLaptops(branchId, null, null, true);
        assertEquals("Tani", byPrice.get(0).model());
        assertEquals(1, service.getLaptops(branchId, "drog", null, false).size());
        assertEquals(0, service.getLaptops(branchId, null, LaptopCondition.DAMAGED, false).size());
        assertEquals("Drogi", service.mostExpensive(branchId).model());
        assertThrows(BranchNotFoundException.class, () -> service.getLaptops(999, null, null, false));
    }

    @Test
    void branchCsvContainsLaptops() throws Exception {
        service.addLaptop(laptop("XPS, 13\"", 4000));
        String csv = service.branchCsv(branchId);
        assertTrue(csv.startsWith("marka,model,stan,rok,cena"));
        assertTrue(csv.contains("Dell,\"XPS, 13\"\"\",WORKING,2022,4000.0"));
        assertThrows(BranchNotFoundException.class, () -> service.branchCsv(999));
    }

    @Test
    void allBranchesCsvHasSummary() throws Exception {
        service.addLaptop(laptop("A", 100));
        service.addLaptop(laptop("B", 300));
        String[] lines = service.allBranchesCsv().split("\r\n");
        assertEquals("id,oddzial,pojemnosc,laptopy,zapelnienie_proc,wartosc_zl,min_cena,max_cena", lines[0]);
        assertEquals(branchId + ",Gdańsk,2,2,100.0,400.0,100.0,300.0", lines[1]);
    }

    @Test
    void ratings() throws Exception {
        service.addRating(new RatingRequest(branchId, 5, "super"));
        service.addRating(new RatingRequest(branchId, 2, null));
        BranchResponse b = service.getBranch(branchId);
        assertEquals(2, b.ratingCount());
        assertEquals(3.5, b.ratingAverage());
        assertEquals(2, service.getRatings(branchId).size());
        assertThrows(InvalidDataException.class, () -> service.addRating(new RatingRequest(branchId, 6, "")));
        assertThrows(InvalidDataException.class, () -> service.addRating(new RatingRequest(branchId, -1, "")));
        assertThrows(InvalidDataException.class, () -> service.addRating(new RatingRequest(branchId, null, "")));
        assertThrows(BranchNotFoundException.class, () -> service.addRating(new RatingRequest(999L, 3, "")));
    }

    @Test
    void updateAndReserve() throws Exception {
        long id = service.addLaptop(laptop("XPS", 4000)).id();
        assertEquals(3500.0, service.updateLaptop(id, new LaptopPatchRequest(3500.0, null)).price());
        assertEquals(LaptopCondition.IN_REPAIR,
                service.updateLaptop(id, new LaptopPatchRequest(null, LaptopCondition.IN_REPAIR)).condition());
        assertThrows(InvalidDataException.class, () -> service.updateLaptop(id, new LaptopPatchRequest(null, null)));
        assertThrows(InvalidPriceException.class, () -> service.updateLaptop(id, new LaptopPatchRequest(-1.0, null)));
        assertThrows(LaptopNotAvailableException.class, () -> service.reserveLaptop(id));
        service.updateLaptop(id, new LaptopPatchRequest(null, LaptopCondition.WORKING));
        assertEquals(LaptopCondition.RESERVED, service.reserveLaptop(id).condition());
    }
}
