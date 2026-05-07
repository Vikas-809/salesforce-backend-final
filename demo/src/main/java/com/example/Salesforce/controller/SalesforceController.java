package com.example.Salesforce.controller;

import com.example.Salesforce.service.SalesforceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/salesforce")
@CrossOrigin(origins = "*")
public class SalesforceController {

    @Autowired
    private SalesforceService salesforceService;

    // 📥 Get all validation rules
    @GetMapping("/validation-rules")
    public ResponseEntity<?> getValidationRules() {
        return salesforceService.getValidationRules();
    }

    // 🔄 Toggle rule
    @PatchMapping("/toggle/{id}")
    public ResponseEntity<?> toggleRule(
            @PathVariable String id,
            @RequestParam boolean active
    ) {
        return salesforceService.toggleValidationRule(id, active);
    }

    @PatchMapping("/toggle-all")
    public ResponseEntity<?> toggleAllRules(@RequestParam boolean active) {
        return salesforceService.toggleAllValidationRules(active);
    }
}