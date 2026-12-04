package com.zeldev.delivery_service.controller;

import com.zeldev.delivery_service.response.DeliveryResponse;
import com.zeldev.delivery_service.service.DeliveryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/deliveries")
@RequiredArgsConstructor
@Tag(name = "Deliveries", description = "Courier delivery assignments and administrator queries")
public class DeliveryController {
    private final DeliveryService service;

    @GetMapping("/mine")
    @PreAuthorize("hasRole('DOOR_DASHER')")
    @Operation(summary = "List my deliveries", description = "Returns a page of deliveries assigned to the authenticated courier.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of assigned deliveries returned"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid bearer token"),
            @ApiResponse(responseCode = "403", description = "Caller does not have the DOOR_DASHER role")
    })
    public ResponseEntity<Page<DeliveryResponse>> getMyDeliveries(
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(service.getCourierDeliveries(jwt.getSubject(), pageable));
    }

    @GetMapping("/{orderId}")
    @PreAuthorize("hasRole('DOOR_DASHER')")
    @Operation(summary = "Get my delivery for an order", description = "Returns the delivery only if it is assigned to the authenticated courier.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Delivery returned"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid bearer token"),
            @ApiResponse(responseCode = "403", description = "Caller does not have the DOOR_DASHER role"),
            @ApiResponse(responseCode = "404", description = "Delivery not found for this courier")
    })
    public ResponseEntity<DeliveryResponse> getMyDelivery(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String orderId
    ) {
        return ResponseEntity.ok(service.getCourierDelivery(orderId, jwt.getSubject()));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all deliveries", description = "Returns a page of all deliveries. Requires the ADMIN role.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of deliveries returned"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid bearer token"),
            @ApiResponse(responseCode = "403", description = "Caller does not have the ADMIN role")
    })
    public ResponseEntity<Page<DeliveryResponse>> getAllDeliveries(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        return ResponseEntity.ok(service.getAllDeliveries(pageable));
    }
}
