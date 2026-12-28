package rest.dto;

import model.Branch;

public record BranchResponse(Long id, String name, int maxCapacity, int laptopCount,
                             long ratingCount, Double ratingAverage) {
    public static BranchResponse from(Branch b) {
        return new BranchResponse(b.getId(), b.getBranchName(), b.getMaxCapacity(), b.getLaptopCount(),
                b.getRatingCount(), b.getRatingAverage());
    }
}
