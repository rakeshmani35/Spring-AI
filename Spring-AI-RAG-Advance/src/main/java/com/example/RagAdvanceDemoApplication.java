package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RagAdvanceDemoApplication {

	public static void main(String[] args) {
		SpringApplication.run(RagAdvanceDemoApplication.class, args);
	}

    // document -> sensitive information->masking, removing
    // document -> rank the documents or ordering documents or filter documents based on relevance, quality, and recency

}
