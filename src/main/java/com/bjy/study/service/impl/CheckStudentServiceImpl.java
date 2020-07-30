package com.bjy.study.service.impl;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.bjy.study.common.FileDTO;
import com.bjy.study.common.FileVO;
import com.bjy.study.common.PageDto;
import com.bjy.study.dao.CheckStudentMapper;
import com.bjy.study.dao.CheckStudentPhotoMapper;
import com.bjy.study.dao.StudentInfoMapper;
import com.bjy.study.dto.req.CheckStudentDetailReq;
import com.bjy.study.dto.req.CheckStudentListReq;
import com.bjy.study.dto.rsp.CheckStudentListRsp;
import com.bjy.study.model.AttendanceStandards;
import com.bjy.study.model.CheckStudent;
import com.bjy.study.model.CheckStudentExample;
import com.bjy.study.model.CheckStudentPhoto;
import com.bjy.study.model.CheckStudentPhotoExample;
import com.bjy.study.model.Classes;
import com.bjy.study.model.StudentInfo;
import com.bjy.study.model.StudentInfoExample;
import com.bjy.study.model.StudentLeave;
import com.bjy.study.service.AttendanceStandardsService;
import com.bjy.study.service.CheckStudentService;
import com.bjy.study.service.ClassesService;
import com.bjy.study.service.ModelMessageService;
import com.bjy.study.util.LoginUtils;
import com.bjy.study.util.OSSPlugin;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@PropertySource(value = {"classpath:application.properties"})
public class CheckStudentServiceImpl implements CheckStudentService{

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
	
	private static final SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMddHHmmssSSS");
	
	private static final SimpleDateFormat formater = new SimpleDateFormat("yyyyMMdd");
	
	private static final SimpleDateFormat fmtHHmm = new SimpleDateFormat("HHmm");
	
	@Autowired
	private CheckStudentMapper checkStudentMapper;
	
	@Autowired
	private CheckStudentPhotoMapper checkStudentPhotoMapper;
	
	@Autowired
	private StudentInfoMapper studentInfoMapper;
	
	@Autowired
	private OSSPlugin ossPlugin;
	
	@Autowired
	private ClassesService classesService;
	
	@Autowired
	 private AttendanceStandardsService attendanceStandardsService;
	
	@Autowired
	 private ModelMessageService  modelMessageService;
	

	@Override
	public void addCheck(CheckStudent checkStudent) {
		try {
			//获取考勤学生年级信息
			StudentInfoExample stuExample = new StudentInfoExample();
			StudentInfoExample.Criteria stuCri = stuExample.createCriteria();
			stuCri.andIdEqualTo(checkStudent.getStudentId());
			List<StudentInfo> stuInfos = studentInfoMapper.selectByExample(stuExample);
			if(stuInfos == null || stuInfos.size() <1) return;
				
			//获取年级考勤规则
			AttendanceStandards attReq = new AttendanceStandards();
			attReq.setSchoolId(checkStudent.getSchoolId());
			attReq.setGradeId(stuInfos.get(0).getGradeId());
			AttendanceStandards attStandards = attendanceStandardsService.detail(attReq);
			
			CheckStudentExample example = new CheckStudentExample();
			CheckStudentExample.Criteria cri = example.createCriteria();
			cri.andCheckDateEqualTo(checkStudent.getCheckDate());
			cri.andStudentIdEqualTo(checkStudent.getStudentId());
			List<CheckStudent> cs = checkStudentMapper.selectByExample(example);
			if(cs == null || cs.size() <1){//新增
				checkStudent.setCheckEnd(null);
				String startTime = formater.format(new Date())+(attStandards == null? "080000000" : (fmtHHmm.format(attStandards.getBeginTime())+"00000"));
				if(checkStudent.getCheckStart().before(fmt.parse(startTime))){
					checkStudent.setConditionStart(1);//正常
				}else{
					checkStudent.setConditionStart(2);//迟到
				}
				checkStudentMapper.insert(checkStudent);
			}else{//update
				CheckStudent record = new CheckStudent();
				record.setId(cs.get(0).getId());
				record.setCheckEnd(checkStudent.getCheckEnd());
				record.setCheckEndPhoto(checkStudent.getCheckStartPhoto());
				if(cs.get(0).getConditionEnd() == null || cs.get(0).getConditionEnd().intValue() ==0){
					String startTime =formater.format(new Date())+(attStandards == null? "170000000" : (fmtHHmm.format(attStandards.getEndTime())+"00000"));
					if(record.getCheckEnd().before(fmt.parse(startTime))){
						record.setConditionEnd(2);//早退
					}else{
						record.setConditionEnd(1);//正常出校
					}
				}
				checkStudentMapper.updateByPrimaryKeySelective(record);
			}
			modelMessageService.sendStudentCheck(checkStudent);
		} catch (ParseException e) {
			e.printStackTrace();
		}
	}

