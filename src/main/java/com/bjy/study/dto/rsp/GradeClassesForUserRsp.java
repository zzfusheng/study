package com.bjy.study.dto.rsp;

import java.util.List;

import lombok.Data;

@Data
public class GradeClassesForUserRsp {
	private String label;
	private String key;
	private Long gradeId;
	private String gradeName;
	private List<GradeClassesForUserDto> children;
}
