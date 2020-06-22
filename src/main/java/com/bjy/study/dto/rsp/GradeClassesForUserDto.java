package com.bjy.study.dto.rsp;

import lombok.Data;

@Data
public class GradeClassesForUserDto {

	private String key;// '一年级_一班',
	private String label;// '一班',
	private Long classId;// 1,
    private String className;// '一班',
    private Long gradeId;// 1,
    private String gradeName;// '一年级
}
