package com.bjy.study.controller;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.TeacherQueryReq;
import com.bjy.study.model.Teacher;
import com.bjy.study.service.TeacherService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.ExcelException;
import com.bjy.study.util.ExcelUtil;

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
	
	@ResponseBody
    @RequestMapping(value = {"importExcel.json","importExcel.m"})
    public ApiResult importExcel(@RequestParam("file") MultipartFile file){
		if(file.isEmpty())
    	{
    		return ApiResultUtils.ERROR(-1, "excel参数为空！",null);
    	} 
        
        String fileName = file.getOriginalFilename();   //原文件名
        // 文件后缀名
        String extName = fileName.substring(fileName.lastIndexOf(".") + 1);
        if (StringUtils.isEmpty(extName)) {
            return ApiResultUtils.ERROR(-2,
                    "文件类型不符合要求不能上传！",null);
        }
		//excel字段对应 对象属性
        LinkedHashMap<String, String> fieldMap = new LinkedHashMap<String, String>();
        fieldMap.put("姓名", "name");
		fieldMap.put("职工号", "userCode");	
		fieldMap.put("性别", "gender");	
		fieldMap.put("民族", "nation");	
		fieldMap.put("婚姻状况", "marriage");	
		fieldMap.put("科室名称", "deptmentName");	
		fieldMap.put("联系电话", "phone");	
		
		List<Teacher> list = null ;
		try {
			if("xls".equals(extName)){
				list = ExcelUtil.excelToList(file.getInputStream(), "Sheet1", Teacher.class, fieldMap, null,1);
			}else if("xlsx".equals(extName)){
				list = ExcelUtil.excelXlsxToList(file.getInputStream(), "Sheet1", Teacher.class, fieldMap, null,1);
			}else{
				return ApiResultUtils.ERROR(-1, "请导入excel文件！",null);
			}
			return ApiResultUtils.SUCCESS(list, null);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(-1, "请导入excel文件！",null);
		} 
	}
}
