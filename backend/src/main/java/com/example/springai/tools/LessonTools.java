package com.example.springai.tools;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.springai.Service.iLessonService;
import com.example.springai.Service.iReservationService;
import com.example.springai.Service.iSchoolService;
import com.example.springai.entity.Lesson;
import com.example.springai.entity.query.LessonQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@RequiredArgsConstructor
@Component
public class LessonTools {
    private final iLessonService lessonService;
    private final iReservationService reservationService;
    private final iSchoolService schoolService;

    @Tool(description = "根据条件查询课程信息")
    public List<Lesson> queryLesson(@ToolParam(description = "查询的条件") LessonQuery query) {
        LambdaQueryWrapper<Lesson> wrapper = new LambdaQueryWrapper<>();
        // 动态条件：type 不为空时才加
        if (query.getType() != null && !query.getType().isEmpty()) {
            wrapper.eq(Lesson::getType, query.getType());
        }
        // 动态条件：edu 不为空时才加
        if (query.getEdu() != null && !query.getEdu().isEmpty()) {
            wrapper.le(Lesson::getEdu, Integer.parseInt(query.getEdu()));
        }
        // 动态排序
        if (query.getSorts() != null) {
            for (LessonQuery.Sort sort : query.getSorts()) {
                boolean isAsc = "true".equals(sort.getAsc());
                if ("price".equals(sort.getField())) {
                    wrapper.orderBy(true, isAsc, Lesson::getPrice);
                } else if ("duration".equals(sort.getField())) {
                    wrapper.orderBy(true, isAsc, Lesson::getDuration);
                }
            }
        }
        return lessonService.list(wrapper);
    }
}
