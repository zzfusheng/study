package com.bjy.study.service.impl;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.bjy.study.dao.TeacherMapper;
import com.bjy.study.dto.req.TeacherQueryReq;
import com.bjy.study.model.Deptment;
import com.bjy.study.model.Teacher;
import com.bjy.study.model.TeacherExample;
import com.bjy.study.service.DeptmentService;
import com.bjy.study.service.TeacherService;
import com.bjy.study.util.LoginUtils;

@Service
public class TeacherServiceImpl implements TeacherService {

	@Autowired
	private TeacherMapper teacherMapper;
	@Autowired
	private DeptmentService deptmentServcie;
	
	@Override
	public List<Teacher> list(TeacherQueryReq req)  {
		TeacherExample example = new TeacherExample();
		TeacherExample.Criteria cri = example.createCriteria();
		cri.andSchoolIdEqualTo(LoginUtils.getCurrentUser().getSchoolId());
		if(req.getDeptmentId() != null) cri.andDeptmentIdEqualTo(req.getDeptmentId());
		if(StringUtils.isNotEmpty(req.getName())){ 
			cri.andNamePhonePinyinLike("%"+ req.getName() +"%");
		}
		List<Teacher> result = teacherMapper.selectByExample(example);
		for(Teacher temp : result){
			if(temp.getCitys() != null)temp.setCityData(JSONArray.parseArray(temp.getCitys(), Long.class));
		}
		return result;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void add(Teacher req) throws Exception{
		req.validate();
		req.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		teacherMapper.insert(req);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void update(Teacher req)throws Exception {
		req.validate();
		req.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		teacherMapper.updateByPrimaryKeySelective(req);
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updatePhoto(Teacher req)throws Exception {
		req.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		teacherMapper.updateByPrimaryKeySelective(req);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delete(Long id) throws Exception{
		teacherMapper.deleteByPrimaryKey(id);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updatePhotos(Map<String, String> successFiles) {
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		TeacherExample example = new TeacherExample();
		TeacherExample.Criteria cri = example.createCriteria();
		cri.andSchoolIdEqualTo(schoolId);
		Teacher teacher;
		for(String key : successFiles.keySet()){
			teacher = new Teacher();
			teacher.setPhoto(successFiles.get(successFiles.get(key)));
			cri.andUserCodeEqualTo(key);
			teacherMapper.updateByExampleSelective(teacher, example);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertBatch(List<Teacher> list) throws Exception {
		List<Deptment> deptmentList = deptmentServcie.list();
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		List<String> codeList = new ArrayList<>();
		for(Teacher temp : list){
			codeList.add(temp.getUserCode());
			temp.setSchoolId(schoolId);
			for(Deptment dp : deptmentList){
				if(dp.getName().trim().equals(temp.getDeptmentName().trim())){
					temp.setDeptmentId(dp.getId());
					break;
				}
			}
			if(temp.getDeptmentId() == null) temp.setDeptmentName(null);
		}
		//删选修改或者新增数据
		TeacherExample example = new TeacherExample();
		TeacherExample.Criteria cri = example.createCriteria();
		cri.andSchoolIdEqualTo(schoolId);
		cri.andUserCodeIn(codeList);
		List<Teacher> needUpdate = teacherMapper.selectByExample(example);
		
		List<Teacher> insertList = new ArrayList<>();
		if(needUpdate != null && needUpdate.size() > 0){//更新
			boolean flag =false;
			for(Teacher temp : list){
				flag =true;
				for(Teacher nu : needUpdate){
					if(temp.getUserCode().equals(nu.getUserCode())){
						nu.setName(temp.getName());
						nu.setGender(temp.getGender());
						nu.setNation(temp.getNation());
						nu.setMarriage(temp.getMarriage());
						nu.setDeptmentId(temp.getDeptmentId());
						nu.setDeptmentName(temp.getDeptmentName());
						nu.setPhone(temp.getPhone());
						//更新
						teacherMapper.updateByPrimaryKey(nu);
						flag = false;
						break;
					}
				}
				if(flag) insertList.add(temp);
			}
		}
		//批量新增
		if(insertList != null && insertList.size() >0)teacherMapper.insertBatch(insertList);
	}

	
}
