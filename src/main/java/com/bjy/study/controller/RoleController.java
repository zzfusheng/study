package com.bjy.study.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.RoleReq;
import com.bjy.study.model.Role;
import com.bjy.study.service.RoleService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;

@RestController
@RequestMapping("/role")
public class RoleController {

	@Autowired
	private RoleService roleService;
	
	
	@PostMapping("/add")
	public ApiResult add(@RequestBody Role role){
		try {
			role.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
			roleService.add(role);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1003001, "添加失败",null);
		}
		return ApiResultUtils.SUCCESS();
	}

	@PostMapping("/list")
	public ApiResult list(@RequestBody RoleReq req){
		try {
			roleService.queryList(req);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1003001, "添加失败",null);
		}
		return ApiResultUtils.SUCCESS();
	}
	
}
