package com.dodayum.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dodayum.entity.po.Course;
import com.dodayum.mapper.CourseMapper;
import com.dodayum.service.CourseService;
import org.springframework.stereotype.Service;

/**
 * 01- 常规对话
 */
@Service
public class CourseServiceImpl extends ServiceImpl<CourseMapper, Course> implements CourseService {}
