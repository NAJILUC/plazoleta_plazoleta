package com.pragma.plazoleta.api.rest;

import com.pragma.plazoleta.api.dto.request.CreateRestaurantRequest;
import com.pragma.plazoleta.api.dto.response.DishResponse;
import com.pragma.plazoleta.api.dto.response.RestaurantListResponse;
import com.pragma.plazoleta.api.dto.response.RestaurantResponse;
import com.pragma.plazoleta.api.dto.response.common.PageResponse;
import com.pragma.plazoleta.api.handler.RestaurantHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping(value = "/restaurants", produces = MediaType.APPLICATION_JSON_VALUE)
@PreAuthorize("hasRole('Administrador')")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantHandler restaurantHandler;

    @Operation(summary = "Create a new restaurant")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Restaurant created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Owner user not found or not an owner"
            )
    })
    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(@Valid @RequestBody CreateRestaurantRequest createRestaurantRequest) {
        RestaurantResponse restaurantResponse = restaurantHandler.saveRestaurant(createRestaurantRequest);
        return ResponseEntity
                .status(201)
                .body(restaurantResponse);
    }

    @Operation(summary = "Get all the restaurants")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "All the restaurant"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data"
            )
    })
    @GetMapping
    @PreAuthorize("hasRole('Cliente')")
    public ResponseEntity<PageResponse<RestaurantListResponse>> getAllRestaurants(
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "search", required = false) String search,
            @RequestParam(name = "orderBy", defaultValue = "name") String orderBy,
            @RequestParam(name = "order", defaultValue = "ASC") String order) {
        PageResponse<RestaurantListResponse> restaurants = restaurantHandler.findAll(page, size, search, orderBy, order);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(restaurants);
    }

    @Operation(summary = "Get all the actives dishes by restaurant")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "All the actives dishes"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Restaurant not found"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Category not found"
            )
    })
    @GetMapping("/{id}/dishes")
    @PreAuthorize("hasRole('Cliente')")
    public ResponseEntity<PageResponse<DishResponse>> getAllRestaurantDishes(
            @PathVariable("id") Long id,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "orderBy", defaultValue = "name") String orderBy,
            @RequestParam(name = "order", defaultValue = "ASC") String order,
            @RequestParam(name = "categoryId", required = false) Long categoryId) {
        PageResponse<DishResponse> dishes = restaurantHandler.getAllActives(page, size, orderBy, order, id, categoryId);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(dishes);
    }

}
