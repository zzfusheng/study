package com.bjy.study.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bjy.study.common.ApiResult;
import com.bjy.study.model.StudentLeave;
import com.bjy.study.service.StudentLeaveService;
import com.bjy.study.util.ApiResultUtils;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/leave")
@Slf4j
public class StudentLeaveController {

	@Autowired
	private StudentLeaveService studentLeaveService;
	
	@PostMapping("/add")
	public ApiResult add(@RequestBody StudentLeave req){
		try {
			studentLeaveService.add(req);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(-1, "操作失败", null);
		}
		return ApiResultUtils.SUCCESS();
	}
	
	@PostMapping("/list")
	public ApiResult list(@RequestBody StudentLeave req){
		List<StudentLeave> list = studentLeaveService.listByClassId(req);
		return ApiResultUtils.SUCCESS(list,req.getPageDto());
	}
}
