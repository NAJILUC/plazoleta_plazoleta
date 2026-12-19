package com.pragma.plazoleta.model.user.getaways;

import com.pragma.plazoleta.model.user.ClientUserData;

public interface UserGateway {

    void validateOwner(Long userId);

    ClientUserData getClientData(Long userId);

    ClientUserData getClientLoggedData();
}
