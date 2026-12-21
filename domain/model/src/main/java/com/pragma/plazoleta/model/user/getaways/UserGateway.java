package com.pragma.plazoleta.model.user.getaways;

import com.pragma.plazoleta.model.user.BasicUserData;

public interface UserGateway {

    void validateOwner(Long userId);

    BasicUserData getClientData(Long userId);

    BasicUserData getClientLoggedData();
}
