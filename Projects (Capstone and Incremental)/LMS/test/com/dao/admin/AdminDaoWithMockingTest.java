package com.dao.admin;

import com.dao.AdminDao;
import com.dao.impl.AdminDaoImpl;
import com.dto.CourseDto;
import com.exception.InvalidInputException;
import com.repository.AdminRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // this loads mockito
public class AdminDaoWithMockingTest {


    @InjectMocks
    AdminDao adminDao = new AdminDaoImpl();
    @Mock
    AdminRepository adminRepository = new AdminRepository();

    @Test
    public void getCourseInfo(){
        CourseDto dto1 = new CourseDto(1,"course 1", 1000, "instructor 1", "department 1");
        CourseDto dto2 = new CourseDto(3,"course 2", 9000, "instructor 2", "department 2");
        CourseDto dto3 = new CourseDto(2,"course 3", 5000, "instructor 1", "department 1");

        List<CourseDto> testList = Arrays.asList(dto1,dto2,dto3);

        when(adminRepository.getCourseInfo()).thenReturn(testList);

        Assertions.assertEquals( 3 , adminDao.getCourseInfo().size());

        verify(adminRepository, times(1)).getCourseInfo();
    }

    @Test
    public void assignInstructorToCourse_validIds() {
        adminDao.assignInstructorToCourse(1, 2);

        verify(adminRepository, times(1)).assignInstructorToCourse(1, 2);
    }

    @Test
    public void assignInstructorToCourse_invalidCourseId_throwsException() {
        Assertions.assertThrows(InvalidInputException.class,
                () -> adminDao.assignInstructorToCourse(0, 2));

        verify(adminRepository, never()).assignInstructorToCourse(anyInt(), anyInt());
    }

    @Test
    public void assignInstructorToCourse_invalidInstructorId_throwsException() {
        Assertions.assertThrows(InvalidInputException.class,
                () -> adminDao.assignInstructorToCourse(1, -1));

        verify(adminRepository, never()).assignInstructorToCourse(anyInt(), anyInt());
    }
}
