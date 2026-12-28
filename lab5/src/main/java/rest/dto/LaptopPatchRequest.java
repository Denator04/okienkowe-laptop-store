package rest.dto;

import model.LaptopCondition;

public record LaptopPatchRequest(Double price, LaptopCondition condition) {
}
