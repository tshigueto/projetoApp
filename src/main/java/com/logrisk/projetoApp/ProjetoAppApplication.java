package com.logrisk.projetoApp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

@SpringBootApplication(exclude = { SecurityAutoConfiguration.class })
public class ProjetoAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProjetoAppApplication.class, args);
    }

}
