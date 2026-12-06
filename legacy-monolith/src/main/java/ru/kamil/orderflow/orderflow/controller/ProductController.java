package ru.kamil.orderflow.orderflow.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import ru.kamil.orderflow.orderflow.dto.ApiErrorResponse;
import ru.kamil.orderflow.orderflow.dto.ProductResponse;
import ru.kamil.orderflow.orderflow.dto.ProductUpdateRequest;
import ru.kamil.orderflow.orderflow.service.ProductService;

import org.springframework.http.HttpStatus;
import ru.kamil.orderflow.orderflow.dto.ProductCreateRequest;


@Tag(
        name = "Products",
        description = "API для управления товарами интернет-магазина"
)
@RestController
@RequestMapping("/api/v1")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @Operation(
            summary = "Создать товар",
            description = "Создаёт новый товар в каталоге интернет-магазина"
    )
    @ApiResponses({

            @ApiResponse(
                    responseCode = "201",
                    description = "Товар успешно создан",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ProductResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "400",
                    description = "Ошибка валидации входных данных",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )

    })
    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(
            @Valid @RequestBody ProductCreateRequest request
    ) {
        return productService.createProduct(request);
    }


    @Operation(
            summary = "Получить список товаров",
            description = "Возвращает страницу товаров с поддержкой пагинации и сортировки"
    )
    @GetMapping("/products")
    public Page<ProductResponse> getAllProducts(@ParameterObject @PageableDefault(
            size = 10,
            sort = "id",
            direction = Sort.Direction.ASC
    ) Pageable pageable) {
        return productService.getAllProducts(pageable);
    }


    @Operation(
            summary = "Получить товар по ID",
            description = "Возвращает информацию о товаре по его уникальному идентификатору"
    )
    @ApiResponses({

            @ApiResponse(
                    responseCode = "200",
                    description = "Товар успешно найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ProductResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Товар с указанным ID не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )

    })
    @GetMapping("/products/{id}")
    public ProductResponse getProductById(@Parameter(
            description = "Уникальный идентификатор товара",
            example = "15",
            required = true)  @PathVariable Long id) {

        return productService.getProductById(id);
    }


    @Operation(
            summary = "Обновить товар",
            description = "Обновляет информацию о товаре по его идентификатору"
    )
    @ApiResponses({

            @ApiResponse(
                    responseCode = "200",
                    description = "Товар успешно обновлён",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ProductResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "400",
                    description = "Ошибка валидации входных данных",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            ),

            @ApiResponse(
                    responseCode = "404",
                    description = "Товар с указанным ID не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )

    })
    @PutMapping("/products/{id}")
    public ProductResponse updateProduct(
            @Parameter(
                    description = "Уникальный идентификатор товара",
                    example = "15",
                    required = true)  @PathVariable Long id,
            @Valid @RequestBody ProductUpdateRequest request
    ) {
        return productService.updateProduct(id, request);
    }


    @Operation(
            summary = "Удалить товар",
            description = "Удаляет товар из каталога по его уникальному идентификатору"
    )
    @ApiResponses({

            @ApiResponse(
                    responseCode = "204",
                    description = "Товар успешно удалён"
            ),

            @ApiResponse(
                    responseCode = "404",
                    description = "Товар с указанным ID не найден",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ApiErrorResponse.class
                            )
                    )
            )

    })
    @DeleteMapping("/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@Parameter(
            description = "Уникальный идентификатор товара",
            example = "15",
            required = true
    ) @PathVariable Long id) {

        productService.deleteProduct(id);
    }
}
