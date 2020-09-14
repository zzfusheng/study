package com.bjy.study.controller;

import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.TeacherQueryReq;
import com.bjy.study.model.Deptment;
import com.bjy.study.model.Teacher;
import com.bjy.study.service.DeptmentService;
import com.bjy.study.service.TeacherService;
import com.bjy.study.util.ApiResultUtils;

@RestController
@RequestMapping("/dept")
public class DeptmentController {
	
	@Autowired
	private DeptmentService deptmentService;
	
	@Autowired
	private TeacherService teacherService;

	@RequestMapping("/list")
	public ApiResult queryList(){
		try {
			return ApiResultUtils.SUCCESS(deptmentService.list(),null);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1007001,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "查询失败！",null);
		}
	}
	@RequestMapping("/add")
	public ApiResult add(@RequestBody Deptment req){
		try {
			deptmentService.add(req);
			return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1007002,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "新增失败！",null);
		}
	}
	
	@RequestMapping("/update")
	public ApiResult update(@RequestBody Deptment req){
		try {
			if(req.getId() == null  ||  StringUtils.isEmpty(req.getName())){
				return ApiResultUtils.ERROR(1007003, "信息不完整，更新失败", null);
			}
			deptmentService.update(req);
			return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1007004,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "更新失败！",null);
		}
	}
	
	@RequestMapping("/delete")
	public ApiResult delete(@RequestBody Deptment req){
		try {
			if(req == null && req.getId() != null ){
				return ApiResultUtils.ERROR(1007005, "信息不完整，删除失败", null);
			}
			TeacherQueryReq tqReq = new TeacherQueryReq();
			tqReq.setDeptmentName(req.getName());
			List<Teacher> list = teacherService.list(tqReq);
			if(list.size() > 0) return  ApiResultUtils.ERROR(1007009, "该科室下有"+list.size()+"位老师，不能进行删除。", null);
			deptmentService.delete(req.getId());
			return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1007006,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "删除失败！",null);
		}
	}
	
	
	@RequestMapping("/listAndTeacher")
	public ApiResult listAndTeacher(){
		try {
			return ApiResultUtils.SUCCESS(deptmentService.listAndTeacher(),null);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1007001,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "查询失败！",null);
		}
	}
	
}
