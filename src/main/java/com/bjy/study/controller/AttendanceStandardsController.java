package com.bjy.study.controller;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bjy.study.common.ApiResult;
import com.bjy.study.model.AttendanceStandards;
import com.bjy.study.service.AttendanceStandardsService;
import com.bjy.study.util.ApiResultUtils;

@RestController
@RequestMapping("/standard")
public class AttendanceStandardsController {

	@Autowired
	private AttendanceStandardsService attendanceStandardsService;
	
	 @RequestMapping("/add")
	 public ApiResult add(@RequestBody AttendanceStandards req){
		 if(req == null || req.getGradeId() == null || StringUtils.isEmpty(req.getBeginTime()) || 
				 StringUtils.isEmpty(req.getEndTime())){
			 return ApiResultUtils.ERROR(-1, "参数不全，添加失败！", null);
		 }
		 attendanceStandardsService.add(req);
		 return ApiResultUtils.SUCCESS();
	 }
	 
	 @RequestMapping("/update")
	 public ApiResult update(@RequestBody AttendanceStandards req){
		 if(req == null || req.getGradeId() == null || StringUtils.isEmpty(req.getBeginTime()) || 
				 StringUtils.isEmpty(req.getEndTime()) || req.getId() == null){
			 return ApiResultUtils.ERROR(-1, "参数不全，修改失败！", null);
		 }
		 attendanceStandardsService.update(req);
		 return ApiResultUtils.SUCCESS();
	 }
	 
	 @RequestMapping("/detail")
	 public ApiResult detail(@RequestBody AttendanceStandards req){
		 if(req == null || req.getGradeId() == null){
			 return ApiResultUtils.ERROR(-1, "参数不全，查询失败！", null);
		 }
		 AttendanceStandards detail = attendanceStandardsService.detail(req);
		 return ApiResultUtils.SUCCESS(detail,null);
	 }
}
