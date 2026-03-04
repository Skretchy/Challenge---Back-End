package com.zaemilio.literalura.service;

import com.zaemilio.literalura.dto.GutendexResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class GutendexClient {

    private static final String BASE_URL = "https://gutendex.com/books";
    private final RestTemplate restTemplate;

    public GutendexClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public GutendexResponse searchBooks(String query) {
        String url = UriComponentsBuilder.fromHttpUrl(BASE_URL)
                .queryParam("search", query)
                .toUriString();

        return restTemplate.getForObject(url, GutendexResponse.class);
    }
}