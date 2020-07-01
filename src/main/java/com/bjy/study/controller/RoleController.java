package com.bjy.study.controller;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.RoleReq;
import com.bjy.study.dto.req.UpdateRoleMenuReq;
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
			return ApiResultUtils.ERROR(1003001,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "添加失败",null);
		}
		return ApiResultUtils.SUCCESS();
	}
	
	@PostMapping("/update")
	public ApiResult update(@RequestBody Role role){
		try {
			roleService.update(role);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1003002, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"添加失败",null);
		}
		return ApiResultUtils.SUCCESS();
	}

	@PostMapping("/list")
	public ApiResult list(@RequestBody RoleReq req){
		try {
			return roleService.queryList(req);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
		}
	}
	
	@PostMapping("/queryRoleMenu")
	public ApiResult queryRoleMenu(@RequestBody RoleReq req){
		try {
			return roleService.queryRoleMenu(req);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1003004, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
		}
	}
	
	@PostMapping("/updateRoleMenu")
	public ApiResult updateRoleMenu(@RequestBody UpdateRoleMenuReq req){
		try {
			return roleService.updateRoleMenu(req);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1003005, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"操作失败",null);
		}
	}
	
	@PostMapping("/roleUserCount")
	public ApiResult roleUserCount(@RequestBody Role req){
		try {
			return ApiResultUtils.SUCCESS(roleService.roleUserCount(req.getId()),null);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1003006, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"操作失败",null);
		}
	}
	
	@PostMapping("/delete")
	public ApiResult delete(@RequestBody Role req){
		try {
			int num = roleService.roleUserCount(req.getId());
			if(num>0) return ApiResultUtils.ERROR(1003007, "该角色下有"+num+"个用户，不能删除！",null);
			roleService.delete(req.getId());
			return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1003006, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"操作失败",null);
		}
	}
}