	@Override
	public void insertPhoto(Long id, MultipartFile file) throws Exception {
		//获取文件名
        String fileName = file.getOriginalFilename();
        //获取文件后缀名
        String suffixName = fileName.substring(fileName.lastIndexOf(".")+1);
		FileDTO input = new FileDTO();
        input.setName(fileName);
        input.setExt(suffixName);
        input.setStream(file.getInputStream());
        String scene = "CHECK_PHOTO_UPLOAD";
        Map config = new HashMap<>();
		config.put("endpoint", endpoint);
		config.put("bucketName", bucketName);
		config.put("picLocation",picLocation);
		config.put("accessKeyId", accessKeyId);
		config.put("accessKeySecret", accessKeySecret);
		FileVO fv = ossPlugin.upload(input,scene,config);
		
		CheckStudentPhoto record = new CheckStudentPhoto();
		record.setPicUrl(fv.getUrl());
		record.setStudentId(id);
		checkStudentPhotoMapper.insert(record);
		
	}

	@Override
	public List<CheckStudentPhoto> selectPhotoList(List<Long> ids) {
		CheckStudentPhotoExample example = new CheckStudentPhotoExample();
		CheckStudentPhotoExample.Criteria cri = example.createCriteria();
		cri.andStudentIdIn(ids);
		return checkStudentPhotoMapper.selectByExample(example);
	}

	@Override
	public void updatePhoto(Long id, MultipartFile file) throws Exception{
		//获取文件名
        String fileName = file.getOriginalFilename();
        //获取文件后缀名
        String suffixName = fileName.substring(fileName.lastIndexOf(".")+1);
		FileDTO input = new FileDTO();
        input.setName(fileName);
        input.setExt(suffixName);
        input.setStream(file.getInputStream());
        String scene = "CHECK_PHOTO_UPLOAD";
        Map config = new HashMap<>();
		config.put("endpoint", endpoint);
		config.put("bucketName", bucketName);
		config.put("picLocation",picLocation);
		config.put("accessKeyId", accessKeyId);
		config.put("accessKeySecret", accessKeySecret);
		FileVO fv = ossPlugin.upload(input,scene,config);
		
		checkStudentPhotoMapper.updateByStudentId(id,fv.getUrl());
		
	}

	@Override
	public void delete(Long studentId) {
		CheckStudentPhotoExample example = new CheckStudentPhotoExample();
		CheckStudentPhotoExample.Criteria cri = example.createCriteria();
		cri.andStudentIdEqualTo(studentId);
		checkStudentPhotoMapper.deleteByExample(example);
	}

	@Override
	public CheckStudent queryDetail(CheckStudentDetailReq req) {
		CheckStudentExample example = new CheckStudentExample();
		CheckStudentExample.Criteria cri = example.createCriteria();
		cri.andCheckDateEqualTo(req.getDate());
		cri.andStudentIdEqualTo(LoginUtils.getParentCurrentUser().getCurrentStudent().getId());
		List<CheckStudent> result = checkStudentMapper.selectByExample(example);
		if(result == null || result.size() <1 ) return null;
		return result.get(0);
	}

