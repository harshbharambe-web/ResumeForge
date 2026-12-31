package ResumeForge.backend.dto.RequestDto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;
@Getter
@Setter
public class ResumeRequest {

    private MultipartFile file;
    private String title;


}
