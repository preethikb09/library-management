package com.example.library.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.UUID;
import java.util.List;

@Entity
@Table(name = "borrowers")
public class Borrower {
    @Id
    private UUID id;
    private String name;
    private String email;
    @Enumerated(EnumType.STRING)
    private MembershipType membershipType;
    private int maxBorrowLimit;

    @OneToMany(mappedBy = "borrower", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BorrowRecord> borrowRecords = new ArrayList<>();

    public Borrower() {
        this.id = UUID.randomUUID();
    }

    public Borrower(int maxBorrowLimit, MembershipType membershipType, String email, String name, UUID id) {
        this.maxBorrowLimit = maxBorrowLimit;
        this.membershipType = membershipType;
        this.email = email;
        this.name = name;
        this.id = id;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public MembershipType getMembershipType() {
        return membershipType;
    }

    public void setMembershipType(MembershipType membershipType) {
        this.membershipType = membershipType;
    }

    public int getMaxBorrowLimit() {
        return maxBorrowLimit;
    }

    public void setMaxBorrowLimit(int maxBorrowLimit) {
        this.maxBorrowLimit = maxBorrowLimit;
    }
}
