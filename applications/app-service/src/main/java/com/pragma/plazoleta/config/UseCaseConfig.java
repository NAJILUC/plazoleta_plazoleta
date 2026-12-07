package com.pragma.plazoleta.config;

import com.pragma.plazoleta.model.restaurant.gateways.RestaurantRepository;
import com.pragma.plazoleta.model.user.getaways.UserGateway;
import com.pragma.plazoleta.usecase.restaurant.RestaurantUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public RestaurantUseCase restaurantUseCase(
            RestaurantRepository restaurantRepository,
            UserGateway userGateway
    ) {
        return new RestaurantUseCase(
                restaurantRepository,
                userGateway
        );
    }
}
