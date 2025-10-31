package com.example.library.dto;

import java.util.UUID;
import jakarta.validation.constraints.NotNull;

public class ReturnRequest {
    @NotNull(message = "Borrower ID is required")
    public UUID borrowerId;
    @NotNull(message = "Book ID is required")
    public UUID bookId;
}
