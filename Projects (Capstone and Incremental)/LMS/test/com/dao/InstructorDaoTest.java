package com.dao;

import com.dao.impl.InstructorDaoImpl;
import com.dto.CourseDto;
import com.exception.InvalidInputException;
import com.repository.InstructorRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class InstructorDaoTest {

    @InjectMocks
    InstructorDao instructorDao = new InstructorDaoImpl();

    @Mock
    InstructorRepository instructorRepository = new InstructorRepository();

    @Test
    public void getInstructorCoursesSuccess() {
        List<CourseDto> expected = List.of(
                new CourseDto(1, "SQL programming", 3500, "Albus Dumbledore", "programming"),
                new CourseDto(2, "JAVA programming", 6500, "Albus Dumbledore", "programming")
        );
        when(instructorRepository.getCoursesByInstructorUsername("albus")).thenReturn(expected);

        Assertions.assertEquals(expected, instructorDao.getInstructorCourses(" albus "));
        verify(instructorRepository, times(1)).getCoursesByInstructorUsername("albus");
    }

    @Test
    public void getInstructorCoursesBlankUsername() {
        Assertions.assertThrows(InvalidInputException.class,
                () -> instructorDao.getInstructorCourses("  "));
        verifyNoInteractions(instructorRepository);
    }

    @Test
    public void updateProfileSuccess() {
        instructorDao.updateProfile(" albus ", " albus.new@gmail.com ", " 9998887776 ");
        verify(instructorRepository, times(1))
                .updateProfile("albus", "albus.new@gmail.com", "9998887776");
    }

    @Test
    public void updateProfileInvalidInputs() {
        Assertions.assertThrows(InvalidInputException.class,
                () -> instructorDao.updateProfile("", "a@b.com", "123456"));
        Assertions.assertThrows(InvalidInputException.class,
                () -> instructorDao.updateProfile("albus", " ", "123456"));
        Assertions.assertThrows(InvalidInputException.class,
                () -> instructorDao.updateProfile("albus", "a@b.com", null));
        verifyNoInteractions(instructorRepository);
    }
}
