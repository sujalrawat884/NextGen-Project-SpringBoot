package com.nextgen.dashboard.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.ResourceAccessException;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/langchain")
public class LangChainController {
    
    @Value("${langchain.server.url:http://localhost:8000}")
    private String langchainServerUrl;
    
    @Autowired
    private RestTemplate restTemplate;
    
    @PostMapping("/generate")
    @ResponseBody
    public ResponseEntity<?> generateText(@RequestBody Map<String, String> request) {
        try {
            String prompt = request.get("prompt");
            if (prompt == null || prompt.trim().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(Map.of("error", "Prompt cannot be empty"));
            }
            
            // Prepare request for FastAPI server
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("prompt", prompt);
            
            HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);
            
            // Make request to FastAPI server
            String url = langchainServerUrl + "/generate";
            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);
            
            return ResponseEntity.ok(response.getBody());
            
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("error", "Server is not available. Please ensure the Python server is running."));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "An error occurred: " + e.getMessage()));
        }
    }
    
    @GetMapping("/health")
    @ResponseBody
    public ResponseEntity<?> checkHealth() {
        try {
            String url = langchainServerUrl + "/health";
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            Map<String, Object> responseBody = response.getBody();
            
            if (responseBody != null && "healthy".equals(responseBody.get("status"))) {
                return ResponseEntity.ok(Map.of("status", "Server is running", "url", langchainServerUrl));
            } else {
                return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of("status", "Server is not healthy", "url", langchainServerUrl));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("status", "Server is not available", "url", langchainServerUrl));
        }
    }
}
