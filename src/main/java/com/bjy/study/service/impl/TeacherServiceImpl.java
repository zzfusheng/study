package com.bjy.study.service.impl;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.bjy.study.common.ApiResult;
import com.bjy.study.util.ApiResultUtils;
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
import org.springframework.util.CollectionUtils;

@Service
public class TeacherServiceImpl implements TeacherService {

	@Autowired
	private TeacherMapper teacherMapper;
	@Autowired
	private DeptmentService deptmentServcie;
	
	@Override
	public List<Teacher> list(TeacherQueryReq req)  {
		List<Teacher> result = teacherMapper.selectList(LoginUtils.getCurrentUser().getSchoolId(),req.getDeptmentName(),req.getName());
		for(Teacher temp : result){
			if(temp.getCitys() != null)temp.setCityData(JSONArray.parseArray(temp.getCitys(), Long.class));
		}
		return result;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ApiResult add(Teacher req) throws Exception{
		req.validate();
		req.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		if(StringUtils.isNotBlank(req.getUserCode())){
		TeacherExample example = new TeacherExample();
		TeacherExample.Criteria criteria = example.createCriteria();
		criteria.andUserCodeEqualTo(req.getUserCode());
		criteria.andSchoolIdEqualTo(req.getSchoolId());
		List<Teacher> list=teacherMapper.selectByExample(example);
		if(!CollectionUtils.isEmpty(list)){
			return ApiResultUtils.ERROR(-1,"职工号不能重复",null);
		}
		}
		teacherMapper.insert(req);
		return  ApiResultUtils.SUCCESS();
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ApiResult update(Teacher req)throws Exception {
		req.validate();
		req.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		if(StringUtils.isNotBlank(req.getUserCode())){
			TeacherExample example = new TeacherExample();
			TeacherExample.Criteria criteria = example.createCriteria();
			criteria.andUserCodeEqualTo(req.getUserCode());
			criteria.andSchoolIdEqualTo(req.getSchoolId());
			criteria.andIdNotEqualTo(req.getId());
			List<Teacher> list=teacherMapper.selectByExample(example);
			if(!CollectionUtils.isEmpty(list)){
				return ApiResultUtils.ERROR(-1,"职工号不能重复",null);
			}
		}
		teacherMapper.updateByPrimaryKeySelective(req);
		return ApiResultUtils.SUCCESS();
	}
	
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updatePhoto(Teacher req)throws Exception {
		req.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		teacherMapper.updateByPrimaryKeySelective(req);
	}

	@Override
	public List<Teacher> listTeacher(String code) {
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		TeacherExample example = new TeacherExample();
		TeacherExample.Criteria criteria = example.createCriteria();
		criteria.andSchoolIdEqualTo(schoolId);
		criteria.andUserCodeEqualTo(code);
		List<Teacher> list=teacherMapper.selectByExample(example);
		return  list;

	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delete(Long id) throws Exception{
		teacherMapper.deleteByPrimaryKey(id);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updatePhotos(Map<String, String> successFiles, Map<String, String> failFiles) {
		Map<String, String> copy = new HashMap<>();
		//过滤出来不在老师列表中的
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		for(String key : successFiles.keySet()){
			System.out.println("更新：" + key + "::::" + successFiles.get(key) + "::::" + schoolId);
			if(teacherMapper.updatPhoto(key, successFiles.get(key),schoolId) < 1){ 
				failFiles.put(key, "该教师不存在，更新失败！");
			}else{
				copy.put(key, successFiles.get(key));
			}
		}
		successFiles = copy;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void insertBatch(List<Teacher> list) throws Exception {
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		List<String> codeList = new ArrayList<>();
		for(Teacher temp : list){
			codeList.add(temp.getUserCode());
			temp.setSchoolId(schoolId);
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
		}else{
			insertList = list;
		}
		//批量新增
		if(insertList != null && insertList.size() >0)teacherMapper.insertBatch(insertList);
	}

	@Override
	public List<Teacher> listByDeptmentId(TeacherQueryReq req) {
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		TeacherExample example = new TeacherExample();
		TeacherExample.Criteria cri = example.createCriteria();
		cri.andSchoolIdEqualTo(schoolId);
		cri.andDeptmentIdEqualTo(req.getDeptmentId());
		List<Teacher> result = teacherMapper.selectByExample(example);
		return result;
	}

	@Override
	public List<Teacher> queryListByIds(TeacherQueryReq req) {
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		TeacherExample example = new TeacherExample();
		TeacherExample.Criteria cri = example.createCriteria();
		cri.andSchoolIdEqualTo(schoolId);
		cri.andIdIn(req.getIds());
		List<Teacher> result = teacherMapper.selectByExample(example);
		return result;
	}

	
}
