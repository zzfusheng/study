package com.bjy.study.controller;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.TeacherQueryReq;
import com.bjy.study.model.Teacher;
import com.bjy.study.service.TeacherService;
import com.bjy.study.util.ApiResultUtils;

@RestController
@RequestMapping("/teacher")
public class TeacherController {
	
	@Autowired
	private TeacherService teacherService;

	@RequestMapping("/list")
	public ApiResult queryList(@RequestBody TeacherQueryReq req){
		try {
			return ApiResultUtils.SUCCESS(teacherService.list(req),null);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1008001,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "查询失败！",null);
		}
	}
	@RequestMapping("/add")
	public ApiResult add(@RequestBody Teacher req){
		try {
			teacherService.add(req);
			return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1008002,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "新增失败！",null);
		}
	}
	
	@RequestMapping("/update")
	public ApiResult update(@RequestBody Teacher req){
		try {
			
			teacherService.update(req);
			return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1008004,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "更新失败！",null);
		}
	}
	
	@RequestMapping("/delete")
	public ApiResult delete(@RequestBody Long id){
		try {
			if(id == null ){
				return ApiResultUtils.ERROR(1008005, "信息不完整，删除失败", null);
			}
			teacherService.delete(id);
			return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1008006,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "删除失败！",null);
		}
	}
	
}
