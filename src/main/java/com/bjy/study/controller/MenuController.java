package com.bjy.study.controller;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bjy.study.common.ApiResult;
import com.bjy.study.service.MenuService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;

@RestController
@RequestMapping("/menu")
public class MenuController {
	
	@Autowired
	private MenuService menuService;
	
	@RequestMapping("/list")
	public ApiResult queryList(){
		try {
			return menuService.queryList(LoginUtils.getCurrentUser().getSchoolId());
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1003001,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "添加失败",null);
		}
	}

}
