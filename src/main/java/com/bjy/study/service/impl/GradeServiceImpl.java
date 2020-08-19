package com.bjy.study.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bjy.study.dao.ClassesMapper;
import com.bjy.study.dao.GradeMapper;
import com.bjy.study.dao.StudentInfoMapper;
import com.bjy.study.dao.UserClassesMapper;
import com.bjy.study.dto.rsp.GradeClassesForUserDto;
import com.bjy.study.dto.rsp.GradeClassesForUserRsp;
import com.bjy.study.model.Classes;
import com.bjy.study.model.ClassesExample;
import com.bjy.study.model.Grade;
import com.bjy.study.model.GradeExample;
import com.bjy.study.model.GradeExample.Criteria;
import com.bjy.study.model.StudentInfo;
import com.bjy.study.model.StudentInfoExample;
import com.bjy.study.model.UserClasses;
import com.bjy.study.model.UserClassesExample;
import com.bjy.study.service.ClassesService;
import com.bjy.study.service.GradeService;
import com.bjy.study.util.LoginUtils;
import org.springframework.util.CollectionUtils;

@Service
public class GradeServiceImpl implements GradeService {

	@Autowired
	private GradeMapper gradeMapper;
	
	@Autowired
	private ClassesService classesService;
	
	@Autowired
	private ClassesMapper classesMapper;
	
	@Autowired
	private StudentInfoMapper studentMapper;
	
	@Autowired
	private UserClassesMapper userClassesMapper;
	
	@Override
	public List<Grade> queryList() 
	{
		GradeExample exam = new GradeExample();
		Criteria cri = exam.createCriteria();
		cri.andSchoolIdEqualTo(LoginUtils.getCurrentUser().getSchoolId());
		exam.setOrderByClause("grade_id asc");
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
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		//1 班级毕业
		List<Classes> classList = classesService.list(id);
		if(!CollectionUtils.isEmpty(classList)){
            classesService.graduation(id);
            //2 学生毕业
            List<Long> classIds = new ArrayList<>();
            for(Classes temp : classList){
                classIds.add(temp.getId());
            }
            StudentInfo record = new StudentInfo();
            record.setIsFinish(1);//毕业
            StudentInfoExample example = new StudentInfoExample();
            StudentInfoExample.Criteria cri = example.createCriteria();
            cri.andSchoolIdEqualTo(schoolId);
            cri.andGradeIdEqualTo(id);
            cri.andClassIdIn(classIds);
            studentMapper.updateByExampleSelective(record, example);
            //3 年级班级关联毕业
            UserClassesExample ucExam = new UserClassesExample();
            UserClassesExample.Criteria ucCri = ucExam.createCriteria();
            ucCri.andSchoolIdEqualTo(schoolId);
            ucCri.andClassIdIn(classIds);
            UserClasses uc = new UserClasses();
            uc.setIsGradu(1);//毕业
            userClassesMapper.updateByExampleSelective(uc, ucExam);
        }

	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void upgrade() {
		//1 确认最高年级是否完成毕业  未完成毕业进行毕业
		//排序
		List<Grade> gradeList =  queryList();
		Collections.sort(gradeList, new Comparator<Grade>() {
            @Override
            public int compare(Grade o1, Grade o2) {
                return o1.getGradeId().intValue() > o2.getGradeId().intValue()? -1:(o1.getGradeId().intValue()==o2.getGradeId().intValue()? 0:1);
            }
        });
		List<Classes> classList = classesService.list(gradeList.get(0).getId());
		if(classList != null && classList.size() > 0){
			//先毕业最高年级
			graduation(gradeList.get(0).getId());
		}
		//2 升级
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		for(int i =1 ; i < gradeList.size() ; i ++){
			Classes classesRecord = new Classes();
			ClassesExample clExam = new ClassesExample();
			ClassesExample.Criteria clCri = clExam.createCriteria();
			//班级升级年级
			classesRecord.setGradeId(gradeList.get(i-1).getId());
			clCri.andSchoolIdEqualTo(schoolId);
			clCri.andIsGraduEqualTo(0);
			clCri.andGradeIdEqualTo(gradeList.get(i).getId());
			classesMapper.updateByExampleSelective(classesRecord, clExam);
			//学生升级年级
			StudentInfo stuDto = new StudentInfo();
			StudentInfoExample stuExam = new StudentInfoExample();
			StudentInfoExample.Criteria stuCri = stuExam.createCriteria();
			stuDto.setGradeId(gradeList.get(i-1).getId());
			stuCri.andSchoolIdEqualTo(schoolId);
			stuCri.andGradeIdEqualTo(gradeList.get(i).getId());
			stuCri.andIsFinishEqualTo(0);
			studentMapper.updateByExampleSelective(stuDto, stuExam);
		}
	}

	@Override
	public List<GradeClassesForUserRsp> queryListForUser() {
		Map<Long,GradeClassesForUserRsp> result = new HashMap<>();
		List<GradeClassesForUserDto> sqlResult = classesMapper.selectForUser(LoginUtils.getCurrentUser().getSchoolId());
		for(GradeClassesForUserDto dto : sqlResult){
			if(result.containsKey(dto.getGradeId())){
				GradeClassesForUserRsp rsp = result.get(dto.getGradeId());
				dto.setKey(dto.getGradeName()+"_"+dto.getClassName());
				dto.setLabel(dto.getClassName());
				rsp.getChildren().add(dto);
			}else{
				GradeClassesForUserRsp rsp = new GradeClassesForUserRsp();
				rsp.setGradeId(dto.getGradeId());
				rsp.setGradeName(dto.getGradeName());
				rsp.setKey(dto.getGradeName());
				rsp.setLabel(dto.getGradeName());
				List<GradeClassesForUserDto> dtoList = new ArrayList<>();
				dto.setKey(dto.getGradeName()+"_"+dto.getClassName());
				dto.setLabel(dto.getClassName());
				dtoList.add(dto);
				rsp.setChildren(dtoList);
				result.put(dto.getGradeId(), rsp);
			}
		}
		List<GradeClassesForUserRsp> list = new ArrayList<>();
		for(Long key :result.keySet()){
			list.add(result.get(key));
		}
		return list;
	}

	@Override
	public Grade qureryGradeById(Long gradeId) {
		GradeExample example = new GradeExample();
		Criteria criteria = example.createCriteria();
		criteria.andIdEqualTo(gradeId);
		List<Grade> gradeList = gradeMapper.selectByExample(example);
		if(CollectionUtils.isEmpty(gradeList)){
			return  null;
		}
		return gradeList.get(0);
	}

}
