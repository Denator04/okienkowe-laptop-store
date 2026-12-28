package rest.dto;

import model.Laptop;
import model.LaptopCondition;

public record LaptopResponse(Long id, Long branchId, String branchName, String brand, String model,
                             LaptopCondition condition, int year, double price, int ramGb,
                             String processor, int batteryHealth, String serialNumber) {
    public static LaptopResponse from(Laptop l) {
        return new LaptopResponse(l.getId(), l.getBranch().getId(), l.getBranch().getBranchName(),
                l.getBrand(), l.getModel(), l.getCondition(), l.getYear(), l.getPrice(), l.getRamGb(),
                l.getProcessor(), l.getBatteryHealth(), l.getSerialNumber());
    }
}
