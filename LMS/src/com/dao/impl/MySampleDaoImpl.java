package com.dao.impl;

import com.dao.MySampleDao;
// this is our service class that writes logic
public class MySampleDaoImpl implements MySampleDao {

    @Override
    public int sum(int x, int y) {
        return x+y;
    }
}
// expectation
// 2 3: 5
// 4 7 : 11
// -2 4 : 2
// -2 -2 : -4