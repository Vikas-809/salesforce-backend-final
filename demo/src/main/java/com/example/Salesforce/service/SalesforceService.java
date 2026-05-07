package com.example.Salesforce.service;

import com.example.Salesforce.util.TokenStore;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class SalesforceService {

    private final RestTemplate restTemplate = new RestTemplate();

    // 📥 Fetch Validation Rules
    public ResponseEntity<Map> getValidationRules() {

        String accessToken = TokenStore.getAccessToken();
        String instanceUrl = TokenStore.getInstanceUrl();

        if (accessToken == null || instanceUrl == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Please login first"));
        }

        String query = "SELECT Id, ValidationName, Active " +
                "FROM ValidationRule " +
                "WHERE EntityDefinition.QualifiedApiName = 'Account'";

        // ✅ FIXED URL (NO ENCODER)
        String url = instanceUrl + "/services/data/v59.0/tooling/query?q=" + query.replace(" ", "+");

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        return restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
    }

    // 🔄 Toggle Validation Rule
    public ResponseEntity<String> toggleValidationRule(String ruleId, boolean active) {

        String accessToken = TokenStore.getAccessToken();
        String instanceUrl = TokenStore.getInstanceUrl();

        // ✅ SAFETY CHECK
        if (accessToken == null || instanceUrl == null) {
            return ResponseEntity.badRequest()
                    .body("❌ Please login first");
        }

        String url = instanceUrl + "/services/data/v59.0/tooling/sobjects/ValidationRule/" + ruleId;

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = Map.of("Active", active);

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            restTemplate.exchange(url, HttpMethod.PATCH, entity, String.class);
            return ResponseEntity.ok("✅ Rule updated successfully");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ Failed: " + e.getMessage());
        }
    }

    public ResponseEntity<String> toggleAllValidationRules(boolean active) {

        ResponseEntity<Map> response = getValidationRules();

        if (response.getBody() == null || !response.getBody().containsKey("records")) {
            return ResponseEntity.badRequest().body("No rules found");
        }

        var records = (java.util.List<Map<String, Object>>) response.getBody().get("records");

        for (Map<String, Object> rule : records) {
            String id = (String) rule.get("Id");

            toggleValidationRule(id, active);
        }

        return ResponseEntity.ok("✅ All rules updated successfully");
    }


}