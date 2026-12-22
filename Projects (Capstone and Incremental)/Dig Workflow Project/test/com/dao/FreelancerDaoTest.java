package com.dao;

import com.dao.impl.FreelancerDaoImpl;
import com.dto.JobDto;
import com.exception.InvalidInputException;
import com.repository.FreelancerRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FreelancerDaoTest {

    @InjectMocks
    FreelancerDao freelancerDao = new FreelancerDaoImpl();

    @Mock
    FreelancerRepository freelancerRepository = new FreelancerRepository();

    @Test
    public void addSkillSuccess() {
        freelancerDao.addSkill(" bob ", " Spring Boot ");
        verify(freelancerRepository, times(1)).addSkill("bob", "Spring Boot");
    }

    @Test
    public void addSkillBlankThrowsException() {
        Assertions.assertThrows(InvalidInputException.class,
                () -> freelancerDao.addSkill("bob", "  "));
        verifyNoInteractions(freelancerRepository);
    }

    @Test
    public void getOpenJobsSuccess() {
        List<JobDto> expected = List.of(
                new JobDto(1, "Backend Dev", "Java API", 1200, "OPEN", "Alice", "Java, SQL")
        );
        when(freelancerRepository.getOpenJobs()).thenReturn(expected);
        Assertions.assertEquals(expected, freelancerDao.getOpenJobs());
    }

    @Test
    public void submitProposalSuccessAndValidation() {
        freelancerDao.submitProposal(" bob ", 1, 1000, " Experienced dev ");
        verify(freelancerRepository, times(1))
                .submitProposal("bob", 1, 1000, "Experienced dev");

        Assertions.assertThrows(InvalidInputException.class,
                () -> freelancerDao.submitProposal("bob", 0, 1000, "Hi"));
        Assertions.assertThrows(InvalidInputException.class,
                () -> freelancerDao.submitProposal("bob", 1, -50, "Hi"));
    }

    @Test
    public void recordReviewSuccess() {
        freelancerDao.recordReview(" bob ", 2, 5, " Prompt payment ");
        verify(freelancerRepository, times(1)).recordReview("bob", 2, 5, "Prompt payment");
    }
}
