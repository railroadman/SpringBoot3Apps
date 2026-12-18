package com.example.oauth;

import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.HtmlUtils;

@RestController
public class HomeController {

    private final UserRepository users;

    public HomeController(UserRepository users) {
        this.users = users;
    }

    @GetMapping(value = "/", produces = MediaType.TEXT_HTML_VALUE)
    String home(@AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) {
            return "<h1>Login</h1><a href='/oauth2/authorization/github'>GitHub</a> | "
                    + "<a href='/oauth2/authorization/google'>Google</a>";
        }
        AppUser u = users.findById(((Number) principal.getAttribute("appUserId")).longValue()).orElseThrow();
        return "<h1>Hello, " + HtmlUtils.htmlEscape(String.valueOf(u.getName())) + "</h1><ul>"
                + "<li>id: " + u.getId() + "</li>"
                + "<li>provider: " + u.getProvider() + "</li>"
                + "<li>email: " + HtmlUtils.htmlEscape(String.valueOf(u.getEmail())) + "</li>"
                + "<li>lastLogin: " + u.getLastLogin() + "</li></ul>"
                + "<form method='post' action='/logout'><button>Logout</button></form>";
    }
}