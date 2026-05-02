package com.chendev.nearbite.integration;

import com.chendev.nearbite.IntegrationTestBase;
import com.chendev.nearbite.security.JwtTokenProvider;
import com.chendev.nearbite.security.UserPrincipal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class SecurityIntegrationTest extends IntegrationTestBase {

    @Autowired private MockMvc mockMvc;
    @Autowired private JwtTokenProvider tokenProvider;

    @Test
    void publicEndpointsAccessibleWithoutAuth() throws Exception {
        mockMvc.perform(get("/api/restaurants"))
                .andExpect(status().isOk());
    }

    @Test
    void unauthenticatedCannotAccessProtectedEndpoint() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void customerCannotCreateRestaurant() throws Exception {
        mockMvc.perform(post("/api/restaurants")
                        .header("Authorization", "Bearer " + tokenForRole("CUSTOMER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void ownerCannotCancelOrder() throws Exception {
        // must be 403 from Spring Security, not 404 from service.
        // if this returns 404, the SecurityConfig rule for /orders/*/cancel is missing
        mockMvc.perform(put("/api/orders/1/cancel")
                        .header("Authorization", "Bearer " + tokenForRole("OWNER")))
                .andExpect(status().isForbidden());
    }

    private String tokenForRole(String role) {
        UserPrincipal principal = new UserPrincipal(99L, "test@test.com", role);
        return tokenProvider.generateToken(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
    }
}