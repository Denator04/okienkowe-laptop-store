package model;

import java.time.LocalDateTime;

public record ContactRequest(String customer, String contact, String branchName,
                             Laptop laptop, String message, LocalDateTime createdAt) {
}
