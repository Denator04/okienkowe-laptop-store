package io;

import model.Branch;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

public record StoreSnapshot(LocalDateTime savedAt, List<Branch> branches) implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
}
