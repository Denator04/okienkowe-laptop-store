package rest.dto;

import model.Rating;

import java.time.LocalDateTime;

public record RatingResponse(Long id, Long branchId, int score, String comment, LocalDateTime createdAt) {
    public static RatingResponse from(Rating r) {
        return new RatingResponse(r.getId(), r.getBranch().getId(), r.getScore(), r.getComment(), r.getCreatedAt());
    }
}
