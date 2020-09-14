package com.bjy.study.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.PropertySource;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.bjy.study.common.ApiResult;
import com.bjy.study.common.FileDTO;
import com.bjy.study.common.FileVO;
import com.bjy.study.common.StringUtil;
import com.bjy.study.dto.req.TeacherQueryReq;
import com.bjy.study.dto.rsp.TeacherImageResult;
import com.bjy.study.model.Deptment;
import com.bjy.study.model.Teacher;
import com.bjy.study.service.DeptmentService;
import com.bjy.study.service.TeacherService;
import com.bjy.study.util.ApiResultUtils;
import org.springframework.beans.factory.annotation.Value;
import com.bjy.study.util.ExcelException;
import com.bjy.study.util.ExcelUtil;
import com.bjy.study.util.ExcelUtilTeacher;
import com.bjy.study.util.FileUtils;
import com.bjy.study.util.LoginUtils;
import com.bjy.study.util.OSSPlugin;

@RestController
@RequestMapping("/teacher")
@PropertySource(value = {"classpath:application.properties"})
public class TeacherController {
	
	@Value("${picture.endpoint}")
	private String endpoint;
	@Value("${picture.bucketName}")
	private String bucketName;
	@Value("${picture.picLocation}")
	private String picLocation;
	@Value("${picture.accessKeyId}")
	private String accessKeyId;
	@Value("${picture.accessKeySecret}")
	private String accessKeySecret;

	@Autowired
	private TeacherService teacherService;
	
	@Autowired
	private DeptmentService deptmentServcie;
	
	@Autowired
	private OSSPlugin ossPlugin;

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
	
