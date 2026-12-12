package tn.esprit.spring.autolocnasriayari.security;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import tn.esprit.spring.autolocnasriayari.common.ApiError;
import tn.esprit.spring.autolocnasriayari.entity.Agence;
import tn.esprit.spring.autolocnasriayari.repository.AgenceRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class UserAdminController {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AgenceRepository agenceRepository;

    public record UserRequest(String username, String password, String role, Long agenceId) {
    }

    @GetMapping
    public List<Map<String, Object>> list() {
        List<Map<String, Object>> users = new ArrayList<>();
        userRepository.findAll().forEach(u -> users.add(Map.<String, Object>of(
                "id", u.getId(),
                "username", u.getUsername(),
                "role", u.getRole().name(),
                "clientId", u.getClient() == null ? 0L : u.getClient().getIdClient(),
                "agenceId", u.getAgence() == null ? 0L : u.getAgence().getIdAgence())));
        return users;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody UserRequest request) {
        if (request.username() == null || request.username().isBlank()) {
            return ResponseEntity.badRequest().body(new ApiError(400, "Validation Failed", "Identifiant requis."));
        }
        if (userRepository.findByUsername(request.username()).isPresent()) {
            return ResponseEntity.status(409).body(new ApiError(409, "Conflict", "Cet identifiant existe déjà."));
        }
        Role role = parseRole(request.role());
        String rawPassword = request.password() == null || request.password().isBlank()
                ? "changeme123" : request.password();
        AppUser user = AppUser.builder()
                .username(request.username())
                .password(passwordEncoder.encode(rawPassword))
                .role(role)
                .agence(resolveAgence(role, request.agenceId()))
                .build();
        userRepository.save(user);
        return ResponseEntity.status(201)
                .body(Map.of("id", user.getId(), "username", user.getUsername(), "role", role.name()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody UserRequest request) {
        AppUser user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        if (request.role() != null) {
            user.setRole(parseRole(request.role()));
        }
        if (request.agenceId() != null) {
            user.setAgence(resolveAgence(user.getRole(), request.agenceId()));
        }
        if (request.password() != null && !request.password().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("id", user.getId(), "username", user.getUsername(),
                "role", user.getRole().name()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        AppUser user = userRepository.findById(id).orElse(null);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        if (user.getUsername().equals(authentication.getName())) {
            return ResponseEntity.badRequest().build();
        }
        userRepository.delete(user);
        return ResponseEntity.noContent().build();
    }

    private Agence resolveAgence(Role role, Long agenceId) {
        if (role != Role.AGENCE_ADMIN || agenceId == null) {
            return null;
        }
        return agenceRepository.findById(agenceId).orElse(null);
    }

    private Role parseRole(String role) {
        try {
            return Role.valueOf(role == null ? "CLIENT" : role.toUpperCase());
        } catch (IllegalArgumentException e) {
            return Role.CLIENT;
        }
    }
}
