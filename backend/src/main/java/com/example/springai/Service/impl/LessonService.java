package com.example.springai.Service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springai.Dao.LessonDao;
import com.example.springai.Service.iLessonService;
import com.example.springai.entity.Lesson;
import org.springframework.stereotype.Service;

@Service
public class LessonService extends ServiceImpl<LessonDao, Lesson> implements iLessonService {
}
