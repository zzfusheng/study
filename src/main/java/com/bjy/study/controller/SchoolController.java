package com.bjy.study.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bjy.study.common.ApiResult;
import com.bjy.study.model.School;
import com.bjy.study.service.SchoolService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;

@RestController
@RequestMapping("/school")
public class SchoolController {

	@Autowired
	private SchoolService schoolService;
	
	@PostMapping("/add")
	public ApiResult add(@RequestBody School school){
		try {
			schoolService.insert(school);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1002001, "添加失败",null);
		}
		return ApiResultUtils.SUCCESS();
	}
	
	@PostMapping("/update")
	public ApiResult update(@RequestBody School school){
		try {
			schoolService.update(school);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1002002, "更新失败",null);
		}
		return ApiResultUtils.SUCCESS();
	}
	
	@PostMapping("/query")
	public ApiResult query(){
		try {
			return ApiResultUtils.SUCCESS(schoolService.qryById(LoginUtils.getCurrentUser().getSchoolId()),null);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1002002, "查询失败",null);
		}
	}
}
