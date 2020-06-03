package com.bjy.study.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bjy.study.dao.GradeMapper;
import com.bjy.study.model.Classes;
import com.bjy.study.model.Grade;
import com.bjy.study.model.GradeExample;
import com.bjy.study.model.GradeExample.Criteria;
import com.bjy.study.service.ClassesService;
import com.bjy.study.service.GradeService;
import com.bjy.study.util.LoginUtils;

@Service
public class GradeServiceImpl implements GradeService {

	@Autowired
	private GradeMapper gradeMapper;
	
	@Autowired
	private ClassesService classesService;
	
	@Override
	public List<Grade> queryList() 
	{
		GradeExample exam = new GradeExample();
		Criteria cri = exam.createCriteria();
		cri.andSchoolIdEqualTo(LoginUtils.getCurrentUser().getSchoolId());
		exam.setOrderByClause("grade_id desc");
		List<Grade> list = gradeMapper.selectByExample(exam);
		return list;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void update(Grade grade) {
		gradeMapper.updateByPrimaryKeySelective(grade);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void add(Grade grade) throws Exception {
		List<Grade> list = queryList();
		int maxNum = 1;
		for(Grade temp : list){
			maxNum = temp.getGradeId() > maxNum ? temp.getGradeId() : maxNum;
			if(temp.getGradeName().equals(grade.getGradeName())){
				throw new Exception("年级已存在，不能添加！");
			}
		}
		grade.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		grade.setGradeId(maxNum+1);
		gradeMapper.insert(grade);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delete(Long id) throws Exception {
		List<Classes> list = classesService.list(id);
		if(list != null && list.size() > 0){
			throw new Exception("该年级下有关联的班级，不能删除！");
		}
		gradeMapper.deleteByPrimaryKey(id);
	}

	@Override
	public List<Grade> list(List<Long> tempLongList,Long schoolId) {
		GradeExample exam = new GradeExample();
		Criteria cri = exam.createCriteria();
		cri.andSchoolIdEqualTo(schoolId);
		cri.andIdIn(tempLongList);
		List<Grade> list = gradeMapper.selectByExample(exam);
		return list;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void graduation(Long id) {
		//1 毕业班级关联
		
		//2 毕业班级
		
		//3 毕业学生
		
		//4 
	}

}
