package cm.udo.platform.enrollment.web;

/*
 * ==========================================================================
 * ResultController : resultats (OPTIONNEL)
 * ==========================================================================
 * ROLE : GET /api/results/me, POST /api/results (REGISTRAR).
 *
 * ACTIONS A MENER :
 *   1. Deleguer a ResultService.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.web.bind.annotation.*
 */
import cm.udo.platform.enrollment.service.ResultService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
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
    public ResponseEntity<List<ResultService.ResultView>> getMyResults(Authentication authentication) {
        List<ResultService.ResultView> results = resultService.getMyResults(authentication);
        return ResponseEntity.ok(results);
    }

    @PostMapping
    @PreAuthorize("hasRole('REGISTRAR')")
    public ResponseEntity<ResultService.ResultView> createResult(
            @Valid @RequestBody ResultService.CreateResultCommand command,
            Authentication authentication
    ) {
        ResultService.ResultView created = resultService.createResult(command, authentication);
        URI location = URI.create("/api/results/" + created.id());
        return ResponseEntity.created(location).body(created);
    }
}