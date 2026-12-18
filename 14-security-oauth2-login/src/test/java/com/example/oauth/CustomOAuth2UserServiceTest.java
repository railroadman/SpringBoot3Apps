package com.example.oauth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.OAuth2AccessToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.client.RestOperations;

class CustomOAuth2UserServiceTest {

    private UserRepository repo;
    private RestOperations rest;
    private CustomOAuth2UserService service;
    private OAuth2UserRequest request;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        repo = mock(UserRepository.class);
        rest = mock(RestOperations.class);
        service = new CustomOAuth2UserService(repo);
        service.setRestOperations(rest);

        ClientRegistration reg = ClientRegistration.withRegistrationId("github")
                .clientId("id").clientSecret("secret")
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .redirectUri("http://localhost/cb")
                .authorizationUri("http://localhost/auth")
                .tokenUri("http://localhost/token")
                .userInfoUri("http://localhost/user")
                .userNameAttributeName("id")
                .build();
        OAuth2AccessToken token = new OAuth2AccessToken(OAuth2AccessToken.TokenType.BEARER, "tok",
                Instant.now(), Instant.now().plusSeconds(60));
        request = new OAuth2UserRequest(reg, token);

        when(repo.save(any(AppUser.class))).thenAnswer(i -> i.getArgument(0));
    }

    @SuppressWarnings("unchecked")
    private void userInfo(Map<String, Object> body) {
        when(rest.exchange(any(RequestEntity.class), any(ParameterizedTypeReference.class)))
                .thenReturn(ResponseEntity.ok(body));
    }

    @Test
    void createsNewUser() {
        userInfo(Map.of("id", 42, "login", "octo", "email", "o@x.io", "avatar_url", "http://a/1"));
        when(repo.findByProviderAndProviderId("github", "42")).thenReturn(Optional.empty());

        OAuth2User result = service.loadUser(request);

        ArgumentCaptor<AppUser> cap = ArgumentCaptor.forClass(AppUser.class);
        verify(repo).save(cap.capture());
        AppUser saved = cap.getValue();
        assertThat(saved.getProvider()).isEqualTo("github");
        assertThat(saved.getProviderId()).isEqualTo("42");
        assertThat(saved.getName()).isEqualTo("octo");
        assertThat(saved.getEmail()).isEqualTo("o@x.io");
        assertThat(saved.getAvatarUrl()).isEqualTo("http://a/1");
        assertThat(saved.getLastLogin()).isNotNull();
        assertThat(result.getName()).isEqualTo("42");
        assertThat(result.getAttributes()).containsKey("appUserId");
    }

    @Test
    void updatesExistingUser() {
        AppUser existing = new AppUser();
        existing.setName("old");
        existing.setProvider("github");
        existing.setProviderId("42");
        when(repo.findByProviderAndProviderId("github", "42")).thenReturn(Optional.of(existing));
        userInfo(Map.of("id", 42, "name", "New Name", "email", "n@x.io", "picture", "http://p/2"));

        service.loadUser(request);

        assertThat(existing.getName()).isEqualTo("New Name");
        assertThat(existing.getEmail()).isEqualTo("n@x.io");
        assertThat(existing.getAvatarUrl()).isEqualTo("http://p/2");
        assertThat(existing.getLastLogin()).isNotNull();
        verify(repo).save(existing);
    }
}
