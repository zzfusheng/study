package com.bjy.study.controller;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bjy.study.common.ApiResult;
import com.bjy.study.model.Grade;
import com.bjy.study.service.GradeService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;

@RestController
@RequestMapping("/grade")
public class GradeController {
	
	@Autowired
	private GradeService gradeService;
	
	@RequestMapping("/list")
	public ApiResult queryList(){
		try {
			return ApiResultUtils.SUCCESS(gradeService.queryList(),null);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1005001,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "查询失败！",null);
		}
	}
	
	@RequestMapping("/listForUser")
	public ApiResult listForUser(){
		try {
			return ApiResultUtils.SUCCESS(gradeService.queryListForUser(),null);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1005001,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "查询失败！",null);
		}
	}
	
	@RequestMapping("/add")
	public ApiResult add(@RequestBody Grade grade){
		try {
			gradeService.add(grade);
			return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1005002,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "新增失败！",null);
		}
	}
	
	@RequestMapping("/update")
	public ApiResult update(@RequestBody Grade grade){
		try {
			if(grade.getId() == null  ||  StringUtils.isEmpty(grade.getGradeName())){
				return ApiResultUtils.ERROR(1005003, "信息不完整，更新失败", null);
			}
			gradeService.update(grade);
			return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1005002,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "更新失败！",null);
		}
	}
	
	@RequestMapping("/delete")
	public ApiResult delete(@RequestBody Long id){
		try {
			if(id == null ){
				return ApiResultUtils.ERROR(1005007, "信息不完整，删除失败", null);
			}
			gradeService.delete(id);
			return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1005006,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "删除失败！",null);
		}
	}
	
	@RequestMapping("/graduation")
	public ApiResult graduation(@RequestBody Grade req){
		try {
			if(req == null || req.getId() == null){
				return ApiResultUtils.ERROR(1005007, "信息不完整，删除失败", null);
			}
			gradeService.graduation(req.getId());
			return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			e.printStackTrace();
			return ApiResultUtils.ERROR(1005006,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "操作失败！",null);
		}
	}
	
	@RequestMapping("/upgrade")
	public ApiResult upgrade(){
		try {
			gradeService.upgrade();
			return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			e.printStackTrace();
			return ApiResultUtils.ERROR(1005007,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "操作失败！",null);
		}
	}
}
