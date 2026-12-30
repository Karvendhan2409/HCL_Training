package com.example.day34;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.net.URI;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Validated
@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Products", description = "Manage the product catalog.")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    @Operation(summary = "List products")
    @ApiResponse(responseCode = "200", description = "Products ordered by ID.")
    public List<ProductResponse> findAll() {
        return productService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a product by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Product found."),
        @ApiResponse(responseCode = "400", description = "ID must be positive."),
        @ApiResponse(responseCode = "404", description = "Product does not exist.")
    })
    public ProductResponse findById(@PathVariable @Positive long id) {
        return productService.findById(id);
    }

    @PostMapping
    @Operation(summary = "Create a product")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Product created with a Location header.",
                content = @Content(schema = @Schema(implementation = ProductResponse.class))),
        @ApiResponse(responseCode = "400", description = "Request fields are invalid."),
        @ApiResponse(responseCode = "409", description = "SKU already exists.")
    })
    public ResponseEntity<ProductResponse> create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Validated product fields.",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProductRequest.class),
                            examples = @ExampleObject(value = """
                                    {
                                      "name": "Demo keyboard",
                                      "sku": "DEMO-KEY-01",
                                      "price": 49.99,
                                      "quantity": 12
                                    }
                                    """)))
            @Valid @RequestBody ProductRequest request) {
        ProductResponse created = productService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a product")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Product replaced."),
        @ApiResponse(responseCode = "400", description = "ID or request fields are invalid."),
        @ApiResponse(responseCode = "404", description = "Product does not exist."),
        @ApiResponse(responseCode = "409", description = "SKU already exists.")
    })
    public ProductResponse replace(
            @PathVariable @Positive long id,
            @Valid @RequestBody ProductRequest request) {
        return productService.replace(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a product")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Product deleted."),
        @ApiResponse(responseCode = "400", description = "ID must be positive."),
        @ApiResponse(responseCode = "404", description = "Product does not exist.")
    })
    public ResponseEntity<Void> delete(@PathVariable @Positive long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
