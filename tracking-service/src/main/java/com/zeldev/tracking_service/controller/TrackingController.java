package com.zeldev.tracking_service.controller;

import com.zeldev.tracking_service.response.TrackingResponse;
import com.zeldev.tracking_service.service.TrackingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/tracking")
@RequiredArgsConstructor
public class TrackingController {
    private final TrackingService trackingService;

    @GetMapping("/orders/{orderId}")
    public ResponseEntity<List<TrackingResponse>> getOrderHistory(
            @PathVariable String orderId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(trackingService.getOrderHistory(orderId, jwt.getSubject()));
    }
}
