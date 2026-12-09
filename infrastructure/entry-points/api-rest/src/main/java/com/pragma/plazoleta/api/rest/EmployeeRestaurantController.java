package com.pragma.plazoleta.api.rest;

import com.pragma.plazoleta.api.dto.request.CreateEmployeeRestaurantRequest;
import com.pragma.plazoleta.api.handler.EmployeeRestaurantHandler;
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
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping(value = "/employees-restaurants", produces = MediaType.APPLICATION_JSON_VALUE)
@PreAuthorize("hasRole('Propietario')")
@RequiredArgsConstructor
public class EmployeeRestaurantController {

    private final EmployeeRestaurantHandler employeeRestaurantHandler;

    @Operation(summary = "Create a new employee restaurant relation")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Employee restaurant created successfully"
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
    public ResponseEntity<Void> createEmployeeRestaurant(@AuthenticationPrincipal Jwt jwt,
                                                         @Valid @RequestBody CreateEmployeeRestaurantRequest createEmployeeRestaurantRequest) {
        Long userLoggedId = jwt.getClaim("userId");
        employeeRestaurantHandler.saveEmployeeRestaurant(userLoggedId, createEmployeeRestaurantRequest);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(null);
    }

}
