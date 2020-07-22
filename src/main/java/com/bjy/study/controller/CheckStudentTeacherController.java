package com.bjy.study.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.CheckStudentListReq;
import com.bjy.study.dto.rsp.CheckStudentListRsp;
import com.bjy.study.service.CheckStudentService;
import com.bjy.study.util.ApiResultUtils;

@RestController
@RequestMapping("/check")
public class CheckStudentTeacherController {

	@Autowired
	private CheckStudentService checkStudentService;
	
	@PostMapping("/list")
	public ApiResult list(@RequestBody CheckStudentListReq req){
		List<CheckStudentListRsp> result = checkStudentService.list(req);
		return ApiResultUtils.SUCCESS(result, req.getPageDto());
	}
	
	@PostMapping("/pclist")
	public ApiResult pclist(@RequestBody CheckStudentListReq req){
		List<CheckStudentListRsp> result = checkStudentService.listPc(req);
		return ApiResultUtils.SUCCESS(result, req.getPageDto());
	}
}
