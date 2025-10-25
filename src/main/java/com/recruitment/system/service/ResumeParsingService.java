package com.recruitment.system.service;

import com.recruitment.system.dto.ResumeParseResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
public class ResumeParsingService {

    @Value("${apilayer.api.key}")
    private String apiKey;

    @Value("${apilayer.api.url}")
    private String apiUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public ResumeParseResponse parseResume(MultipartFile file) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.add("apikey", apiKey);
            headers.add("Content-Type", MediaType.APPLICATION_OCTET_STREAM_VALUE);

            HttpEntity<byte[]> requestEntity = new HttpEntity<>(file.getBytes(), headers);

            ResumeParseResponse response = restTemplate.postForObject(
                    apiUrl,
                    requestEntity,
                    ResumeParseResponse.class
            );

            return response;

        } catch (IOException e) {
            throw new RuntimeException("Failed to read file for parsing", e);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse resume via API: " + e.getMessage(), e);
        }
    }
}