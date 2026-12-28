package rest.dto;

public record FillResponse(Long branchId, String branchName, int laptopCount, int maxCapacity,
                           int freeSlots, double fillPercent, boolean full) {
}
