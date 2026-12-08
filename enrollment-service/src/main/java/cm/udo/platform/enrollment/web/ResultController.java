package cm.udo.platform.enrollment.web;

/*
- ==========================================================================
- ResultController : resultats (OPTIONNEL)
- ==========================================================================
- ROLE : GET /api/results/me, POST /api/results (REGISTRAR).
 *
- ACTIONS A MENER :
-   1. Deleguer a ResultService.
 *
- IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
-   - org.springframework.web.bind.annotation.*
 */
import cm.udo.platform.enrollment.domain.Result;
import cm.udo.platform.enrollment.security.JwtAuthFilter.JwtService.JwtClaims;
import cm.udo.platform.enrollment.service.ResultService;
import cm.udo.platform.enrollment.web.error.GlobalExceptionHandler.UnauthorizedException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/results")
public class ResultController {

    private final ResultService resultService;

    public ResultController(ResultService resultService) {
        this.resultService = resultService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<ResultView>> getMyResults(
            @RequestParam(required = false) String academicYear,
            Authentication authentication
    ) {
        UUID studentId = extractStudentId(authentication);
        List<ResultView> results = resultService.myResults(studentId, academicYear).stream()
                .map(this::toView)
                .toList();
        return ResponseEntity.ok(results);
    }

    @PostMapping
    @PreAuthorize("hasRole('REGISTRAR')")
    public ResponseEntity<ResultView> createResult(
            @Valid @RequestBody CreateResultCommand command,
            Authentication authentication
    ) {
        UUID studentId = (command.studentId() != null)
                ? command.studentId()
                : extractStudentId(authentication);
        Result saved = resultService.save(
                studentId,
                command.courseId(),
                command.academicYear(),
                command.score()
        );
        ResultView body = toView(saved);
        URI location = URI.create("/api/results/" + saved.getId());
        return ResponseEntity.created(location).body(body);
    }

    private UUID extractStudentId(Authentication authentication) {
        if (authentication == null) {
            throw new UnauthorizedException("Authentification requise");
        }
        Object details = authentication.getDetails();
        if (details instanceof UUID studentId) {
            return studentId;
        }
        if (details instanceof String detailsStr && !detailsStr.isBlank()) {
            try {
                return UUID.fromString(detailsStr.trim());
            } catch (IllegalArgumentException ignored) {
                // fallback ci-dessous
            }
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof JwtClaims claims && claims.studentId() != null) {
            return claims.studentId();
        }
        try {
            return UUID.fromString(authentication.getName());
        } catch (IllegalArgumentException ex) {
            throw new UnauthorizedException("Identifiant étudiant absent ou invalide dans le jeton");
        }
    }

    private ResultView toView(Result result) {
        UUID courseId = (result.getCourse() != null) ? result.getCourse().getId() : null;
        return new ResultView(
                result.getId(),
                result.getStudentId(),
                courseId,
                result.getAcademicYear(),
                result.getScore()
        );
    }

    public record CreateResultCommand(
            @NotNull UUID studentId,
            @NotNull UUID courseId,
            @NotBlank String academicYear,
            double score
    ) {
    }

    public record ResultView(
            UUID id,
            UUID studentId,
            UUID courseId,
            String academicYear,
            double score
    ) {
    }
}