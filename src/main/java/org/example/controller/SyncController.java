package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.dto.SyncData;
import org.example.service.SyncService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/sync")
@RequiredArgsConstructor
public class SyncController {

    private final SyncService syncService;

    @PostMapping("/upload")
    public ResponseEntity<?> upload(Authentication auth, @RequestBody SyncData data) {
        Long userId = (Long) auth.getPrincipal();
        syncService.upload(userId, data);
        Map<String, Object> result = new HashMap<>();
        result.put("ok", true);
        result.put("message", "同步成功");
        return ResponseEntity.ok(result);
    }

    @GetMapping("/download")
    public ResponseEntity<SyncData> download(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        SyncData data = syncService.download(userId);
        return ResponseEntity.ok(data);
    }
}
