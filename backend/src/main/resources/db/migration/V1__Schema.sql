CREATE TABLE users (
                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                       name VARCHAR(100) NOT NULL,
                       email VARCHAR(255) NOT NULL UNIQUE,
                       password_hash VARCHAR(100) NOT NULL,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE resumes (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                         user_id BIGINT NOT NULL,
                         title VARCHAR(150) NOT NULL,
                         file_path VARCHAR(500) NOT NULL,
                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                         FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE resume_versions (
                                 id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                 resume_id BIGINT NOT NULL,
                                 version_no INT NOT NULL,
                                 content JSON NOT NULL,
                                 created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                 UNIQUE (resume_id, version_no),
                                 FOREIGN KEY (resume_id) REFERENCES resumes(id) ON DELETE CASCADE
);

CREATE TABLE job_descriptions (
                                  id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                  user_id BIGINT NOT NULL,
                                  title VARCHAR(150),
                                  raw_text TEXT NOT NULL,
                                  keywords JSON,
                                  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                  FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE analyses (
                          id BIGINT AUTO_INCREMENT PRIMARY KEY,
                          resume_version_id BIGINT NOT NULL,
                          job_description_id BIGINT NOT NULL,
                          score INT NOT NULL,
                          details JSON NOT NULL,
                          created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          FOREIGN KEY (resume_version_id) REFERENCES resume_versions(id) ON DELETE CASCADE,
                          FOREIGN KEY (job_description_id) REFERENCES job_descriptions(id) ON DELETE CASCADE
);

CREATE TABLE suggestions (
                             id BIGINT AUTO_INCREMENT PRIMARY KEY,
                             analysis_id BIGINT NOT NULL,
                             section VARCHAR(50) NOT NULL,
                             original_text TEXT,
                             suggested_text TEXT NOT NULL,
                             status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                             FOREIGN KEY (analysis_id) REFERENCES analyses(id) ON DELETE CASCADE
);