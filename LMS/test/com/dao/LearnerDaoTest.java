package com.dao;

import com.dao.impl.LearnerDaoImpl;
import com.dto.CourseDto;
import com.exception.InvalidInputException;
import com.repository.AdminRepository;
import com.repository.LearnerRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LearnerDaoTest {

    @InjectMocks
    LearnerDao learnerDao = new LearnerDaoImpl();

    @Mock
    AdminRepository adminRepository = new AdminRepository();

    @Mock
    LearnerRepository learnerRepository = new LearnerRepository();

    @Test
    public void viewCoursesByInstructorV1(){
        Map<String, List<CourseDto>> testMap = new HashMap<>();

        CourseDto dto1 = new CourseDto(1,"course 1", 1000, "instructor 1", "department 1");
        CourseDto dto2 = new CourseDto(3,"course 2", 9000, "instructor 2", "department 2");
        CourseDto dto3 = new CourseDto(2,"course 3", 5000, "instructor 1", "department 1");

        testMap.put("instructor 1", Arrays.asList(dto1,dto3));
        testMap.put("instructor 2", List.of(dto2));

        when(adminRepository.getCourseInfo()).thenReturn(Arrays.asList(dto1,dto2,dto3));

        Assertions.assertEquals(testMap , learnerDao.viewCoursesByInstructorV1());

        verify(adminRepository, times(1)).getCourseInfo();
    }

    @Test
    public void enrollInCourseSuccessWithCoupon() {
        learnerDao.enrollInCourse(1, 2, 6000, " OFF500 ");
        verify(learnerRepository, times(1)).enroll(1, 2, 6000, "OFF500");
    }

    @Test
    public void enrollInCourseSuccessWithoutCoupon() {
        learnerDao.enrollInCourse(1, 2, 6500, "   ");
        verify(learnerRepository, times(1)).enroll(1, 2, 6500, null);
    }

    @Test
    public void enrollInCourseInvalidInputs() {
        Assertions.assertThrows(InvalidInputException.class,
                () -> learnerDao.enrollInCourse(0, 2, 6000, null));
        Assertions.assertThrows(InvalidInputException.class,
                () -> learnerDao.enrollInCourse(1, -1, 6000, null));
        Assertions.assertThrows(InvalidInputException.class,
                () -> learnerDao.enrollInCourse(1, 2, -100, null));
        verifyNoInteractions(learnerRepository);
    }

    @Test
    public void getLearnerIdByUsernameTest() {
        when(learnerRepository.getLearnerIdByUsername("harry")).thenReturn(1);
        Assertions.assertEquals(1, learnerDao.getLearnerIdByUsername("harry"));
        Assertions.assertThrows(InvalidInputException.class,
                () -> learnerDao.getLearnerIdByUsername("  "));
    }
}
