package com.excelabs.keycloak.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KeyCloakHandlerTest {

    @Test
    void testKeyCloakHandler() {
        KeyCloakHandler handler = new KeyCloakHandler();
        assertNotNull(handler);
    }
}
