package com.bjy.study.dto.req;

import java.util.List;

import com.bjy.study.common.PageDto;

import lombok.Data;

@Data
public class CheckStudentListReq {
	
	private String date;
	
	private List<Long> classId;
	
	private Long gradeId;
	
	private Long classPcId;
	
	private String name;
	
	private Integer status;
	
	private PageDto pageDto;
	
}
