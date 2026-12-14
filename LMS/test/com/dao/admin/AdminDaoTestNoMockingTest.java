package com.dao.admin;

import com.dao.AdminDao;
import com.dao.impl.AdminDaoImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class AdminDaoTestNoMockingTest {

    AdminDao adminDao = new AdminDaoImpl();

    @Test
    public void getCourseInfo(){
        Assertions.assertEquals( 6 , adminDao.getCourseInfo().size());
    }
}