	@Override
	public String uploadImg(byte[] picByte) throws Exception {
        //获取文件后缀名
		FileDTO input = new FileDTO();
        input.setName(fmt.format(new Date(System.currentTimeMillis())));
        input.setExt("jpg");
        input.setStream(new ByteArrayInputStream(picByte));
        String scene = "CHECK_PHOTO_UPLOAD";
        Map config = new HashMap<>();
		config.put("endpoint", endpoint);
		config.put("bucketName", bucketName);
		config.put("picLocation",picLocation);
		config.put("accessKeyId", accessKeyId);
		config.put("accessKeySecret", accessKeySecret);
		FileVO fv = ossPlugin.upload(input,scene,config);
		return fv.getUrl();
	}

	@Override
	public List<CheckStudentListRsp> list(CheckStudentListReq req) {
		List<CheckStudentListRsp> rsp = new ArrayList<>();
		StudentInfoExample studentExample = new StudentInfoExample();
		StudentInfoExample.Criteria studentCri = studentExample.createCriteria();
		studentCri.andClassIdEqualTo(req.getClassId());
		studentCri.andIsDeleteEqualTo(0);
		studentCri.andIsFinishEqualTo(0);
		if(StringUtils.isNotEmpty(req.getName())) studentCri.andNameEqualTo(req.getName());
		
		if(req.getPageDto() == null){
			req.setPageDto( new PageDto());
			req.getPageDto().setPageNum(1);
			req.getPageDto().setPageSize(100);
		}
		int rows = studentInfoMapper.countByExample(studentExample);
		req.getPageDto().setCount(rows);
		studentExample.setLimitStart((req.getPageDto().getPageNum()-1)*req.getPageDto().getPageSize());
		studentExample.setLimitEnd(req.getPageDto().getPageSize());
		
		List<StudentInfo> studentList = studentInfoMapper.selectByExample(studentExample);
		req.getPageDto().setCurPageCount(studentList != null? studentList.size():0);
		
		if(studentList == null || studentList.size() <1) return null;
		
		List<Long> ids = new ArrayList<>();
		for(StudentInfo temp : studentList){
			ids.add(temp.getId());
		}
		
		CheckStudentExample example = new CheckStudentExample();
		CheckStudentExample.Criteria cri = example.createCriteria();
		cri.andCheckDateEqualTo(req.getDate());
		cri.andStudentIdIn(ids);
		List<CheckStudent> result = checkStudentMapper.selectByExample(example);
		
		Map<Long,CheckStudent> map = result.stream().collect(Collectors.toMap(e -> e.getStudentId(), e -> e ));
		for(StudentInfo temp : studentList){
			CheckStudentListRsp tempRsp = new CheckStudentListRsp();
			tempRsp.setClassId(temp.getClassId());
			tempRsp.setGradeId(temp.getGradeId());
			tempRsp.setId(temp.getId());
			tempRsp.setName(temp.getName());
			tempRsp.setPic(temp.getPic());
			tempRsp.setPinyin(temp.getPinyin());
			tempRsp.setStudentNo(temp.getStudentNo());
			tempRsp.setStudentNumber(temp.getStudentNumber());
			tempRsp.setTelNumber(temp.getTelNumber());
			
			CheckStudent cs = map.get(temp.getId());
			if(cs == null){
				tempRsp.setCheckDate(req.getDate());
				tempRsp.setCheckStart(null);
				tempRsp.setCheckEnd(null);
				tempRsp.setConditionEnd(4);
				tempRsp.setConditionStart(4);
			}else{
				tempRsp.setCheckDate(cs.getCheckDate());
				tempRsp.setCheckEnd(cs.getCheckEnd());
				tempRsp.setCheckStart(cs.getCheckStart());
				tempRsp.setConditionEnd(cs.getConditionEnd());
				tempRsp.setConditionStart(cs.getConditionStart());
			}
			rsp.add(tempRsp);
		}
		
		return rsp;
	}
	
