package com.pragma.plazoleta.api.rest;

import com.pragma.plazoleta.api.dto.request.CreateOrderRequest;
import com.pragma.plazoleta.api.dto.response.OrderResponse;
import com.pragma.plazoleta.api.handler.OrderHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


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
    public ResponseEntity<OrderResponse> createOrder(@AuthenticationPrincipal Jwt jwt,
                                                     @Valid @RequestBody CreateOrderRequest createOrderRequest) {
        Long userLoggedId = jwt.getClaim("userId");
        OrderResponse orderResponse = orderHandler.createOrder(createOrderRequest, userLoggedId);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(orderResponse);
    }
}
