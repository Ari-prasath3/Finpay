package com.finpay.customer.dto;

import jakarta.validation.constraints.*;
import lombok.Data;


@Data
public class CustomerRequest {

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @NotBlank
    @Email
    private String email;
}
