package com.dao.test;

import com.dao.MySampleDao;
import com.dao.impl.MySampleDaoImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class MySampleDaoTest {
    MySampleDao dao = new MySampleDaoImpl();

    // test methods are always void
    @Test
    public void sum(){
        // use case 1 : both positive
        Assertions.assertEquals(9, dao.sum(4,5));
        // UC 2: +ve + -ve
        Assertions.assertEquals(-1, dao.sum(4,-5));
        // UC 3: -ve + -ve
        Assertions.assertEquals(-9, dao.sum(-4,-5));
    }
}
