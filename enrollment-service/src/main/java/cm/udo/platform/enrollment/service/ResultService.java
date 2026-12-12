package cm.udo.platform.enrollment.service;

/*
- ==========================================================================
- ResultService : resultats (OPTIONNEL)
- ==========================================================================
- ROLE : Saisie et consultation.
 *
- ACTIONS A MENER :
-   1. myResults avec @Cacheable (5 min) ; save avec @CacheEvict.
 *
- IMPORTS / BIBLIOTHEQUES A UTILISER (deja presentes dans le pom.xml) :
-   - org.springframework.cache.annotation.Cacheable, CacheEvict
 */
import cm.udo.platform.enrollment.domain.Course;
import cm.udo.platform.enrollment.domain.Result;
import cm.udo.platform.enrollment.repository.CourseRepository;
import cm.udo.platform.enrollment.repository.ResultRepository;
import cm.udo.platform.enrollment.web.error.GlobalExceptionHandler.NotFoundException;
import java.util.List;
import java.util.UUID;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResultService {

    private final ResultRepository resultRepository;
    private final CourseRepository courseRepository;

    public ResultService(ResultRepository resultRepository, CourseRepository courseRepository) {
        this.resultRepository = resultRepository;
        this.courseRepository = courseRepository;
    }

    @Transactional(readOnly = true)
    @Cacheable(
            value = "results",
            key = "#studentId.toString() + ':' + T(java.util.Objects).toString(#academicYear, 'ALL')"
    )
    public List<Result> myResults(UUID studentId, String academicYear) {
        List<Result> results = resultRepository.findByStudentId(studentId);
        if (academicYear == null || academicYear.isBlank()) {
            return results;
        }
        return results.stream()
                .filter(result -> academicYear.equalsIgnoreCase(result.getAcademicYear()))
                .toList();
    }

    @Transactional
    @CacheEvict(value = "results", allEntries = true)
    public Result save(UUID studentId, UUID courseId, String academicYear, double score) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new NotFoundException("UE introuvable : " + courseId));

        Result result = new Result(
                UUID.randomUUID(),
                studentId,
                course,
                academicYear,
                score
        );

        return resultRepository.save(result);
    }
}