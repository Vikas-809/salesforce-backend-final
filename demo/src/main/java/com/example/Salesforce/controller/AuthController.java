package com.example.Salesforce.controller;

import com.example.Salesforce.service.SalesforceService;
import com.example.Salesforce.util.TokenStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class AuthController {

    @Value("${salesforce.clientId}")
    private String clientId;

    @Value("${salesforce.clientSecret}")
    private String clientSecret;

    @Value("${salesforce.redirectUri}")
    private String redirectUri;

    private final RestTemplate restTemplate = new RestTemplate();

    // 🔗 Step 1: Redirect to Salesforce Login
    @GetMapping("/login")
    public void login(HttpServletResponse response) throws IOException {
        String authUrl = "https://login.salesforce.com/services/oauth2/authorize"
                + "?response_type=code"
                + "&client_id=" + clientId
                + "&redirect_uri=" + redirectUri
                + "&scope=full refresh_token"
                + "&prompt=login";

        response.sendRedirect(authUrl);
    }

    // 🔁 Step 2: Handle Callback
    @GetMapping("/callback")
    public ResponseEntity<String> callback(@RequestParam("code") String code) {

        String tokenUrl = "https://login.salesforce.com/services/oauth2/token";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        String body = "grant_type=authorization_code"
                + "&client_id=" + clientId
                + "&client_secret=" + clientSecret
                + "&redirect_uri=" + redirectUri
                + "&code=" + code;

        HttpEntity<String> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    tokenUrl,
                    HttpMethod.POST,
                    request,
                    Map.class
            );

            // Extract tokens
            String accessToken = (String) response.getBody().get("access_token");
            String instanceUrl = (String) response.getBody().get("instance_url");

            // Store token (temporary)
            TokenStore.setAccessToken(accessToken);
            TokenStore.setInstanceUrl(instanceUrl);

            return ResponseEntity.ok("✅ Login successful! You can now fetch validation rules.");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("❌ OAuth Failed: " + e.getMessage());
        }
    }
}