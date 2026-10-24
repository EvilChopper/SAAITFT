package org.example.saaitft;

import org.springframework.boot.SpringApplication;

public class TestSaaitftApplication {

    public static void main(String[] args) {
        SpringApplication.from(SaaitftApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
