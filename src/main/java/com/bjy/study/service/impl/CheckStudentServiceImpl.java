package com.bjy.study.service.impl;

import java.io.ByteArrayInputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.bjy.study.common.FileDTO;
import com.bjy.study.common.FileVO;
import com.bjy.study.dao.CheckStudentMapper;
import com.bjy.study.dao.CheckStudentPhotoMapper;
import com.bjy.study.dao.StudentInfoMapper;
import com.bjy.study.dto.req.CheckStudentDetailReq;
import com.bjy.study.model.CheckStudent;
import com.bjy.study.model.CheckStudentExample;
import com.bjy.study.model.CheckStudentPhoto;
import com.bjy.study.model.CheckStudentPhotoExample;
import com.bjy.study.model.StudentInfo;
import com.bjy.study.service.CheckStudentService;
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
	
	@Autowired
	private CheckStudentMapper checkStudentMapper;
	
	@Autowired
	private CheckStudentPhotoMapper checkStudentPhotoMapper;
	
	@Autowired
	private StudentInfoMapper studentInfoMapper;
	
	@Autowired
	private OSSPlugin ossPlugin;

	@Override
	public void addCheck(CheckStudent checkStudent) {
		CheckStudentExample example = new CheckStudentExample();
		CheckStudentExample.Criteria cri = example.createCriteria();
		cri.andCheckDateEqualTo(checkStudent.getCheckDate());
		cri.andStudentIdEqualTo(checkStudent.getStudentId());
		List<CheckStudent> cs = checkStudentMapper.selectByExample(example);
		if(cs == null || cs.size() <1){//新增
			checkStudent.setCheckEnd(null);
			checkStudentMapper.insert(checkStudent);
		}else{//update
			CheckStudent record = new CheckStudent();
			record.setId(cs.get(0).getId());
			record.setCheckEnd(checkStudent.getCheckEnd());
			record.setCheckEndPhoto(checkStudent.getCheckStartPhoto());
			checkStudentMapper.updateByPrimaryKeySelective(record);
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
}
