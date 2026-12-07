package com.pragma.plazoleta.api.rest;

import com.pragma.plazoleta.api.dto.request.CreateDishRequest;
import com.pragma.plazoleta.api.dto.request.CreateRestaurantRequest;
import com.pragma.plazoleta.api.dto.response.DishResponse;
import com.pragma.plazoleta.api.dto.response.RestaurantResponse;
import com.pragma.plazoleta.api.handler.DishHandler;
import com.pragma.plazoleta.api.handler.RestaurantHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping(value = "/dishes", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class DishController {

    private final DishHandler dishHandler;

    @Operation(summary = "Create a new dish")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Dish created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request data"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Restaurant by owner not found"
            )
    })
    @PostMapping
    public ResponseEntity<DishResponse> createDish(@Valid @RequestBody CreateDishRequest createDishRequest) {
        DishResponse dishResponse = dishHandler.saveDish(createDishRequest);
        return ResponseEntity
                .status(201)
                .body(dishResponse);
    }

}
