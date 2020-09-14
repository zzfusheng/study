package com.bjy.study.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bjy.study.dao.DeptmentMapper;
import com.bjy.study.dao.TeacherMapper;
import com.bjy.study.dto.rsp.DeptTeacher;
import com.bjy.study.model.Deptment;
import com.bjy.study.model.DeptmentExample;
import com.bjy.study.model.Teacher;
import com.bjy.study.model.TeacherExample;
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
		DeptmentExample exam = new DeptmentExample();
		DeptmentExample.Criteria cri = exam.createCriteria();
		cri.andSchoolIdEqualTo(schoolId);
		List<Deptment> list = deptmentMapper.selectByExample(exam);
		return list;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void add(Deptment req) throws Exception {
		if(StringUtils.isEmpty(req.getName())) throw new Exception("科室名称不能为空。");
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		req.setSchoolId(schoolId);
		deptmentMapper.insert(req);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void update(Deptment req) throws Exception {
		if(StringUtils.isEmpty(req.getName()) || req.getId() == null) throw new Exception("修改信息不全。");
		deptmentMapper.updateByPrimaryKeySelective(req);
		//更新教师信息
		Teacher teacher = new Teacher();
		teacher.setDeptmentName(req.getName());
		TeacherExample example = new TeacherExample();
		TeacherExample.Criteria cri = example.createCriteria();
		cri.andSchoolIdEqualTo(LoginUtils.getCurrentUser().getSchoolId());
		cri.andDeptmentIdEqualTo(req.getId());
		teacherMapper.updateByExampleSelective(teacher, example);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delete(Long id) throws Exception {
		if(id == null )throw new Exception("删除信息不全。");
		deptmentMapper.deleteByPrimaryKey(id);
		teacherMapper.deleteDeptment(id,LoginUtils.getCurrentUser().getSchoolId());
	}

	@Override
	public List<DeptTeacher> listAndTeacher() {
		
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		
		DeptmentExample exam = new DeptmentExample();
		DeptmentExample.Criteria cri = exam.createCriteria();
		cri.andSchoolIdEqualTo(schoolId);
		List<Deptment> list = deptmentMapper.selectByExample(exam);
		
		if(list == null) return null;
		
		Map<Long,DeptTeacher> resultMap = new HashMap<>();
		for(Deptment tmpe : list){
			DeptTeacher dt = new DeptTeacher();
			dt.setDept(tmpe);
			resultMap.put(tmpe.getId(), dt);
		}
		
		
		TeacherExample example = new TeacherExample();
		TeacherExample.Criteria criT = example.createCriteria();
		criT.andSchoolIdEqualTo(schoolId);
		List<Teacher> result = teacherMapper.selectByExample(example);
		
		for(Teacher teacher : result){
			if(resultMap.containsKey(teacher.getDeptmentId())){
				if(resultMap.get(teacher.getDeptmentId()).getTeachers() == null){
					List<Teacher> teachers = new ArrayList<>();
					teachers.add(teacher);
					resultMap.get(teacher.getDeptmentId()).setTeachers(teachers);
				}else{
					resultMap.get(teacher.getDeptmentId()).getTeachers().add(teacher);
				}
			}
		}
		
		return new ArrayList(resultMap.values());
	}

}
