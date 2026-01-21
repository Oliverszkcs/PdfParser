package org.example.pdfparserdocling;


import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.io.File;

public class DoclingClient {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String fastApiUrl = "http://localhost:8000/extract_invoices";
    private final String springBootUrl = "http://localhost:8080/invoices/save-json";

    public void parseAndSave(File pdfFile) throws Exception {
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new FileSystemResource(pdfFile));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        ResponseEntity<String> fastApiResponse = restTemplate.postForEntity(fastApiUrl, requestEntity, String.class);
        String json = fastApiResponse.getBody();

        HttpHeaders jsonHeaders = new HttpHeaders();
        jsonHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> jsonRequest = new HttpEntity<>(json, jsonHeaders);

        ResponseEntity<String> springResponse = restTemplate.postForEntity(springBootUrl, jsonRequest, String.class);
        System.out.println("Spring Boot response: " + springResponse.getBody());
    }
}