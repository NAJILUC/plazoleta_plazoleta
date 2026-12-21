package com.pragma.plazoleta.api.rest;

import com.pragma.plazoleta.api.dto.request.CreateOrderRequest;
import com.pragma.plazoleta.api.dto.request.DeliveredOrderRequest;
import com.pragma.plazoleta.api.dto.response.OrderDetailResponse;
import com.pragma.plazoleta.api.dto.response.OrderEmployeeResponse;
import com.pragma.plazoleta.api.dto.response.OrderResponse;
import com.pragma.plazoleta.api.dto.response.common.PageResponse;
import com.pragma.plazoleta.api.handler.OrderHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping(value = "/orders", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class OrderController {

    private final OrderHandler orderHandler;

    @Operation(summary = "Create a new order")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Order created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "User has active order"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid dishes data"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Restaurant not found"
            )
    })
    @PostMapping
    @PreAuthorize("hasRole('Cliente')")
    public ResponseEntity<OrderResponse> createOrder(@AuthenticationPrincipal Jwt jwt,
                                                     @Valid @RequestBody CreateOrderRequest createOrderRequest) {
        Long userLoggedId = jwt.getClaim("userId");
        OrderResponse orderResponse = orderHandler.createOrder(createOrderRequest, userLoggedId);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(orderResponse);
    }

    @Operation(summary = "Get orders")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Orders"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid employee data"
            )
    })
    @GetMapping
    @PreAuthorize("hasRole('Empleado')")
    public ResponseEntity<PageResponse<OrderDetailResponse>> getOrders(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "orderBy", defaultValue = "fecha") String orderBy,
            @RequestParam(name = "order", defaultValue = "ASC") String order,
            @Parameter(
                    description = "Filter orders by status",
                    schema = @Schema(
                            allowableValues = {
                                    "PENDIENTE", "EN_PREPARACION", "LISTO", "ENTREGADO", "CANCELADO"
                            }
                    )
            )
            @RequestParam(name = "orderStatus", required = false) String orderStatus) {
        Long userLoggedId = jwt.getClaim("userId");
        PageResponse<OrderDetailResponse> orders = orderHandler.getOrders(page, size, orderBy, order, userLoggedId, orderStatus);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(orders);
    }

    @Operation(summary = "Assign a order to the user logged")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Order assigned"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid employee data"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Order not found"
            )
    })
    @PatchMapping("/{id}/assign")
    @PreAuthorize("hasRole('Empleado')")
    public ResponseEntity<Void> assignOrder(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {
        Long userLoggedId = jwt.getClaim("userId");
        orderHandler.assignOrder(id, userLoggedId);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(null);
    }

    @Operation(summary = "Mark a order as ready")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Order marked"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid employee data"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Order not found"
            )
    })
    @PatchMapping("/{id}/mark-rady")
    @PreAuthorize("hasRole('Empleado')")
    public ResponseEntity<Void> marAsReady(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {
        Long userLoggedId = jwt.getClaim("userId");
        orderHandler.markAsReady(id, userLoggedId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Mark a order as delivered")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Order marked"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid employee data"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid pin"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Order not found"
            )
    })
    @PatchMapping("/{id}/delivered")
    @PreAuthorize("hasRole('Empleado')")
    public ResponseEntity<Void> markAsDelivered(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt,
                                               @RequestBody @Valid DeliveredOrderRequest deliveredOrderRequest) {
        Long userLoggedId = jwt.getClaim("userId");
        orderHandler.markAsDelivered(id, userLoggedId, deliveredOrderRequest);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Cancel a order")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Order canceled"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid employee data"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid order status"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Order not found"
            )
    })
    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('Cliente')")
    public ResponseEntity<Void> cancelOrder(@PathVariable("id") Long id, @AuthenticationPrincipal Jwt jwt) {
        Long userLoggedId = jwt.getClaim("userId");
        orderHandler.cancelOrder(id, userLoggedId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get delivered orders")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Delivered orders"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid data"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User has not restaurant"
            )
    })
    @GetMapping("/delivered")
    @PreAuthorize("hasRole('Propietario')")
    public ResponseEntity<List<OrderEmployeeResponse>> findOrderEmployeeByOwner(@AuthenticationPrincipal Jwt jwt) {
        Long userLoggedId = jwt.getClaim("userId");
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(orderHandler.findOrderEmployeeByOwner(userLoggedId));
    }
}
