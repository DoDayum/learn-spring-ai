package com.dodayum.tools;

import com.baomidou.mybatisplus.extension.conditions.query.QueryChainWrapper;
import com.dodayum.entity.po.Course;
import com.dodayum.entity.po.CourseReservation;
import com.dodayum.entity.po.School;
import com.dodayum.entity.query.CourseQuery;
import com.dodayum.service.CourseReservationService;
import com.dodayum.service.CourseService;
import com.dodayum.service.SchoolService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * Author:dodayum
 * Date:2025-11-05
 */
@Slf4j
@Component
public class CourseTools {

    @Resource
    private CourseReservationService courseReservationService;
    @Resource
    private CourseService courseService;
    @Resource
    private SchoolService schoolService;

    @Tool(description = "根据条件查询课程")// 告诉ai这个是什么
    public List<Course> queryCourse(@ToolParam(description = "查询的条件") CourseQuery query) {

        if (ObjectUtils.isEmpty(query)) {
            return courseService.list();
        }
        QueryChainWrapper<Course> queryWrapper = courseService.query().eq(StringUtils.isNotBlank(query.getType()), "type", query.getType())
                .le(!ObjectUtils.isEmpty(query.getEdu()), "edu", query.getEdu());
        if (!CollectionUtils.isEmpty(query.getSorts())) {
            for (CourseQuery.Sort sort : query.getSorts()) {
                queryWrapper.orderBy(true, sort.getAsc(), sort.getField());
            }
        }

        List<Course> list = null;
        try {
//            list = courseService.list(queryWrapper);
            list = queryWrapper.list();
        } catch (Exception e) {
            log.error(e.getMessage(),e);
        }
        return list;
    }

    @Tool(description = "查询所有学校")
    public List<School> querySchool() {
        return schoolService.list();
    }

    @Tool(description = "生成预派单，返回预约单号")
    public Integer createdCourseReservation(
            @ToolParam(description = "预约课程") String course,
            @ToolParam(description = "预约校区") String school,
            @ToolParam(description = "学生姓名") String studentName,
            @ToolParam(description = "练习电话") String contactInfo,
            @ToolParam(description = "备注", required = false) String remark
    ) {
        CourseReservation insert = new CourseReservation();
        insert.setCourse(course);
        insert.setSchool(school);
        insert.setStudentName(studentName);
        insert.setContactInfo(contactInfo);
        insert.setRemark(remark);
        courseReservationService.save(insert);
        return insert.getId();
    }

}
