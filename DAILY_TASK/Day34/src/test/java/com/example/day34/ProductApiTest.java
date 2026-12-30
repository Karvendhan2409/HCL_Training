package com.example.day34;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProductApiTest {
    private static final String PRODUCTS_URL = "/api/v1/products";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void clearProducts() {
        productRepository.deleteAll();
    }

    @Test
    void supportsCreateReadReplaceListAndDeleteWithRestStatuses() throws Exception {
        MvcResult createdResult = mockMvc.perform(post(PRODUCTS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validProduct("Widget", "widget-1")))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("Widget"))
                .andExpect(jsonPath("$.sku").value("WIDGET-1"))
                .andReturn();
        JsonNode created = objectMapper.readTree(createdResult.getResponse().getContentAsString());
        long id = created.path("id").asLong();
        String locationPath = URI.create(createdResult.getResponse().getHeader("Location")).getPath();
        assertTrue(locationPath.endsWith(PRODUCTS_URL + "/" + id));

        mockMvc.perform(get(locationPath))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id));
        mockMvc.perform(get(PRODUCTS_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(put(PRODUCTS_URL + "/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Replacement","sku":"replacement-2","price":19.50,"quantity":0}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Replacement"))
                .andExpect(jsonPath("$.sku").value("REPLACEMENT-2"))
                .andExpect(jsonPath("$.quantity").value(0));

        mockMvc.perform(delete(PRODUCTS_URL + "/" + id))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        mockMvc.perform(get(PRODUCTS_URL + "/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidFieldsWithStableFieldErrorDetails() throws Exception {
        mockMvc.perform(post(PRODUCTS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":" ","sku":"!","price":0,"quantity":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.title").value("Request validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.length()").value(4))
                .andExpect(jsonPath("$.errors[0].field").value("name"));
    }

    @Test
    void rejectsDuplicateSkuEvenWhenCaseDiffers() throws Exception {
        mockMvc.perform(post(PRODUCTS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validProduct("First", "sku-unique")))
                .andExpect(status().isCreated());

        mockMvc.perform(post(PRODUCTS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validProduct("Second", "SKU-UNIQUE")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Duplicate SKU"));
    }

    @Test
    void returnsNotFoundForUnknownIdAndBadRequestForNonpositiveId() throws Exception {
        mockMvc.perform(get(PRODUCTS_URL + "/9999"))
                .andExpect(status().isNotFound());
        mockMvc.perform(get(PRODUCTS_URL + "/0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsMalformedJsonWithProblemDetail() throws Exception {
        mockMvc.perform(post(PRODUCTS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Malformed request"));
    }

    @Test
    void publishesInteractiveSwaggerUiAndOpenApiContract() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.info.title").value("Product Catalog API"))
                .andExpect(jsonPath("$.paths['/api/v1/products'].get.summary").value("List products"))
                .andExpect(jsonPath("$.paths['/api/v1/products'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/products/{id}'].put").exists())
                .andExpect(jsonPath("$.components.schemas.ProductRequest.properties.sku.example")
                        .value("DEMO-KEY-01"));

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML));
    }

    private String validProduct(String name, String sku) throws Exception {
        return objectMapper.writeValueAsString(
                new ProductRequest(name, sku, new java.math.BigDecimal("9.99"), 3));
    }
}
