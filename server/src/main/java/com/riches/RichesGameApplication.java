package com.riches;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Pixel Riches entry point.
 * The engine package is a pure-Java rule core with no framework dependency,
 * so it can be unit tested and reused without starting the web container.
 */
@SpringBootApplication
public class RichesGameApplication {

    public static void main(String[] args) {
        SpringApplication.run(RichesGameApplication.class, args);
    }
}
