package com.example.library.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;



@Service
@Slf4j
public class OpenLibraryClient {

    private final RestTemplate restTemplate = new RestTemplate();

    public String fetchAuthorName(String isbn) {

        String url = "https://openlibrary.org/search.json?q=isbn:" + isbn
                + "&fields=author_name";

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("User-Agent", "LibraryChallengeApp/1.0 (student project)");
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<JsonNode> response =
                    restTemplate.exchange(url, HttpMethod.GET, entity, JsonNode.class);


            JsonNode root = restTemplate.getForObject(url, JsonNode.class);
            log.info("Open Library raw response for {}: {}", isbn, root);

            if (root == null) {
                log.warn("Body was null for {}", isbn);
                return null;
            }

            JsonNode docs = root.get("docs");
            if (docs == null || docs.isEmpty()) {
                log.warn("No book found for ISBN {}", isbn);
                return null;
            }

            JsonNode authorNames = docs.get(0).get("author_name");
            if (authorNames == null || authorNames.isEmpty()) {
                log.warn("Book found but no author for ISBN {}", isbn);
                return null;
            }

            String name = authorNames.get(0).asString();
            log.info("Found author '{}' for ISBN {}", name, isbn);
            return name;

        } catch (Exception e) {
            log.error("Error calling Open Library for {}: {}", isbn, e.getMessage());
            return null;
        }
    }
}