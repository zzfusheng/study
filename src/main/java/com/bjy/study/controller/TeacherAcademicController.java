package com.bjy.study.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.TeacherAcademicListReq;
import com.bjy.study.model.TeacherAcademic;
import com.bjy.study.service.TeacherAcademicService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;

@RestController
@RequestMapping("/academic")
public class TeacherAcademicController {

	@Autowired
	private TeacherAcademicService teacherAcademicService;
	
	
	@PostMapping("/add")
	public ApiResult add(@RequestBody TeacherAcademic req){
		TeacherAcademic rsp  = teacherAcademicService.queryDetail(req);
		if(rsp != null) return ApiResultUtils.ERROR(-1, "该班级"+req.getSubject()+"的任课老师已存在，不允许添加。", null);
		teacherAcademicService.add(req);
		return ApiResultUtils.SUCCESS();
	}
	
	@PostMapping("/update")
	public ApiResult update(@RequestBody TeacherAcademic req){
		teacherAcademicService.update(req);
		return ApiResultUtils.SUCCESS();
	}
	
	@PostMapping("/delete")
	public ApiResult delete(@RequestBody TeacherAcademic req){
		teacherAcademicService.delete(req);
		return ApiResultUtils.SUCCESS();
	}
	
	@PostMapping("/list")
	public ApiResult list(@RequestBody TeacherAcademicListReq req){
		if(req == null) req = new TeacherAcademicListReq();
		req.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		List<TeacherAcademic> list = teacherAcademicService.list(req);
		return ApiResultUtils.SUCCESS(list,req.getPageDto());
	}
}
