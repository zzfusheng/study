package com.bjy.study.controller;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bjy.study.common.ApiResult;
import com.bjy.study.model.Classes;
import com.bjy.study.service.ClassesService;
import com.bjy.study.util.ApiResultUtils;

@RestController
@RequestMapping("/class")
public class ClassesController {
	
	@Autowired
	private ClassesService classesService;

	@RequestMapping("/list")
	public ApiResult queryList(@RequestBody Classes req){
		try {
			return ApiResultUtils.SUCCESS(classesService.list(req.getGradeId()),null);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1006001,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "查询失败！",null);
		}
	}
	@RequestMapping("/add")
	public ApiResult add(@RequestBody Classes grade){
		try {
			grade.setIsGradu(0);
			grade.setIsDel(0);
			classesService.add(grade);
			return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1006002,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "新增失败！",null);
		}
	}
	
	@RequestMapping("/update")
	public ApiResult update(@RequestBody Classes grade){
		try {
			if(grade.getId() == null  ||  StringUtils.isEmpty(grade.getClassName())){
				return ApiResultUtils.ERROR(1006003, "信息不完整，更新失败", null);
			}
			classesService.update(grade);
			return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1006004,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "更新失败！",null);
		}
	}
	
	@RequestMapping("/delete")
	public ApiResult delete(@RequestBody Classes req){
		try {
			if(req == null || req.getId() == null ){
				return ApiResultUtils.ERROR(1006005, "信息不完整，删除失败", null);
			}
			classesService.delete(req.getId());
			return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1006006,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "删除失败！",null);
		}
	}
	
}
