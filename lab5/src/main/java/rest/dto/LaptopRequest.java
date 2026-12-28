package rest.dto;

import model.LaptopCondition;

public record LaptopRequest(Long branchId, String brand, String model, LaptopCondition condition,
                            Integer year, Double price, Integer ramGb, String processor,
                            Integer batteryHealth, String serialNumber) {
}
