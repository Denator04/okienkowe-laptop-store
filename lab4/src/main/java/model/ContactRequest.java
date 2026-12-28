package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "contact_request")
public class ContactRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String customer;

    @Column(nullable = false, length = 100)
    private String contact;

    @ManyToOne(optional = false)
    @JoinColumn(name = "laptop_id", nullable = false)
    private Laptop laptop;

    @Column(nullable = false, length = 1000)
    private String message;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected ContactRequest() {
    }

    public ContactRequest(String customer, String contact, Laptop laptop, String message, LocalDateTime createdAt) {
        this.customer = customer;
        this.contact = contact;
        this.laptop = laptop;
        this.message = message == null ? "" : message;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getCustomer() { return customer; }
    public String getContact() { return contact; }
    public Laptop getLaptop() { return laptop; }
    public String getMessage() { return message; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public String getBranchName() {
        return laptop.getBranch() == null ? "" : laptop.getBranch().getBranchName();
    }
}
