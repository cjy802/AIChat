package com.example.springai.Service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springai.Dao.SchoolDao;
import com.example.springai.Service.iSchoolService;
import com.example.springai.entity.School;
import org.springframework.stereotype.Service;

@Service
public class SchoolService extends ServiceImpl<SchoolDao, School> implements iSchoolService {
}
