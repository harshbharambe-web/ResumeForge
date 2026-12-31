package ResumeForge.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.Instant;
@Getter
@Entity
@Table(name="resumes")
public class Resume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;
    private String title;

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "created_at")
    private Instant createdAt;

    public Resume(){}

    public Resume(Long userId, String title, String filePath) {
        this.userId = userId;
        this.title = title;
        this.filePath = filePath;
        this.createdAt = Instant.now();
    }

}
