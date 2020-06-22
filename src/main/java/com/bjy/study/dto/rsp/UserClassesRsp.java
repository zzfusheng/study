package com.bjy.study.dto.rsp;

import java.util.List;

import com.bjy.study.dto.req.UserRegistRoleDto;
import com.bjy.study.model.User;

import lombok.Data;

@Data
public class UserClassesRsp {
	private User user;
	
	private List<RoleGradeClassesDto> detail;
}
