package com.zeldev.auth_service.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class UserDetailsServiceImplTests {
    private static final String USER_SERVICE_URL = "http://user-service";
    private static final String CREDENTIALS_PATH = "/internal/users/credentials?email=kate@example.com";
    private static final String USERNAME = "auth-service";
    private static final String PASSWORD = "internal-secret";

    @Test
    @DisplayName("Should load Spring Security user details from User Service using Basic Auth")
    void loadUserByUsernameTest() {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var userDetailsService = new UserDetailsServiceImpl(builder, USER_SERVICE_URL, USERNAME, PASSWORD);
        var basicCredentials = Base64.getEncoder().encodeToString(
                (USERNAME + ":" + PASSWORD).getBytes(StandardCharsets.UTF_8)
        );

        server.expect(requestTo(USER_SERVICE_URL + CREDENTIALS_PATH))
                .andExpect(method(HttpMethod.GET))
                .andExpect(header("Authorization", "Basic " + basicCredentials))
                .andRespond(withSuccess("""
                        {
                          "userId": "user-123",
                          "passwordHash": "encoded-password",
                          "role": "USER"
                        }
                        """, MediaType.APPLICATION_JSON));

        var userDetails = userDetailsService.loadUserByUsername("kate@example.com");

        assertThat(userDetails.getUsername()).isEqualTo("user-123");
        assertThat(userDetails.getPassword()).isEqualTo("encoded-password");
        assertThat(userDetails.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_USER");
        server.verify();
    }

    @Test
    @DisplayName("Should throw UsernameNotFoundException when User Service returns 404")
    void loadMissingUserTest() {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var userDetailsService = new UserDetailsServiceImpl(builder, USER_SERVICE_URL, USERNAME, PASSWORD);

        server.expect(requestTo(USER_SERVICE_URL + CREDENTIALS_PATH))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("kate@example.com"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found");
        server.verify();
    }

    @Test
    @DisplayName("Should report an internal authentication service error when User Service is unavailable")
    void loadUserWhenUserServiceUnavailableTest() {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var userDetailsService = new UserDetailsServiceImpl(builder, USER_SERVICE_URL, USERNAME, PASSWORD);

        server.expect(requestTo(USER_SERVICE_URL + CREDENTIALS_PATH))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("kate@example.com"))
                .isInstanceOf(InternalAuthenticationServiceException.class)
                .hasMessage("Unable to retrieve credentials from User Service");
        server.verify();
    }
}
