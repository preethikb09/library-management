package com.example.library.dto;

import java.util.UUID;
import jakarta.validation.constraints.NotNull;

public class BorrowRequest {
    @NotNull
    public UUID borrowerId;
    @NotNull
    public UUID bookId;
}
