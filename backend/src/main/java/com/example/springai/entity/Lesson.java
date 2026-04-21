package com.example.springai.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 课程表
 */
@Data
@TableName("lesson")
public class Lesson implements Serializable {

    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /**
     * 课程名称
     */
    private String name;

    /**
     * 学历背景要求：0-无，1-初中，2-高中，3-大专，4-本科及以上
     */
    private Integer edu;

    /**
     * 课程类型：编程、设计、自媒体、其它
     */
    private String type;

    /**
     * 课程价格
     */
    private Long price;

    /**
     * 学习时长，单位：天
     */
    private Integer duration;
}
