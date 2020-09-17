package com.bjy.study.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bjy.study.dao.ClassesMapper;
import com.bjy.study.dao.StudentInfoMapper;
import com.bjy.study.dao.UserClassesMapper;
import com.bjy.study.model.Classes;
import com.bjy.study.model.ClassesExample;
import com.bjy.study.model.ClassesExample.Criteria;
import com.bjy.study.model.StudentInfo;
import com.bjy.study.model.StudentInfoExample;
import com.bjy.study.model.UserClassesExample;
import com.bjy.study.service.ClassesService;
import com.bjy.study.util.LoginUtils;

@Service
public class ClassesServiceImpl implements ClassesService {

	@Autowired
	private ClassesMapper classesMapper;
	
	@Autowired
	private StudentInfoMapper studentInfoMapper;
	
	@Autowired
	private UserClassesMapper userClassesMapper;

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void add(Classes classes) {
		classes.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		classesMapper.insert(classes);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void update(Classes classes) {
		classesMapper.updateByPrimaryKeySelective(classes);
	}

	@Override
	public List<Classes> list(Long gradeId) {
		ClassesExample exam = new ClassesExample();
		Criteria cri = exam.createCriteria();
		cri.andIsGraduEqualTo(0);//未毕业
		cri.andIsDelEqualTo(0);
		if(gradeId != null ){
			cri.andGradeIdEqualTo(gradeId);
		}
		cri.andSchoolIdEqualTo(LoginUtils.getCurrentUser().getSchoolId());
		List<Classes> list = classesMapper.selectByExample(exam);
		return list;
	}
	
	@Override
	public List<Classes> list(List<Long> classesList,Long schoolId) {
		ClassesExample exam = new ClassesExample();
		Criteria cri = exam.createCriteria();
		cri.andIdIn(classesList);
		cri.andSchoolIdEqualTo(schoolId);
		cri.andIsDelEqualTo(0);
		cri.andIsGraduEqualTo(0);
		List<Classes> list = classesMapper.selectByExample(exam);
		return list;
	}
	

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delete(Long id) throws Exception {
		StudentInfoExample exam = new StudentInfoExample();
        StudentInfoExample.Criteria cri = exam.createCriteria();
        cri.andClassIdEqualTo(id);
        cri.andIsDeleteEqualTo(0);
		List<StudentInfo> list = studentInfoMapper.selectByExample(exam);
		if(list != null && list.size() > 0){
			throw new Exception("该班级下有关联的学生，无法删除！");
		}
		Classes record = new Classes();
		record.setId(id);
		record.setIsDel(1);
		classesMapper.updateByPrimaryKeySelective(record);
		
		UserClassesExample example = new UserClassesExample();
		UserClassesExample.Criteria exCri = example.createCriteria();
		exCri.andClassIdEqualTo(id);
		userClassesMapper.deleteByExample(example);
	}

	@Override
	public void graduation(Long gradeId) {
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		Classes record = new Classes();
		record.setIsGradu(1);//毕业
		ClassesExample  example = new ClassesExample();
		ClassesExample.Criteria cri = example.createCriteria();
		cri.andGradeIdEqualTo(gradeId);
		cri.andSchoolIdEqualTo(schoolId);
		classesMapper.updateByExampleSelective(record, example);
	}
	
	
}
