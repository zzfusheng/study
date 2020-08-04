package com.bjy.study.dto.req;

import java.util.Date;

import com.bjy.study.common.PageDto;

import lombok.Data;

@Data
public class CheckStudentListReq {
	
	private String date;
	
	private Long classId;
	
	private Long gradeId;
	
	private Long classPcId;
	
	private String name;
	
	private Integer status;
	
	private PageDto pageDto;
	
	private Integer condition;//1 进校  2 出校
	
	private Date startTime;
	
	private Date endTime;
	
}
