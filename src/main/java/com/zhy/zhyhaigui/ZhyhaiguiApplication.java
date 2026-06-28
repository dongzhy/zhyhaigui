package com.zhy.zhyhaigui;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.zhy.zhyhaigui.mapper")
public class ZhyhaiguiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZhyhaiguiApplication.class, args);
    }

}
