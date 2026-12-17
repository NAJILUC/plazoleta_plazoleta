package com.pragma.plazoleta.api.rest;

import com.pragma.plazoleta.api.dto.request.CreateDishRequest;
import com.pragma.plazoleta.api.dto.request.UpdateDishRequest;
import com.pragma.plazoleta.api.dto.response.DishResponse;
import com.pragma.plazoleta.api.handler.DishHandler;
import io.swagger.v3.oas.annotations.Operation;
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


@RestController
@RequestMapping(value = "/dishes", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@PreAuthorize("hasRole('Propietario')")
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
    public ResponseEntity<DishResponse> createDish(@AuthenticationPrincipal Jwt jwt,
                                                   @Valid @RequestBody CreateDishRequest createDishRequest) {
        Long userLoggedId = jwt.getClaim("userId");
        DishResponse dishResponse = dishHandler.saveDish(userLoggedId, createDishRequest);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(dishResponse);
    }

    @Operation(summary = "Update a dish")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Dish updated successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Dish not found"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Restaurant by owner not found"
            )
    })
    @PatchMapping("/{id}")
    public ResponseEntity<Void> updateDish(@AuthenticationPrincipal Jwt jwt,
                                           @Valid @RequestBody UpdateDishRequest updateDishRequest,
                                           @PathVariable("id") Long id) {
        Long userLoggedId = jwt.getClaim("userId");
        dishHandler.updateDish(userLoggedId, updateDishRequest, id);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(null);
    }

    @Operation(summary = "Change dish status")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "204",
                    description = "Dish updated successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Dish not found"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Restaurant by owner not found"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dish not from the owner restaurant"
            )
    })
    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> changeDishStatus(@AuthenticationPrincipal Jwt jwt,
                                                 @PathVariable("id") Long id) {
        Long userLoggedId = jwt.getClaim("userId");
        dishHandler.changeDishStatus(userLoggedId, id);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(null);
    }

}
