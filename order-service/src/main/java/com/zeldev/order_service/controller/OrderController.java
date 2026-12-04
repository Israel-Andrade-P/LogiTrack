package com.zeldev.order_service.controller;

import com.zeldev.order_service.request.OrderRequest;
import com.zeldev.order_service.request.OrderStatusRequest;
import com.zeldev.order_service.response.OrderResponse;
import com.zeldev.order_service.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.OK;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order creation, customer queries, cancellation, and lifecycle transitions")
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/place")
    @Operation(summary = "Place an order", description = "Creates an order for the authenticated user and publishes an order-created event.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Order created"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid bearer token")
    })
    public ResponseEntity<OrderResponse> placeOrder(@AuthenticationPrincipal Jwt jwt, @RequestBody @Valid OrderRequest request) {
        String userId = jwt.getSubject();
        var orderResponse = orderService.place(request, userId);
        return ResponseEntity.status(CREATED).body(orderResponse);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an order", description = "Returns the requested order only when it belongs to the authenticated user.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order found"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid bearer token"),
            @ApiResponse(responseCode = "404", description = "Order not found for this user")
    })
    public ResponseEntity<OrderResponse> getOrder(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") String orderId) {
        return ResponseEntity.status(OK).body(orderService.getOrder(orderId, jwt.getSubject()));
    }

    @GetMapping
    @Operation(summary = "List the authenticated user's orders", description = "Returns a page of the current user's orders. Defaults to 20 rows sorted by creation time descending.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of orders returned"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid bearer token")
    })
    public ResponseEntity<Page<OrderResponse>> getOrdersByCustomer(
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.status(OK).body(orderService.getOrdersByCustomer(jwt.getSubject(), pageable));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all orders", description = "Returns a page of all orders. Requires the ADMIN role.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of orders returned"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid bearer token"),
            @ApiResponse(responseCode = "403", description = "Caller does not have the ADMIN role")
    })
    public ResponseEntity<Page<OrderResponse>> getOrders(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.status(OK).body(orderService.getOrders(pageable));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel an order", description = "Cancels the authenticated user's order if it is still CREATED and publishes a status-updated event.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order cancelled"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid bearer token"),
            @ApiResponse(responseCode = "404", description = "Order not found for this user"),
            @ApiResponse(responseCode = "409", description = "Order is no longer cancellable")
    })
    public ResponseEntity<OrderResponse> cancelOrder(@AuthenticationPrincipal Jwt jwt, @PathVariable("id") String orderId) {
        return ResponseEntity.status(OK).body(orderService.cancelOrder(orderId, jwt.getSubject()));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'DOOR_DASHER')")
    @Operation(summary = "Advance an order status", description = "Changes the order status to the requested next status. Requires ADMIN or DOOR_DASHER.", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order status updated"),
            @ApiResponse(responseCode = "400", description = "Request validation failed"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid bearer token"),
            @ApiResponse(responseCode = "403", description = "Caller lacks the required role"),
            @ApiResponse(responseCode = "404", description = "Order not found"),
            @ApiResponse(responseCode = "409", description = "Invalid order status transition")
    })
    public ResponseEntity<OrderResponse> updateStatus(@PathVariable("id") String orderId, @RequestBody @Valid OrderStatusRequest request) {
        return ResponseEntity.status(OK).body(orderService.transitionOrder(orderId, request.status()));
    }
}
