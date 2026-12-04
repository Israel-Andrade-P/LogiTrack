package com.zeldev.tracking_service.controller;

import com.zeldev.tracking_service.response.TrackingResponse;
import com.zeldev.tracking_service.service.TrackingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Tracking", description = "Order tracking history")
public class TrackingController {
    private final TrackingService trackingService;

    @GetMapping("/orders/{orderId}")
    @Operation(summary = "Get order history", description = "Returns tracking events for the requested order owned by the authenticated user, in chronological order.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Tracking history returned; the list is empty if there are no recorded events"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid bearer token")
    })
    public ResponseEntity<List<TrackingResponse>> getOrderHistory(
            @PathVariable String orderId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(trackingService.getOrderHistory(orderId, jwt.getSubject()));
    }
}
