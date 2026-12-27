
package civicsensee.controller;

import civicsensee.dto.LoginRequest;
import civicsensee.dto.LoginResponse;
import civicsensee.entity.User;
import civicsensee.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    @Qualifier("citizenAuthenticationManager")
    private AuthenticationManager authenticationManager;

    @Autowired
    private SecurityContextRepository securityContextRepository;

    // CITIZEN LOGIN
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                        )
                    );

            SecurityContext context =
                    SecurityContextHolder.createEmptyContext();

            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);

            securityContextRepository.saveContext(
                    context, httpRequest, httpResponse);

            User user = userService.getUserByEmail(request.getEmail());

            LoginResponse response = new LoginResponse(
                    "Login successful",
                    true,
                    user.getId(),
                    user.getFullName()
            );

            return ResponseEntity.ok(response);

        } catch (Exception e) {

            SecurityContextHolder.clearContext();

            LoginResponse response = new LoginResponse(
                    "Invalid email or password",
                    false,
                    null,
                    null
            );

            return ResponseEntity.status(401).body(response);
        }
    }

    // CITIZEN LOGOUT
    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            HttpServletRequest request,
            HttpServletResponse response) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        new SecurityContextLogoutHandler().logout(
                request, response, authentication);

        return ResponseEntity.ok("Citizen logged out successfully");
    }
}

