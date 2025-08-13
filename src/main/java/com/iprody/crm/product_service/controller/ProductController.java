package com.iprody.crm.product_service.controller;

import com.iprody.crm.product_service.dto.ErrorResponseDto;
import com.iprody.crm.product_service.dto.ProductCreateDto;
import com.iprody.crm.product_service.dto.ProductDto;
import com.iprody.crm.product_service.dto.ProductUpdateDto;
import com.iprody.crm.product_service.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

import static com.iprody.crm.product_service.util.ParseSortString.parseSort;

@Slf4j
@RestController()
@RequestMapping("/product")
@RequiredArgsConstructor
@Tag(name = "Product", description = "Операции с Product")
public class ProductController {

    private final ProductService productService;

    /**
     * Get product by guid
     */
    @Operation(summary = "Получить Product по guid",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Успешно"),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class))),
                    @ApiResponse(responseCode = "404", description = "Запрашиваемый ресурс не найден",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class))),
                    @ApiResponse(responseCode = "500", description = "Неизвестная внутренняя ошибка",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class)))
            })
    @GetMapping("/get/{guid}")
    @PreAuthorize("hasRole('USER')")
    public Mono<ProductDto> getProduct(@PathVariable("guid") UUID guid) {
        return productService.findProductByGuid(guid);
    }

    /**
     * Get all products with filter, sort and pageable
     */
    @Operation(summary = "Получить все Product с фильтрами по name, active и сортировкой",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Успешно"),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class))),
                    @ApiResponse(responseCode = "404", description = "Запрашиваемый ресурс не найден",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class))),
                    @ApiResponse(responseCode = "500", description = "Неизвестная внутренняя ошибка",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class)))
            })
    @GetMapping("/getAll")
    @PreAuthorize("hasRole('USER')")
    public Flux<ProductDto> getAllProducts(
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "25") int size,
                                           @RequestParam(required = false) String name,
                                           @RequestParam(required = false) Boolean active,
                                           @RequestParam(required = false, defaultValue = "created_at,desc") String sort) {
        log.info("GetAll");

        Pageable pageable = PageRequest.of(page, size, parseSort(sort));
        return productService.getAllProducts(pageable, name, active);
    }

    /**
     * Create new product
     */
    @Operation(summary = "Создать Product",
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
    public Mono<ProductDto> createProduct(@Valid @RequestBody ProductCreateDto dto) {
        return productService.createProduct(dto);
    }
    /**
     * Update product fields
     */
    @Operation(summary = "Обновить поля Product",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Успешно"),
                    @ApiResponse(responseCode = "400", description = "Ошибка валидации",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class))),
                    @ApiResponse(responseCode = "404", description = "Запрашиваемый ресурс не найден",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class))),
                    @ApiResponse(responseCode = "500", description = "Неизвестная внутренняя ошибка",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponseDto.class)))
            })
    @PatchMapping("/{guid}")
    @PreAuthorize("hasRole('ADMIN')")
    public Mono<ProductDto> updateProduct(@PathVariable("guid") UUID guid,
                                           @Valid @RequestBody ProductUpdateDto dto) {
        return productService.updateProduct(guid, dto);
    }
}
