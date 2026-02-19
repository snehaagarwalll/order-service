package com.example.order_service.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
public class OrderItemRequest {

    @NotNull
    private Long productId;

    @NotNull
    @Min(1)
    private Integer quantity;

    @NotNull
    @Min(1)
    private Double price;
}
