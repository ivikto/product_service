package com.iprody.crm.product_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class DiscountCreateDto {
    @NotBlank
    private String summary;
    @NotNull
    private Short value;
    @JsonProperty("from")
    @NotNull
    private LocalDateTime from;
    @JsonProperty("until")
    @NotNull
    private LocalDateTime until;
    private boolean active;
}
