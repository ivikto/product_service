package com.iprody.crm.product_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;


/**
 * DiscountDto.
 */
@Data
@Builder
public class DiscountDto {
        private UUID guid;
        private String summary;
        private short value;
        @JsonProperty("from")
        private LocalDateTime from;
        @JsonProperty("until")
        private LocalDateTime until;
        private boolean active;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

}



