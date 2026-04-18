package com.yikanglife;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication

public class YikangApplication {
    public static void main(String[] args) {
        SpringApplication.run(YikangApplication.class, args);
        String s = String.valueOf(1);
    }
}