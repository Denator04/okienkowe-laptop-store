package model;

import exceptions.InvalidDataException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "rating")
public class Rating {
    public static final int MIN = 0;
    public static final int MAX = 5;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int score;

    @ManyToOne(optional = false)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "rating_comment", nullable = false, length = 500)
    private String comment = "";

    protected Rating() {
    }

    public Rating(int score, Branch branch, LocalDateTime createdAt, String comment) throws InvalidDataException {
        if (score < MIN || score > MAX) {
            throw new InvalidDataException("Ocena musi być w skali " + MIN + "–" + MAX + " (podano: " + score + ")");
        }
        if (branch == null) {
            throw new InvalidDataException("Ocena musi dotyczyć oddziału");
        }
        this.score = score;
        this.branch = branch;
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
        setComment(comment);
    }

    public void setComment(String comment) {
        this.comment = comment == null ? "" : comment.trim();
    }

    @PrePersist
    @PreUpdate
    void noNullComment() {
        if (comment == null) {
            comment = "";
        }
    }

    public Long getId() { return id; }
    public int getScore() { return score; }
    public Branch getBranch() { return branch; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getComment() { return comment; }
}
