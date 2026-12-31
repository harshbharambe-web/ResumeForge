
package ResumeForge.backend.dto.ResponseDto;

import ResumeForge.backend.entity.Resume;
import java.time.Instant;

public record ResumeResponse(
        Long id,
        String title,
        Instant createdAt
) {



    public static ResumeResponse response(Resume resume) {

        return new ResumeResponse(
                resume.getId(),
                resume.getTitle(),
                resume.getCreatedAt()
        );
    }

}
