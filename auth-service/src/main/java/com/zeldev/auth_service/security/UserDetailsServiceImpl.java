package com.zeldev.auth_service.security;

import com.zeldev.auth_service.response.UserCredentialsResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private final RestClient restClient;

    public UserDetailsServiceImpl(
            RestClient.Builder restClientBuilder,
            @Value("${user-service.url}") String userServiceUrl,
            @Value("${user-service.username}") String username,
            @Value("${user-service.password}") String password
    ) {
        this.restClient = restClientBuilder
                .baseUrl(userServiceUrl)
                .defaultHeaders(headers -> headers.setBasicAuth(username, password))
                .build();
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        try {
            var credentials = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/internal/users/credentials")
                            .queryParam("email", email)
                            .build())
                    .retrieve()
                    .body(UserCredentialsResponse.class);

            if (credentials == null) {
                throw new InternalAuthenticationServiceException("User Service returned an empty credential response");
            }

            return User.withUsername(credentials.userId())
                    .password(credentials.passwordHash())
                    .roles(credentials.role())
                    .build();
        } catch (HttpClientErrorException.NotFound exception) {
            throw new UsernameNotFoundException("User not found", exception);
        } catch (RestClientException exception) {
            throw new InternalAuthenticationServiceException("Unable to retrieve credentials from User Service", exception);
        }
    }
}
