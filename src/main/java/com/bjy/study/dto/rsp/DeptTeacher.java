package com.bjy.study.dto.rsp;

import java.util.List;

import com.bjy.study.model.Deptment;
import com.bjy.study.model.Teacher;

import lombok.Data;

@Data
public class DeptTeacher {

	private Deptment dept;
	
	private List<Teacher> teachers;
}
