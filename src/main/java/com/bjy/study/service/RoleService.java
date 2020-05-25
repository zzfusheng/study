package com.bjy.study.service;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.RoleReq;

public interface RoleService {

	public ApiResult queryList(RoleReq req);
}
