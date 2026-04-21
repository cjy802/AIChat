package com.example.springai.Dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.springai.entity.School;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SchoolDao extends BaseMapper<School> {
}
