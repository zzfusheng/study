package com.bjy.study.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bjy.study.dao.DeptmentMapper;
import com.bjy.study.dao.TeacherMapper;
import com.bjy.study.model.Deptment;
import com.bjy.study.model.DeptmentExample;
import com.bjy.study.service.DeptmentService;
import com.bjy.study.util.LoginUtils;
import com.bjy.study.util.RedisUtil;

@Service
public class DeptmentServiceImpl implements DeptmentService {
	
	@Autowired
	private RedisUtil redisUtil;
	
	@Autowired
	private DeptmentMapper deptmentMapper;
	
	@Autowired
	private TeacherMapper teacherMapper;
	
	
	@Override
	public List<Deptment> list() {
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		Object obj = redisUtil.get("DEPTMENT_"+schoolId);
		if(obj == null){
			DeptmentExample exam = new DeptmentExample();
			DeptmentExample.Criteria cri = exam.createCriteria();
			cri.andSchoolIdEqualTo(schoolId);
			List<Deptment> list = deptmentMapper.selectByExample(exam);
			redisUtil.set("DEPTMENT_"+schoolId,list);
			return list;
		}
		return (List<Deptment>) obj;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void add(Deptment req) throws Exception {
		if(StringUtils.isEmpty(req.getName())) throw new Exception("科室名称不能为空。");
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		req.setSchoolId(schoolId);
		deptmentMapper.insert(req);
		Object obj = redisUtil.get("DEPTMENT_"+schoolId);
		if(obj == null){
			List<Deptment> list = new ArrayList<>();
			list.add(req);
			redisUtil.set("DEPTMENT_"+schoolId,list);
		}else{
			List<Deptment> list = (List<Deptment>) obj;
			list.add(req);
			redisUtil.set("DEPTMENT_"+schoolId,list);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void update(Deptment req) throws Exception {
		if(StringUtils.isEmpty(req.getName()) || req.getId() == null) throw new Exception("修改信息不全。");
		deptmentMapper.updateByPrimaryKeySelective(req);
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		redisUtil.remove("DEPTMENT_"+schoolId);
		DeptmentExample exam = new DeptmentExample();
		DeptmentExample.Criteria cri = exam.createCriteria();
		cri.andSchoolIdEqualTo(schoolId);
		List<Deptment> list = deptmentMapper.selectByExample(exam);
		redisUtil.set("DEPTMENT_"+schoolId,list);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delete(Long id) throws Exception {
		if(id == null )throw new Exception("删除信息不全。");
		deptmentMapper.deleteByPrimaryKey(id);
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		redisUtil.remove("DEPTMENT_"+schoolId);
		DeptmentExample exam = new DeptmentExample();
		DeptmentExample.Criteria cri = exam.createCriteria();
		cri.andSchoolIdEqualTo(schoolId);
		List<Deptment> list = deptmentMapper.selectByExample(exam);
		redisUtil.set("DEPTMENT_"+schoolId,list);
		//删除老师科室信息
		teacherMapper.deleteDeptment(id);
	}

}
