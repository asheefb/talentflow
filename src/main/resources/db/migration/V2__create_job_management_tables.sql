CREATE TABLE role_master (
    id BIGINT NOT NULL AUTO_INCREMENT,
    role_name VARCHAR(150) NOT NULL,
    role_code VARCHAR(50) NOT NULL,
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    created_by BIGINT NOT NULL,
    modified_by BIGINT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code),
    UNIQUE KEY uk_role_name (role_name),

    CONSTRAINT fk_role_created_by FOREIGN KEY (created_by) REFERENCES login_users(id),
    CONSTRAINT fk_role_modified_by FOREIGN KEY (modified_by) REFERENCES login_users(id)
);


CREATE TABLE department_master (
    id BIGINT NOT NULL AUTO_INCREMENT,
    department_name VARCHAR(150) NOT NULL,
    department_code VARCHAR(50) NOT NULL,
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    created_by BIGINT NOT NULL,
    modified_by BIGINT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uk_department_code (department_code),
    UNIQUE KEY uk_department_name (department_name),

    CONSTRAINT fk_department_created_by FOREIGN KEY (created_by) REFERENCES login_users(id),
    CONSTRAINT fk_department_modified_by FOREIGN KEY (modified_by) REFERENCES login_users(id)
);


CREATE TABLE skills_master (
    id BIGINT NOT NULL AUTO_INCREMENT,
    skill_name VARCHAR(150) NOT NULL,
    skill_code VARCHAR(50) NOT NULL,
    category VARCHAR(50) NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,

    created_by BIGINT NOT NULL,
    modified_by BIGINT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    UNIQUE KEY uk_skill_name (skill_name),
    UNIQUE KEY uk_skill_code (skill_code),

    CONSTRAINT fk_skill_created_by FOREIGN KEY (created_by) REFERENCES login_users(id),
    CONSTRAINT fk_skill_modified_by FOREIGN KEY (modified_by) REFERENCES login_users(id)
);


CREATE TABLE job_master (
    id BIGINT NOT NULL AUTO_INCREMENT,
    role_id BIGINT NOT NULL,
    department_id BIGINT NOT NULL,

    description TEXT,
    responsibilities TEXT,
    requirements TEXT,

    experience_min INT NOT NULL DEFAULT 0,
    experience_max INT NULL,

    employment_type VARCHAR(50) NOT NULL,
    location VARCHAR(255),

    status VARCHAR(30) NOT NULL DEFAULT 'DRAFT',

    created_by BIGINT NOT NULL,
    modified_by BIGINT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    PRIMARY KEY (id),

    INDEX idx_job_role (role_id),
    INDEX idx_job_department (department_id),
    INDEX idx_job_status (status),

    CONSTRAINT chk_job_experience CHECK (experience_max IS NULL OR experience_max >= experience_min),
    CONSTRAINT fk_job_role FOREIGN KEY (role_id) REFERENCES role_master(id),
    CONSTRAINT fk_job_department FOREIGN KEY (department_id) REFERENCES department_master(id),
    CONSTRAINT fk_job_created_by FOREIGN KEY (created_by) REFERENCES login_users(id),
    CONSTRAINT fk_job_modified_by FOREIGN KEY (modified_by) REFERENCES login_users(id)
);


CREATE TABLE job_skills (
    id BIGINT NOT NULL AUTO_INCREMENT,
    job_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,

    is_mandatory BOOLEAN NOT NULL DEFAULT TRUE,
    experience_years DECIMAL(4,1) NULL,

    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),

    UNIQUE KEY uk_job_skill (job_id, skill_id),

    CONSTRAINT fk_job_skill_job FOREIGN KEY (job_id) REFERENCES job_master(id),
    CONSTRAINT fk_job_skill_skill FOREIGN KEY (skill_id) REFERENCES skills_master(id)
);