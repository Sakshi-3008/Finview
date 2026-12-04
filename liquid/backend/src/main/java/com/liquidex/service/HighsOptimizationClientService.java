package com.liquidex.service;

import com.liquidex.dto.HighsOptimizationRequestDto;
import com.liquidex.dto.HighsOptimizationResultDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class HighsOptimizationClientService {

    private final RestTemplate restTemplate;
    
    @Value("${highs.service.url:http://localhost:8000}")
    private String highsServiceUrl;

    public HighsOptimizationClientService() {
        this.restTemplate = new RestTemplate();
    }

    public HighsOptimizationResultDto solveWithHighs(HighsOptimizationRequestDto request) {
        String url = highsServiceUrl + "/optimize";
        ResponseEntity<HighsOptimizationResultDto> response = restTemplate.postForEntity(url, request, HighsOptimizationResultDto.class);
        return response.getBody();
    }
}
