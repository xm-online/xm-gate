package com.icthh.xm.gate.web.rest;

import com.icthh.xm.commons.permission.service.PermissionCheckService;
import com.icthh.xm.gate.IntegrationTest;
import com.icthh.xm.gate.service.GatewayServiceInstanceService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@IntegrationTest
class GatewayResourceIntTest {

    private static final String ROUTE_GET_LIST = "ROUTE.GET_LIST";

    @Autowired
    private GatewayResource gatewayResource;

    @MockitoBean
    private DiscoveryClient discoveryClient;

    @MockitoBean
    private GatewayServiceInstanceService gatewayServiceInstanceService;

    @MockitoBean
    private PermissionCheckService permissionCheckService;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext()
            .setAuthentication(new TestingAuthenticationToken("user", null, "ROLE_USER"));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void shouldDenyActiveRoutesBeforeCallingServicesWithoutPrivilege() {
        when(permissionCheckService.hasPermission(any(Authentication.class), any(), eq(ROUTE_GET_LIST)))
            .thenReturn(false);

        assertThrows(AccessDeniedException.class, () -> gatewayResource.activeRoutes());

        verifyNoInteractions(discoveryClient, gatewayServiceInstanceService);
    }

    @Test
    void shouldReturnActiveRoutesWithPrivilege() {
        when(permissionCheckService.hasPermission(any(Authentication.class), any(), eq(ROUTE_GET_LIST)))
            .thenReturn(true);
        when(discoveryClient.getServices()).thenReturn(List.of());

        assertEquals(List.of(), gatewayResource.activeRoutes());

        verify(discoveryClient).getServices();
    }
}
