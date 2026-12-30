package com.asheef.talentflow.modules.job.repository;

import com.asheef.talentflow.modules.ai.projection.JobAiContextProjection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class JobMasterRepositoryTest {

    @Autowired
    private JobMasterRepository jobMasterRepository;

    @Test
    @DisplayName("Should fetch job details with role and department")
    void shouldFetchJobDetailsById() {

        Optional<JobAiContextProjection> result =
                jobMasterRepository.findJobDetailsById(1L);

        assertTrue(result.isPresent());

        JobAiContextProjection job = result.get();

        assertNotNull(job.getJobId());
        assertNotNull(job.getRoleName());
        assertNotNull(job.getDepartmentName());
        assertNotNull(job.getExperienceMin());
        assertNotNull(job.getEmploymentType());

        System.out.println("Job ID: " + job.getJobId());
        System.out.println("Role: " + job.getRoleName());
        System.out.println("Department: " + job.getDepartmentName());
    }

    @Test
    @DisplayName("Should return empty when job does not exist")
    void shouldReturnEmptyWhenJobDoesNotExist() {

        Optional<JobAiContextProjection> result =
                jobMasterRepository.findJobDetailsById(-1L);

        assertTrue(result.isEmpty());
    }
}