	/**
	 * 请假
	 */
	@Override
	public void leave(StudentLeave req) {
		try {
			String start=formater.format(req.getStartTime());
			String end =formater.format(req.getEndTime());
			if(start.equals(end)){
				CheckStudentExample example = new CheckStudentExample();
				CheckStudentExample.Criteria cri = example.createCriteria();
				cri.andCheckDateEqualTo(start);
				cri.andStudentIdEqualTo(req.getStudentId());
				List<CheckStudent> cs = checkStudentMapper.selectByExample(example);
				if(cs != null && cs.size() > 0){//update
					cs.get(0).setConditionEnd(3);
					cs.get(0).setConditionStart(3);
					checkStudentMapper.updateByPrimaryKeySelective(cs.get(0));
				}else{
					CheckStudent checkStudent = new CheckStudent();
					checkStudent.setCheckDate(start);
					checkStudent.setClassId(req.getClassId());
					checkStudent.setSchoolId(req.getSchoolId());
					checkStudent.setStudentId(req.getStudentId());
					checkStudent.setStudentName(req.getStudentName());
					checkStudent.setConditionEnd(3);
					checkStudent.setConditionStart(3);
					checkStudentMapper.insert(checkStudent);
				}
			}else{
				Date d1=formater.parse(start);
				Date d2=formater.parse(end);
				long daysBetween=(d2.getTime()-d1.getTime()+1000000)/(60*60*24*1000);
				Calendar   calendar = new GregorianCalendar(); 
				for(int i = 0 ; i <= daysBetween ;i ++){
					calendar.setTime(d1);
					calendar.add(calendar.DATE,1*i);
					CheckStudentExample example = new CheckStudentExample();
					CheckStudentExample.Criteria cri = example.createCriteria();
					cri.andCheckDateEqualTo(formater.format(calendar.getTime()));
					cri.andStudentIdEqualTo(req.getStudentId());
					List<CheckStudent> cs = checkStudentMapper.selectByExample(example);
					if(cs != null && cs.size() > 0){//update
						cs.get(0).setConditionEnd(3);
						cs.get(0).setConditionStart(3);
						checkStudentMapper.updateByPrimaryKeySelective(cs.get(0));
					}else{
						CheckStudent checkStudent = new CheckStudent();
						checkStudent.setCheckDate(formater.format(calendar.getTime()));
						checkStudent.setClassId(req.getClassId());
						checkStudent.setSchoolId(req.getSchoolId());
						checkStudent.setStudentId(req.getStudentId());
						checkStudent.setStudentName(req.getStudentName());
						checkStudent.setConditionEnd(3);
						checkStudent.setConditionStart(3);
						checkStudentMapper.insert(checkStudent);
					}
				}
			}
		} catch (ParseException e) {
			e.printStackTrace();
		}
	}

