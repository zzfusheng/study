package com.bjy.study.dto;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

import com.bjy.study.dto.rsp.ClassesResp;
import com.bjy.study.model.Classes;
import com.bjy.study.model.Grade;

import lombok.Data;

@Data
public class GradeClassesDto implements Serializable{
	
	private List<Grade> gradeList;
	
	private List<ClassesResp> classList;
}
