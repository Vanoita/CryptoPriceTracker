package com.example.cryptotracker.controller;

import com.example.cryptotracker.dto.PriceAlertRequest;
import com.example.cryptotracker.model.PriceAlert;
import com.example.cryptotracker.service.CryptoService;
import com.example.cryptotracker.service.KafkaProducerService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/crypto")
public class CryptoController {

    private final CryptoService cryptoService;
    private final KafkaProducerService kafkaProducerService;

    public CryptoController(CryptoService cryptoService, KafkaProducerService kafkaProducerService) {
        this.cryptoService = cryptoService;
        this.kafkaProducerService = kafkaProducerService;
    }

    // GET /api/crypto/price?ids=bitcoin,ethereum&vs=usd,inr
    @GetMapping("/price")
    public ResponseEntity<Map<String, Object>> getPrice(@RequestParam String ids,
            @RequestParam("vs") String vsCurrencies) {
        return ResponseEntity.ok(cryptoService.getSimplePrices(ids, vsCurrencies));
    }

    // POST /api/crypto/alerts -> create and publish to Kafka
    @PostMapping("/alerts")
    public ResponseEntity<PriceAlert> createAlert(@RequestBody PriceAlertRequest req,
            @AuthenticationPrincipal UserDetails user) {
        PriceAlert alert = cryptoService.createAlert(req, user.getUsername());
        kafkaProducerService.publishAlert(alert,"ALERT_CREATED");
        return ResponseEntity.ok(alert);
    }

    // GET user alerts
    @GetMapping("/alerts")
    public ResponseEntity<List<PriceAlert>> myAlerts(@AuthenticationPrincipal UserDetails user) {
        return ResponseEntity.ok(cryptoService.getAlertsForUser(user.getUsername()));
    }
}