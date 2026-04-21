package com.example.springai.Dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springai.entity.Lesson;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface LessonDao extends BaseMapper<Lesson> {
}
