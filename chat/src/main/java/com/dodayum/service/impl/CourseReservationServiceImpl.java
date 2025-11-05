package com.dodayum.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dodayum.entity.po.CourseReservation;
import com.dodayum.mapper.CourseReservationMapper;
import com.dodayum.service.CourseReservationService;
import org.springframework.stereotype.Service;

/**
 * 01- 对话记录存储与查询
 */
@Service
public class CourseReservationServiceImpl extends ServiceImpl<CourseReservationMapper, CourseReservation> implements CourseReservationService {}
