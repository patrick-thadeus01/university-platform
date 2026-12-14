package cm.udo.platform.enrollment.web;

/*
- ==========================================================================
- CourseController : catalogue
- ==========================================================================
- ROLE : GET /api/courses.
 *
- ACTIONS A MENER :
-   1. @PreAuthorize STUDENT ou REGISTRAR ; renvoyer la liste (200).
 *
- IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
-   - org.springframework.web.bind.annotation.*
-   - org.springframework.security.access.prepost.PreAuthorize
 */
import cm.udo.platform.enrollment.domain.Course;
import cm.udo.platform.enrollment.repository.CourseRepository;
import cm.udo.platform.enrollment.web.dto.CourseResponse;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseRepository courseRepository;

    public CourseController(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'REGISTRAR')")
    public ResponseEntity<List<CourseResponse>> getCourses(
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) String level
    ) {
        List<Course> courses = courseRepository.findAll().stream()
                .filter(course -> academicYear == null || academicYear.isBlank()
                        || academicYear.equalsIgnoreCase(course.getSemester()))
                .filter(course -> level == null || level.isBlank()
                        || level.equalsIgnoreCase(course.getLevel()))
                .toList();

        List<CourseResponse> responses = courses.stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    private CourseResponse toResponse(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getCode(),
                course.getTitle(),
                course.getSemester(),
                course.getLevel(),
                course.getCredits(),
                course.getCapacity(),
                course.getReservedSeats(),
                BigDecimal.valueOf(course.getFee())
        );
    }
}