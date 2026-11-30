package com.company.tasktracker.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI taskTrackerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Task Tracking System REST API")
                        .description("Spring Boot + Spring Data JPA REST API for managing tasks with filtering, pagination, validation, and global error handling.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Gayathri Kannan")
                                .email("gayathrikannan.mca@gmail.com")
                                .url("https://github.com/gayathrikannanmca/task-tracking-system")));
    }
}
