package com.bjy.study.dto.req;

import java.util.Date;
import java.util.List;

import com.bjy.study.common.PageDto;

import lombok.Data;

@Data
public class MessageReq {

	private int type;//1 教师短信  2 学生短信
	
	private Date beginTime;
	
	private Date endTime;
	
	/* 教师短信条件 */
	private Long deptmentId;
	
	private String name;
	
	private PageDto pageDto;
	
	/* 学生短信  */
	private Long gradeId;
	
	private Long classId;
	
	private String studentName;

	private Long ExamId;

	private List<Long> classList;
}
