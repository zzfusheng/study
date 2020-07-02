package com.bjy.study;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync 
@MapperScan("com.bjy.study.dao")
public class StudyApplication {
  
	public static void main(String[] args) {
		SpringApplication.run(StudyApplication.class, args);  
	}

}
