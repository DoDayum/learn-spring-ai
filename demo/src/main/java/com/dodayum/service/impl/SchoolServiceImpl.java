package com.dodayum.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dodayum.entity.po.School;
import com.dodayum.mapper.SchoolMapper;
import com.dodayum.service.SchoolService;
import org.springframework.stereotype.Service;

/**
 * 02-提示词项目
 * <br>其实和常规对话一样
 */
@Service
public class SchoolServiceImpl extends ServiceImpl<SchoolMapper, School> implements SchoolService {}
