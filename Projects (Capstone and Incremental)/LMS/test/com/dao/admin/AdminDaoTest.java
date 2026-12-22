package com.dao.admin;


import com.dao.impl.AdminDaoImpl;
import com.dto.CourseDto;
import com.repository.AdminRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // this loads mockito
public class AdminDaoTest {

    @Mock // This means any call made using this repository will be fake
    AdminRepository adminRepository = new AdminRepository();

    @InjectMocks
    AdminDaoImpl adminDao = new AdminDaoImpl();

    @BeforeEach
    public void init(){

    }

    @Test
    public void getCourseInfoWithMocking(){
        CourseDto dto1 = new CourseDto(1,"course 1", 1000, "instructor 1", "department 1");
        CourseDto dto2 = new CourseDto(3,"course 2", 9000, "instructor 2", "department 2");
        CourseDto dto3 = new CourseDto(2,"course 3", 5000, "instructor 1", "department 1");

        List<CourseDto> fakeList = Arrays.asList(dto1,dto2,dto3);

        when(adminRepository.getCourseInfo()).thenReturn(fakeList);

        Assertions.assertEquals(fakeList , adminDao.getCourseInfo());

        verify(adminRepository, times(1)).getCourseInfo();
    }

    @Test
    public void getCourseInfoWithoutMocking(){
        CourseDto dto1 = new CourseDto(1,"SQL programming", 3500, "Albus Dumbledore", "programming");
        CourseDto dto2 = new CourseDto(3,"course 2", 9000, "instructor 2", "department 2");
        CourseDto dto3 = new CourseDto(2,"course 3", 5000, "instructor 1", "department 1");

        List<CourseDto> list = Arrays.asList(dto1,dto2,dto3);

        Assertions.assertEquals(list , adminDao.getCourseInfo());

    }


    @AfterEach
    public void destroy(){

    }
}
