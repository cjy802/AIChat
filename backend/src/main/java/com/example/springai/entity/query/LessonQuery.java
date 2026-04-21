package com.example.springai.entity.query;

import lombok.Data;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.List;

@Data
public class LessonQuery {
    @ToolParam(required = true, description = "课程类别")
    private String type;
    @ToolParam(required = true, description = "学历背景")
    private String edu;
    @ToolParam(required = true, description = "排序方法")
    private List<Sort> sorts;

    @Data
    public static class Sort {
        @ToolParam(required = false, description = "排序字段:price或duration")
        private String field;
        @ToolParam(required = false, description = "排序方式:ture/false")
        private String asc;
    }
}
