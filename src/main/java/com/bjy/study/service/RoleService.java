package com.bjy.study.service;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.RoleReq;
import com.bjy.study.dto.req.UpdateRoleMenuReq;
import com.bjy.study.model.Role;

public interface RoleService {

	public ApiResult queryList(RoleReq req);

	public void add(Role role) throws Exception;

	public void update(Role role);

	public ApiResult queryRoleMenu(RoleReq req);

	public ApiResult updateRoleMenu(UpdateRoleMenuReq req);
}
