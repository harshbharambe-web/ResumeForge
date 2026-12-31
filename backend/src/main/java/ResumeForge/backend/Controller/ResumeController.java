package ResumeForge.backend.Controller;


import ResumeForge.backend.Repository.ResumeRepository;
import ResumeForge.backend.dto.RequestDto.ResumeRequest;
import ResumeForge.backend.dto.ResponseDto.ResumeResponse;
import ResumeForge.backend.entity.Resume;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

import static org.springframework.data.domain.ExampleMatcher.GenericPropertyMatchers.endsWith;

@RestController
@RequestMapping("api/v1/resumes")
public class ResumeController {



    private final ResumeRepository resumes;
    private final Path uploadDir;

    public ResumeController(ResumeRepository resumes,
                            @Value("${app.upload-dir:uploads}") String uploadDir) {
        this.resumes = resumes;
        this.uploadDir = Path.of(uploadDir).toAbsolutePath();
    }

    @PostMapping(consumes = "multipart/form-data")
    @ResponseStatus(HttpStatus.CREATED)
    ResumeResponse upload(@AuthenticationPrincipal Jwt jwt, @ModelAttribute ResumeRequest request) throws IOException {

        MultipartFile file = request.getFile();
        if ( file == null|| file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is empty");
        }

        String name = file.getOriginalFilename();
        if(!name.toLowerCase().endsWith(".pdf") && !name.toLowerCase().endsWith(".docx")) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File name not supported");
        }


        //save file
        Files.createDirectories(uploadDir);
        System.out.println(uploadDir);

        String ext = name.substring(name.lastIndexOf('.'));

        Path target = uploadDir.resolve(UUID.randomUUID() + ext);

        file.transferTo(target);

        Long userId = Long.valueOf(jwt.getSubject());
        System.out.println("User id: " + userId);


        Resume resume = new Resume(userId, name, target.toString());
        Resume saved = resumes.save(resume);
    return ResumeResponse.response(saved);
    }


}
