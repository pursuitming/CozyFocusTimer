package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.entity.UserSettings;
import org.example.repository.UserSettingsRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/settings")
@RequiredArgsConstructor
public class SettingsController {

    private final UserSettingsRepository userSettingsRepository;

    @GetMapping
    public ResponseEntity<?> get(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return userSettingsRepository.findById(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping
    public ResponseEntity<?> update(Authentication auth, @RequestBody Map<String, Object> body) {
        Long userId = (Long) auth.getPrincipal();
        UserSettings settings = userSettingsRepository.findById(userId).orElse(null);
        if (settings == null) return ResponseEntity.notFound().build();

        if (body.containsKey("theme")) settings.setTheme((String) body.get("theme"));
        if (body.containsKey("scene")) settings.setScene((String) body.get("scene"));
        if (body.containsKey("focusDur")) settings.setFocusDur((Integer) body.get("focusDur"));
        if (body.containsKey("shortDur")) settings.setShortDur((Integer) body.get("shortDur"));
        if (body.containsKey("longDur")) settings.setLongDur((Integer) body.get("longDur"));
        if (body.containsKey("goal")) settings.setGoal((Integer) body.get("goal"));
        if (body.containsKey("chime")) settings.setChime((String) body.get("chime"));
        if (body.containsKey("autoStart")) settings.setAutoStart((Boolean) body.get("autoStart"));

        userSettingsRepository.save(settings);
        return ResponseEntity.ok(Map.of("ok", true));
    }
}
