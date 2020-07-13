package com.bjy.study.dto;

import java.io.Serializable;
import java.util.List;

import com.bjy.study.dto.rsp.StudentRsp;
import com.bjy.study.model.Parent;

import lombok.Data;

@Data
public class ParentLoginUser implements Serializable{

	private Parent parent;
	
	private List<StudentRsp> studentList;
	
	private StudentRsp currentStudent;
}
