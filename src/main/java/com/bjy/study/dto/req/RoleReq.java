package com.bjy.study.dto.req;

import com.bjy.study.common.PageDto;

import lombok.Data;

@Data
public class RoleReq {
	
	private Long roleId;

	private String roleName;
	
	private PageDto pageDto;
}
