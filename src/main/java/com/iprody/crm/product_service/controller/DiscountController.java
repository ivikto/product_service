package com.iprody.crm.product_service.controller;

import com.iprody.crm.product_service.dto.*;
import com.iprody.crm.product_service.service.DiscountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/discount")
@RequiredArgsConstructor
@Tag(name = "Discount", description = "Операции с Discount")
public class DiscountController {

    private final DiscountService discountService;

    /**
     * Create new discount
     */
    @Operation(summary = "Создать Discount",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Успешно"),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class))),
                    @ApiResponse(responseCode = "404", description = "Запрашиваемый ресурс не найден",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class))),
                    @ApiResponse(responseCode = "500", description = "Неизвестная внутренняя ошибка",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class)))
            })
    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<DiscountDto> createDiscount(@Valid @RequestBody DiscountCreateDto dto) {
        return discountService.createDiscount(dto);
    }

    /**
     * Apply discount (bulk, aka many products with same discount)
     */
    @Operation(summary = "Применить скидку для одного или множества Product",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Успешно"),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class))),
                    @ApiResponse(responseCode = "404", description = "Запрашиваемый ресурс не найден",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class))),
                    @ApiResponse(responseCode = "500", description = "Неизвестная внутренняя ошибка",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class)))
            })
    @PostMapping("/apply-discount")
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<ResponseEntity<Void>> applyDiscount(@Valid @RequestBody DiscountApplyDto dto) {

        return discountService.applyDiscountToProducts(dto)
                .thenReturn(ResponseEntity.noContent().build());
    }

    /**
     * Change active status for discount (bulk) Fully disable Discount for all Products and Discount active disable
     */
    @Operation(summary = "Изменить статус Active для Discount и всех товаров к которым она применена",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Успешно"),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class))),
                    @ApiResponse(responseCode = "404", description = "Запрашиваемый ресурс не найден",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class))),
                    @ApiResponse(responseCode = "500", description = "Неизвестная внутренняя ошибка",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class)))
            })
    @PutMapping("/bulk-change-active-status")
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<ResponseEntity<DiscountDto>> bulkDiscountActiveChange(@Valid @RequestBody DiscountActiveChangeDto dto) {
        return discountService.bulkActiveChangeDiscount(dto)
                .thenReturn(ResponseEntity.noContent().build());
    }

    /**
     * Change discount active status for all Product discounts
     */
    @Operation(summary = "Изменить статус Active для всех Discount примененных к Product",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Успешно"),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class))),
                    @ApiResponse(responseCode = "404", description = "Запрашиваемый ресурс не найден",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class))),
                    @ApiResponse(responseCode = "500", description = "Неизвестная внутренняя ошибка",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class)))
            })
    @PutMapping("/bulk-change-all-discounts-for-product")
    @PreAuthorize("hasRole('ADMIN')")
    public Flux<DiscountProductDto> bulkAllDiscountActiveChangeForProduct(@Valid @RequestBody DiscountAllActiveChangeForProductDto dto) {
        return discountService.activeChangeAllDiscountForProduct(dto);
    }

    /**
     * Change some single discount active status for some product by guid's
     */
    @Operation(summary = "Изменить статус Active конкретной Discount примененной к конкретному Product",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Успешно"),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class))),
                    @ApiResponse(responseCode = "404", description = "Запрашиваемый ресурс не найден",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class))),
                    @ApiResponse(responseCode = "500", description = "Неизвестная внутренняя ошибка",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class)))
            })
    @PutMapping("/single-change-active-status")
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<ResponseEntity<DiscountProductDto>> singleDiscountActiveChange(@Valid @RequestBody DiscountActiveChangeForProductDto dto) {
        return discountService.activeChangeDiscountForProduct(dto)
                .map(ResponseEntity::ok);
    }

    /**
     * Find all discounts for some product by product guid
     */
    @Operation(summary = "Найти все Discount примененные к конкретному Product",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Успешно"),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class))),
                    @ApiResponse(responseCode = "404", description = "Запрашиваемый ресурс не найден",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class))),
                    @ApiResponse(responseCode = "500", description = "Неизвестная внутренняя ошибка",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class)))
            })
    @GetMapping("/find_discounts_for_product/{guid}")
    @PreAuthorize("hasRole('USER')")
    public Flux<DiscountProductDto> findDiscountsForProduct(@PathVariable("guid") UUID guid) {
        return discountService.findAllDiscountsGuidForProduct(guid);
    }
}
