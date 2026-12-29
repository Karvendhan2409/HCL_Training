package com.ngo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication
public class NgoApplication {

    private static final Logger LOGGER = LoggerFactory.getLogger(NgoApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(NgoApplication.class, args);
        LOGGER.info("NGO Management application started");
    }
}
