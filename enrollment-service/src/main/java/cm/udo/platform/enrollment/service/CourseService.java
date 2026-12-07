package cm.udo.platform.enrollment.service;

/*
 * ==========================================================================
 * CourseService : catalogue
 * ==========================================================================
 * ROLE : Lister les UE.
 *
 * ACTIONS A MENER :
 *   1. list : avec @Cacheable (1 h) ; filtre niveau et semestre.
 *
 * IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
 *   - org.springframework.cache.annotation.Cacheable
 *   - org.springframework.stereotype.Service
 */
import cm.udo.platform.enrollment.domain.Course;
import cm.udo.platform.enrollment.repository.CourseRepository;
import java.util.List;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CourseService {

    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "courses", key = "T(java.util.Objects).toString(#level, '') + ':' + T(java.util.Objects).toString(#semester, '')")
    public List<Course> list(String level, String semester) {
        boolean hasLevel = level != null && !level.isBlank();
        boolean hasSemester = semester != null && !semester.isBlank();

        List<Course> allCourses = courseRepository.findAll();
        return allCourses.stream()
                .filter(course -> !hasLevel || level.equalsIgnoreCase(course.getLevel()))
                .filter(course -> !hasSemester || semester.equalsIgnoreCase(course.getSemester()))
                .toList();
    }
}