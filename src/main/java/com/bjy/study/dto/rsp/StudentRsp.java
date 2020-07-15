package com.bjy.study.dto.rsp;

import java.io.Serializable;

import lombok.Data;

@Data
public class StudentRsp implements Serializable{

	private Long id;
	
	private String studentNo;
	
	private String pinyin;
	
	private String studentNubmer;
	
	private String name;
	
	private Long schoolId;
	
	private String schoolName;
	
	private Long gradeId;
	
	private String gradeName;
	
	private Long classId;
	
	private String className;
	
	private String photo;
}
