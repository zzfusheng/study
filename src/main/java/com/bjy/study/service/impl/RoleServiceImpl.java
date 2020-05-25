package com.bjy.study.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bjy.study.common.ApiResult;
import com.bjy.study.common.PageDto;
import com.bjy.study.dao.RoleDao;
import com.bjy.study.dto.req.RoleReq;
import com.bjy.study.model.Role;
import com.bjy.study.service.RoleService;
import com.bjy.study.util.ApiResultUtils;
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
		int count = roleDao.queryListCount(req, LoginUtils.getCurrentUser().getSchoolId());
		if(count == 0){
			return ApiResultUtils.SUCCESS(null, req.getPageDto());
		}
		List<Role> dataList =  roleDao.queryList(req,LoginUtils.getCurrentUser().getSchoolId(),(req.getPageDto().getPageNum()-1)*req.getPageDto().getPageSize(),req.getPageDto().getPageSize());
		req.getPageDto().setCount(count);
		req.getPageDto().setCurPageCount(dataList == null ? 0 : dataList.size());
		return ApiResultUtils.SUCCESS(dataList, req.getPageDto());
	}

	@Override
	public void add(Role role) throws Exception{
		role.validate();
		roleDao.add(role);
	}

}
