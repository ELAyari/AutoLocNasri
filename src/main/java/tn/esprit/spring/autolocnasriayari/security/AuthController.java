package tn.esprit.spring.autolocnasriayari.security;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import tn.esprit.spring.autolocnasriayari.common.ApiError;
import tn.esprit.spring.autolocnasriayari.entity.Client;
import tn.esprit.spring.autolocnasriayari.entity.Reservation;
import tn.esprit.spring.autolocnasriayari.entity.StatutReservation;
import tn.esprit.spring.autolocnasriayari.repository.ReservationRepository;
import tn.esprit.spring.autolocnasriayari.service.Interface.IClientService;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AppUserRepository userRepository;
    private final IClientService clientService;
    private final ReservationRepository reservationRepository;
    private final PasswordEncoder passwordEncoder;

    public record RegisterRequest(String username, String password, String nom, String prenom,
                                  String email, String telephone, String numPermis) {
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("token", token.getToken(), "headerName", token.getHeaderName());
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        if (authentication == null || "anonymousUser".equals(authentication.getPrincipal())) {
            return ResponseEntity.status(401).build();
        }
        return userRepository.findByUsername(authentication.getName())
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(Map.<String, Object>of(
                        "username", u.getUsername(),
                        "role", u.getRole().name(),
                        "clientId", u.getClient() == null ? 0L : u.getClient().getIdClient(),
                        "agenceId", u.getAgence() == null ? 0L : u.getAgence().getIdAgence(),
                        "agenceNom", u.getAgence() == null ? "" : u.getAgence().getNom())))
                .orElseGet(() -> ResponseEntity.status(401).build());
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (request.username() == null || request.username().isBlank()
                || request.password() == null || request.password().length() < 6) {
            return ResponseEntity.badRequest().body(new ApiError(400, "Validation Failed",
                    "Identifiant requis et mot de passe de 6 caractères minimum."));
        }
        if (userRepository.findByUsername(request.username()).isPresent()) {
            return ResponseEntity.status(409).body(new ApiError(409, "Conflict", "Cet identifiant existe déjà."));
        }
        Client client = Client.builder()
                .nom(request.nom())
                .prenom(request.prenom())
                .email(request.email())
                .telephone(request.telephone())
                .numPermis(request.numPermis())
                .dateInscription(LocalDate.now())
                .build();
        client = clientService.creer(client);
        AppUser user = AppUser.builder()
                .username(request.username())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.CLIENT)
                .client(client)
                .build();
        userRepository.save(user);
        return ResponseEntity.status(201)
                .body(Map.of("username", user.getUsername(), "role", user.getRole().name()));
    }

    @GetMapping("/reservations")
    public List<Reservation> mesReservations(Authentication authentication) {
        AppUser user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        if (user.getClient() == null) {
            return List.of();
        }
        long clientId = user.getClient().getIdClient();
        List<Reservation> mine = new ArrayList<>();
        reservationRepository.findAll().forEach(r -> {
            if (r.getClient() != null && r.getClient().getIdClient() == clientId) {
                mine.add(r);
            }
        });
        return mine;
    }

    @PutMapping("/reservations/{id}/annuler")
    public ResponseEntity<?> annuler(@PathVariable Long id, Authentication authentication) {
        AppUser user = userRepository.findByUsername(authentication.getName()).orElseThrow();
        Reservation reservation = reservationRepository.findById(id).orElse(null);
        if (reservation == null || user.getClient() == null || reservation.getClient() == null
                || reservation.getClient().getIdClient() != user.getClient().getIdClient()) {
            return ResponseEntity.status(404).body(new ApiError(404, "Not Found", "Réservation introuvable."));
        }
        if (reservation.getStatut() != StatutReservation.EN_ATTENTE) {
            return ResponseEntity.badRequest().body(new ApiError(400, "Bad Request",
                    "Seules les réservations en attente peuvent être annulées."));
        }
        reservation.setStatut(StatutReservation.ANNULEE);
        reservationRepository.save(reservation);
        return ResponseEntity.ok(reservation);
    }
}
