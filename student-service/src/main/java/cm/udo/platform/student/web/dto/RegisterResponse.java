package cm.udo.platform.student.web.dto;
import java.util.UUID;
public record RegisterResponse(UUID studentId, String email) { }
