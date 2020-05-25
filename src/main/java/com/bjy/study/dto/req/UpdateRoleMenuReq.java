package com.bjy.study.dto.req;

import java.util.List;

import com.bjy.study.model.RoleMenu;

import lombok.Data;

@Data
public class UpdateRoleMenuReq {

	private Long roleId;
	
	private List<RoleMenu> list;
}
