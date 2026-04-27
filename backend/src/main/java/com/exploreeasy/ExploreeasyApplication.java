package com.exploreeasy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class ExploreeasyApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExploreeasyApplication.class, args);
    }

}
