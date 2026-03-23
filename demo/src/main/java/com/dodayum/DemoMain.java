package com.dodayum;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.dodayum.mapper")
public class DemoMain {

    public static void main(String[] args) {
        SpringApplication.run(DemoMain.class, args);
    }

}
