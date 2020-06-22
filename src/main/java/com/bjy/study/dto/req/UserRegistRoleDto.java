package com.bjy.study.dto.req;

import java.util.List;

import com.bjy.study.dto.rsp.GradeClassesForUserRsp;

import lombok.Data;

@Data
public class UserRegistRoleDto {

	private Long roleId;
	
	private String roleName;
	
	private Long classesId;// 1,
    private String classesName;// '一班',
    private Long gradeId;// 1,
    private String gradeName;// '一年级
	
	private List<GradeClassesUpdateReq> updateList;
	
	private List<GradeClassesForUserRsp> detailList;
	
}
