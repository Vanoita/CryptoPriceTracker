
package com.example.cryptotracker.service;

import com.example.cryptotracker.dto.PriceAlertRequest;
import com.example.cryptotracker.model.PriceAlert;
import com.example.cryptotracker.model.User;
import com.example.cryptotracker.repository.PriceAlertRepository;
import com.example.cryptotracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class CryptoService {

    private final WebClient webClient;
    private final UserRepository userRepository;
    private final PriceAlertRepository alertRepository;

    public CryptoService(@Value("${app.price.providerBaseUrl:https://api.coingecko.com/api/v3}") String baseUrl,
                         UserRepository userRepository,
                         PriceAlertRepository alertRepository) {
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .exchangeStrategies(ExchangeStrategies.builder()
                        .codecs(c -> c.defaultCodecs().maxInMemorySize(2 * 1024 * 1024))
                        .build())
                .build();
        this.userRepository = userRepository;
        this.alertRepository = alertRepository;
    }

    // --- Price fetch ---
    public Map<String, Object> getSimplePrices(String idsCsv, String vsCurrenciesCsv) {
        Mono<Map> mono = webClient.get()
                .uri(uri -> uri.path("/simple/price")
                        .queryParam("ids", idsCsv)
                        .queryParam("vs_currencies", vsCurrenciesCsv)
                        .build())
                .retrieve()
                .bodyToMono(Map.class);
        return mono.block();
    }

    // --- Create alert ---
    public PriceAlert createAlert(PriceAlertRequest req, String userEmail) {
        User user = requireUser(userEmail);
        PriceAlert alert = new PriceAlert();
        alert.setUser(user);
        alert.setSymbol(normalize(req.symbol()));
        alert.setVsCurrency(normalize(req.vsCurrency()));
        alert.setTargetPrice(req.targetPrice());
        alert.setDirection(parseDirection(req.direction()));
        alert.setActive(true);
        return alertRepository.save(alert);
    }

    // --- Get alerts for user ---
    public List<PriceAlert> getAlertsForUser(String userEmail) {
        User user = requireUser(userEmail);
        return alertRepository.findByUser(user);
    }

    // --- Update alert ---
    public PriceAlert updateAlert(Long alertId, PriceAlertRequest req, String userEmail) {
        User user = requireUser(userEmail);
        PriceAlert alert = alertRepository.findByIdAndUser(alertId, user)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found or not owned by user"));

        if (req.symbol() != null && !req.symbol().isBlank()) alert.setSymbol(normalize(req.symbol()));
        if (req.vsCurrency() != null && !req.vsCurrency().isBlank()) alert.setVsCurrency(normalize(req.vsCurrency()));
        if (req.targetPrice() != null && req.targetPrice() > 0) alert.setTargetPrice(req.targetPrice());
        if (req.direction() != null && !req.direction().isBlank()) alert.setDirection(parseDirection(req.direction()));

        return alertRepository.save(alert);
    }

    // --- Disable alert ---
    public PriceAlert disableAlert(Long alertId, String userEmail) {
        User user = requireUser(userEmail);
        PriceAlert alert = alertRepository.findByIdAndUser(alertId, user)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found or not owned by user"));
        alert.setActive(false);
        return alertRepository.save(alert);
    }

    // --- Helpers ---
    private PriceAlert.Direction parseDirection(String d) {
        try {
            return PriceAlert.Direction.valueOf(d.trim().toUpperCase(Locale.ROOT));
        } catch (Exception e) {
            throw new IllegalArgumentException("direction must be ABOVE or BELOW");
        }
    }

    private String normalize(String s) {
        return s == null ? null : s.trim().toLowerCase(Locale.ROOT);
    }

    private User requireUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
    }
}