	@Override
	public List<CheckStudentListRsp> listPc(CheckStudentListReq req) {
		List<CheckStudentListRsp> rsp = new ArrayList<>();
		StudentInfoExample studentExample = new StudentInfoExample();
		StudentInfoExample.Criteria studentCri = studentExample.createCriteria();
		studentCri.andSchoolIdEqualTo(LoginUtils.getCurrentUser().getSchoolId());
		if(req.getGradeId() != null) studentCri.andGradeIdEqualTo(req.getGradeId());
		if(req.getClassPcId() != null)studentCri.andClassIdEqualTo(req.getClassPcId());
		studentCri.andIsDeleteEqualTo(0);
		studentCri.andIsFinishEqualTo(0);
		if(StringUtils.isNotEmpty(req.getName())) studentCri.andNameEqualTo(req.getName());
		
		if(req.getPageDto() == null){
			req.setPageDto( new PageDto());
		}
		int rows = studentInfoMapper.countByExample(studentExample);
		req.getPageDto().setCount(rows);
		studentExample.setLimitStart((req.getPageDto().getPageNum()-1)*req.getPageDto().getPageSize());
		studentExample.setLimitEnd(req.getPageDto().getPageSize());
		
		List<StudentInfo> studentList = studentInfoMapper.selectByExample(studentExample);
		req.getPageDto().setCurPageCount(studentList != null? studentList.size():0);
		
		if(studentList == null || studentList.size() <1) return null;
		
		List<Long> ids = new ArrayList<>();
		for(StudentInfo temp : studentList){
			ids.add(temp.getId());
		}
		
		CheckStudentExample example = new CheckStudentExample();
		CheckStudentExample.Criteria cri = example.createCriteria();
		cri.andCheckDateEqualTo(req.getDate());
		cri.andStudentIdIn(ids);
		List<CheckStudent> result = checkStudentMapper.selectByExample(example);
		
		List<Classes> classeList = classesService.list(null);
		Map<Long,Classes> mapClass = classeList.stream().collect(Collectors.toMap(e -> e.getId(), e -> e ));
		
		Map<Long,CheckStudent> map = result.stream().collect(Collectors.toMap(e -> e.getStudentId(), e -> e ));
		for(StudentInfo temp : studentList){
			CheckStudentListRsp tempRsp = new CheckStudentListRsp();
			tempRsp.setClassId(temp.getClassId());
			tempRsp.setGradeId(temp.getGradeId());
			tempRsp.setId(temp.getId());
			tempRsp.setName(temp.getName());
			tempRsp.setPic(temp.getPic());
			tempRsp.setPinyin(temp.getPinyin());
			tempRsp.setStudentNo(temp.getStudentNo());
			tempRsp.setStudentNumber(temp.getStudentNumber());
			tempRsp.setTelNumber(temp.getTelNumber());
			
			Classes tempClass = mapClass.get(temp.getClassId());
			if(tempClass != null) tempRsp.setClassName(tempClass.getClassName());
			
			CheckStudent cs = map.get(temp.getId());
			if(cs == null){
				tempRsp.setCheckDate(req.getDate());
				tempRsp.setCheckStart(null);
				tempRsp.setCheckEnd(null);
				tempRsp.setConditionEnd(4);
				tempRsp.setConditionStart(4);
			}else{
				tempRsp.setCheckDate(cs.getCheckDate());
				tempRsp.setCheckEnd(cs.getCheckEnd());
				tempRsp.setCheckStart(cs.getCheckStart());
				tempRsp.setConditionEnd(cs.getConditionEnd());
				tempRsp.setConditionStart(cs.getConditionStart());
			}
			rsp.add(tempRsp);
		}
		
		return rsp;
	}

	@Override
	public void insertBatchPhoto(Map<Long, MultipartFile> successFile) {
		CheckStudentPhotoExample example = new CheckStudentPhotoExample();
		CheckStudentPhotoExample.Criteria cri = example.createCriteria();
		cri.andStudentIdIn(new ArrayList<>(successFile.keySet()));
		checkStudentPhotoMapper.deleteByExample(example);
		
		
		for(Long key : successFile.keySet()){
			MultipartFile file = successFile.get(key);
			//获取文件名
	        String fileName = file.getOriginalFilename();
	        //获取文件后缀名
	        String suffixName = fileName.substring(fileName.lastIndexOf(".")+1);
			FileDTO input = new FileDTO();
	        FileVO fv;
			try {
				input.setName(fileName);
				input.setExt(suffixName);
				input.setStream(file.getInputStream());
				String scene = "CHECK_PHOTO_UPLOAD";
				Map config = new HashMap<>();
				config.put("endpoint", endpoint);
				config.put("bucketName", bucketName);
				config.put("picLocation",picLocation);
				config.put("accessKeyId", accessKeyId);
				config.put("accessKeySecret", accessKeySecret);
				fv = ossPlugin.upload(input,scene,config);
			} catch (Exception e) {
				// TODO 自动生成的 catch 块
				e.printStackTrace();
				continue;
			}
			
			CheckStudentPhoto record = new CheckStudentPhoto();
			record.setPicUrl(fv.getUrl());
			record.setStudentId(key);
			checkStudentPhotoMapper.insert(record);
		}
		
	}
}
