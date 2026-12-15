package cm.udo.platform.enrollment.web;

import cm.udo.platform.enrollment.domain.Course;
import cm.udo.platform.enrollment.service.CourseService;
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

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'REGISTRAR')")
    public ResponseEntity<List<CourseResponse>> getCourses(
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) String level
    ) {
        List<Course> courses = courseService.list(level, academicYear);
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
