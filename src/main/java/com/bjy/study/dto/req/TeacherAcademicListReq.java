package com.bjy.study.dto.req;

import java.util.List;

import com.bjy.study.common.PageDto;

import lombok.Data;

@Data
public class TeacherAcademicListReq {
	
	private Long schoolId;

	private List<Long> classIds;
	
	private PageDto pageDto;
}
