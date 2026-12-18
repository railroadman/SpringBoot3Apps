package com.example.oauth;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository users;

    public CustomOAuth2UserService(UserRepository users) {
        this.users = users;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) {
        OAuth2User oauth = super.loadUser(request);
        String provider = request.getClientRegistration().getRegistrationId();
        String nameAttr = request.getClientRegistration().getProviderDetails()
                .getUserInfoEndpoint().getUserNameAttributeName();
        Map<String, Object> a = oauth.getAttributes();
        String providerId = String.valueOf(a.get(nameAttr));

        AppUser u = users.findByProviderAndProviderId(provider, providerId).orElseGet(AppUser::new);
        u.setProvider(provider);
        u.setProviderId(providerId);
        // GitHub: login/avatar_url; Google: name/picture
        u.setName(String.valueOf(a.getOrDefault("name", a.get("login"))));
        u.setEmail((String) a.get("email"));
        u.setAvatarUrl((String) a.getOrDefault("avatar_url", a.get("picture")));
        u.setLastLogin(Instant.now());
        u = users.save(u);

        Map<String, Object> attrs = new HashMap<>(a);
        attrs.put("appUserId", u.getId());
        return new DefaultOAuth2User(oauth.getAuthorities(), attrs, nameAttr);
    }
}