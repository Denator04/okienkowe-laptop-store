package rest.dto;

public record RatingRequest(Long branchId, Integer score, String comment) {
}
