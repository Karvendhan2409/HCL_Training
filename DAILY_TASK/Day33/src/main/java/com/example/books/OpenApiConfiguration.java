package com.example.books;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {
    @Bean
    public OpenAPI booksApiOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Books API")
                        .version("1.0.0")
                        .description("""
                                Manage a MySQL-backed book catalog and discover authors.
                                Supports JSON and XML responses. Schema changes are managed by Flyway.
                                """)
                        .contact(new Contact().name("Books API")))
                .addSecurityItem(new SecurityRequirement());
    }
}
