package com.traffic.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/vision")
public class VisionProxyController {

    private final RestClient restClient;

    public VisionProxyController(
            @Value("${app.vision-service-url}") String visionServiceUrl,
            @Value("${app.vision-connect-timeout-ms:10000}") int connectTimeout,
            @Value("${app.vision-read-timeout-ms:120000}") int readTimeout) {

        String baseUrl = visionServiceUrl == null ? "" : visionServiceUrl.replaceAll("/+$", "");
        if (baseUrl.isBlank()) {
            throw new IllegalStateException("VISION_SERVICE_URL is not configured.");
        }

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);

        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    @PostMapping(value = "/detect", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String, Object> detect(@RequestPart("file") MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please upload a non-empty traffic video.");
        }

        ByteArrayResource videoResource = new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename() == null ? "traffic-video.mp4" : file.getOriginalFilename();
            }
        };

        MultiValueMap<String, Object> form = new LinkedMultiValueMap<>();
        form.add("file", videoResource);

        Map<String, Object> response = restClient.post()
                .uri("/detect")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(form)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        return response == null ? Map.of("message", "Vision service returned an empty response.") : response;
    }
}
