package com.bjy.study.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bjy.study.common.ApiResult;
import com.bjy.study.common.PageDto;
import com.bjy.study.dao.RoleDao;
import com.bjy.study.dto.req.RoleReq;
import com.bjy.study.service.RoleService;
import com.bjy.study.util.LoginUtils;

@Service
public class RoleServiceImpl implements RoleService {

	@Autowired
	private RoleDao roleDao;
	
	@Override
	public ApiResult queryList(RoleReq req) {
		if(req.getPageDto() == null){
			req.setPageDto( new PageDto());
		}
		roleDao.queryListCount(req, LoginUtils.getCurrentUser().getSchoolId());
		return null;
	}

}