	@RequestMapping("/queryListByIds")
	public ApiResult queryListByIds(@RequestBody TeacherQueryReq req){
		try {
			return ApiResultUtils.SUCCESS(teacherService.queryListByIds(req),null);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1008001,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "查询失败！",null);
		}
	}
	
	
	@RequestMapping("/listByDept")
	public ApiResult queryListByDeptment(@RequestBody TeacherQueryReq req){
		try {
			return ApiResultUtils.SUCCESS(teacherService.listByDeptmentId(req),null);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1008001,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "查询失败！",null);
		}
	}
	
	@RequestMapping("/add")
	public ApiResult add(@RequestBody Teacher req){
		try {
			if(req.getCityData() != null) req.setCitys(JSON.toJSONString(req.getCityData()));
		return 	teacherService.add(req);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1008002,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "新增失败！",null);
		}
	}
	
	@RequestMapping("/update")
	public ApiResult update(@RequestBody Teacher req){
		try {
			if(req.getCityData() != null) req.setCitys(JSON.toJSONString(req.getCityData()));
			return  teacherService.update(req);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1008004,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "更新失败！",null);
		}
	}
	
	@RequestMapping("/delete")
	public ApiResult delete(@RequestBody Teacher req){
		try {
			if(req == null ){
				return ApiResultUtils.ERROR(1008005, "信息不完整，删除失败", null);
			}
			teacherService.delete(req.getId());
			return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(1008006,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "删除失败！",null);
		}
	}
	
	@ResponseBody
    @RequestMapping(value = {"importExcel.json","importExcel.m"})
    public ApiResult importExcel(MultipartFile file){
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
		fieldMap.put("科室名称(多个科室使用\",\"隔开)", "deptmentName");	
		fieldMap.put("联系电话", "phone");	
		
		List<Teacher> excelResult = null;
		try {
			if("xls".equals(extName)){
				excelResult = ExcelUtilTeacher.excelToList(file.getInputStream(), "Sheet1", Teacher.class, fieldMap, null,1);
			}else if("xlsx".equals(extName)){
				excelResult = ExcelUtilTeacher.excelXlsxToList(file.getInputStream(), "Sheet1", Teacher.class, fieldMap, null,1);
			}else{
				return ApiResultUtils.ERROR(-1, "请导入excel文件！",null);
			}
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(-1, "excel内容解析错误，请检查导入文件内容！",null);
		} 
		
		//校验数据
		if(excelResult != null && excelResult.size() > 0){
			Map<String,Deptment> mapDept = new HashMap<>();
			List<Deptment> deptmentList = deptmentServcie.list();
			for(Deptment dept : deptmentList){
				if(mapDept.containsKey(dept.getName())){
					continue;
				}else{
					mapDept.put(dept.getName(), dept);
				}
			}
			List<Teacher> success = new ArrayList<>();
			List<List<Object>> failList = new ArrayList<>();
			boolean flag;

			List<String> codeList = excelResult.stream().map(it->it.getUserCode()).collect(Collectors.toList());
			for(Teacher temp : excelResult){
				flag = true;
				temp.setImportMsg("");
				if(temp.getName() == null || StringUtils.isEmpty(temp.getName())){
					flag = false;
					temp.setImportMsg(temp.getImportMsg() + "姓名不能为空;");
				}
				if(temp.getUserCode()  == null || StringUtils.isEmpty(temp.getUserCode())){
					flag = false;
					temp.setImportMsg(temp.getImportMsg() + "员工工号不能为空;");
				}
				if(temp.getUserCode()  != null || !StringUtils.isEmpty(temp.getUserCode())){
					List<String> codes = codeList.stream().filter(s -> s.equals(temp.getUserCode())).collect(Collectors.toList());
					if(codes.size()>1){
						flag = false;
						temp.setImportMsg(temp.getImportMsg() + "员工工号表格中不能重复;");
					}
//					List<Teacher> teacherList = teacherService.listTeacher(temp.getUserCode());
//					if(!CollectionUtils.isEmpty(teacherList)){
//						flag = false;
//						temp.setImportMsg(temp.getImportMsg() + "员工工号系统已存在，不能重复;");
//					}
				}
				if(temp.getDeptmentName()  == null || StringUtils.isEmpty(temp.getDeptmentName())){
					flag = false;
					temp.setImportMsg(temp.getImportMsg() + "科室不能为空;");
				}
				else{
					if(mapDept.containsKey(temp.getDeptmentName())){
						temp.setDeptmentId(mapDept.get(temp.getDeptmentName()).getId());
					}else{
						flag = false;
						temp.setImportMsg(temp.getImportMsg() + "科室不存在;");
					}
				}
				if(temp.getPhone()  == null || StringUtils.isEmpty(temp.getPhone())){
					flag = false;
					temp.setImportMsg(temp.getImportMsg() + "员工联系电话不能为空;");
				}
				if(StringUtils.isNotEmpty(temp.getGender())){
					if(!temp.getGender().trim().equals("男") && !temp.getGender().trim().equals("女")){
						flag = false;
						temp.setImportMsg(temp.getImportMsg() + "性别填写错误;");
					}
				}
				if(StringUtils.isNotEmpty(temp.getMarriage())){
					if(!temp.getMarriage().trim().equals("未婚") && !temp.getMarriage().trim().equals("已婚")){
						flag = false;
						temp.setImportMsg(temp.getImportMsg() + "婚姻状况填写错误;");
					}
				}
				if(flag){
					success.add(temp);
				}else{
					List<Object> objList =new ArrayList<>();
					objList.add(temp.getName());
					objList.add(temp.getUserCode());
					objList.add(temp.getGender());
					objList.add(temp.getNation());
					objList.add(temp.getMarriage());
					objList.add(temp.getDeptmentName());
					objList.add(temp.getPhone());
					objList.add(temp.getImportMsg());
					failList.add(objList);
				}
			}
			if(success.size() > 0 ){
				try {
					teacherService.insertBatch(success);
					Map<String,Object> result = new HashMap<>();
					result.put("SUCCESS", success.size());
					result.put("FAIL", failList.size());
					result.put("list", failList);
					return ApiResultUtils.SUCCESS(result, null);
				} catch (Exception e) {
					e.printStackTrace();
					return ApiResultUtils.ERROR(-1, "excel数据导入报错，请联系管理员",null);
				}
			}else{
				Map<String,Object> result = new HashMap<>();
				result.put("SUCCESS", 0);
				result.put("FAIL", failList.size());
				result.put("list", failList);
				return ApiResultUtils.SUCCESS(result, null);
			}
		}else{
			return ApiResultUtils.ERROR(-1, "excel数据内容为空",null);
		}
	}
	
	
	
	@ResponseBody
    @RequestMapping(value = {"imgImport.json","imgImport.m"})
    public ApiResult imgImport(@RequestParam("files") MultipartFile[] files){
		TeacherImageResult result = new TeacherImageResult();
		System.out.println("上传的图片数："+files.length);
		result.setTotal(files.length); 
		Map<String,String> successFiles = new HashMap<>();
		Map<String,String> failFiles = new HashMap<>();
        for (MultipartFile file : files) {    //循环保存文件
        	  //获取文件名
            String fileName = file.getOriginalFilename();
            //获取文件后缀名
            String suffixName = fileName.substring(fileName.lastIndexOf(".")+1);
            if (file.getSize() / 1000 > 10000){//大小
            	failFiles.put(fileName, "图片大小超过10M");
            }else{
                //判断上传文件格式
                String fileType = file.getContentType();
                if (fileType.equals("image/jpg") || fileType.equals("image/png") || fileType.equals("image/jpeg")) {
                	try {
	                	FileDTO input = new FileDTO();
	                    input.setName(fileName);
	                    input.setExt(suffixName);
	                    input.setStream(file.getInputStream());
	                    String scene = "TEACHER_PHOTO_UPLOAD";
	                    Map config = new HashMap<>();
	                    config.put("endpoint", endpoint);
	                    config.put("bucketName", bucketName);
	                    config.put("picLocation",picLocation);
	                    config.put("accessKeyId", accessKeyId);
	                    config.put("accessKeySecret", accessKeySecret);
	                    FileVO fv = ossPlugin.upload(input,scene,config);
						successFiles.put(fileName.substring(0,fileName.lastIndexOf(".")), fv.getUrl());
					} catch (Exception e) {
						// TODO 自动生成的 catch 块
						e.printStackTrace();
						failFiles.put(fileName, "图片上传失败");
					}
                	
                	
                }else{//图片格式不正确
                	failFiles.put(fileName, "图片格式不正确");
                }
            }
        }
        //头像入库
        teacherService.updatePhotos(successFiles,failFiles);
        
        result.setSuccess(successFiles.size());
        result.setFail(failFiles.size());
        result.setFailDetail(failFiles);
        
        
		return ApiResultUtils.SUCCESS(result,null);
	}
	
	
	@ResponseBody
	@PostMapping(value = {"imgUpload.json","imgUpload.m"})
    public ApiResult imgUpload(MultipartFile file, HttpServletRequest request){
		if(file == null ){
			ApiResultUtils.ERROR(-4, "文件不能为空。", null);
		}
		String resultUrl = "";
		  //获取文件名
        String fileName = file.getOriginalFilename();
        //获取文件后缀名
        String suffixName = fileName.substring(fileName.lastIndexOf(".")+1);
        if (file.getSize() / 1000 > 10000){//大小
        	return ApiResultUtils.ERROR(-1, "图片大小超过10M", null);
        }else{
            //判断上传文件格式
            String fileType = file.getContentType();
            if (fileType.equals("image/jpg") || fileType.equals("image/png") || fileType.equals("image/jpeg")) {
                try {
                	FileDTO input = new FileDTO();
                    input.setName(fileName);
                    input.setExt(suffixName);
                    input.setStream(file.getInputStream());
                    String scene = "TEACHER_PHOTO_UPLOAD";
                    Map config = new HashMap<>();
					config.put("endpoint", endpoint);
					config.put("bucketName", bucketName);
					config.put("picLocation",picLocation);
					config.put("accessKeyId", accessKeyId);
					config.put("accessKeySecret", accessKeySecret);
					FileVO fv = ossPlugin.upload(input,scene,config);
					return ApiResultUtils.SUCCESS(fv,null);
				} catch (Exception e) {
					e.printStackTrace();
					return ApiResultUtils.ERROR(-5, "图片上传失败", null);
				}
            }else{//图片格式不正确
            	return ApiResultUtils.ERROR(-3, "图片格式不正确", null);
            }
        }
	}
}
