package com.bjy.study.dto.rsp;

import java.util.List;

import lombok.Data;

@Data
public class RoleGradeClassesDto {

	private Long roleId;
	
	private String roleName;
	
	private List<GradeClassesForUserRsp> detailList;
	
}
