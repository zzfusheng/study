package com.bjy.study.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bjy.study.common.PageDto;
import com.bjy.study.dao.TeacherAcademicMapper;
import com.bjy.study.dto.req.TeacherAcademicListReq;
import com.bjy.study.model.TeacherAcademic;
import com.bjy.study.model.TeacherAcademicExample;
import com.bjy.study.service.TeacherAcademicService;
import com.bjy.study.util.LoginUtils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class TeacherAcademicServiceImpl implements TeacherAcademicService {

	
	@Autowired
	private TeacherAcademicMapper teacherAcademicMapper;

	@Override
	public void add(TeacherAcademic req) {
		req.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		teacherAcademicMapper.insert(req);
	}

	@Override
	public void update(TeacherAcademic req) {
		teacherAcademicMapper.updateByPrimaryKeySelective(req);
	}

	@Override
	public void delete(TeacherAcademic req) {
		teacherAcademicMapper.deleteByPrimaryKey(req.getId());
	}

	@Override
	public List<TeacherAcademic> list(TeacherAcademicListReq req) {
		TeacherAcademicExample exam = new TeacherAcademicExample();
		TeacherAcademicExample.Criteria cri = exam.createCriteria();
		cri.andSchoolIdEqualTo(req.getSchoolId());
        if(req.getClassIds() != null && req.getClassIds().size() > 0) cri.andClassIdIn(req.getClassIds());
      //查询数据总数
		if(req.getPageDto() == null) req.setPageDto(new PageDto());
		int rowNum = teacherAcademicMapper.countByExample(exam);
		int beginNum=(req.getPageDto().getPageNum()-1)*(req.getPageDto().getPageSize());
		int pageSize=req.getPageDto().getPageSize();
		exam.setLimitStart(beginNum);
		exam.setLimitEnd(pageSize);
		if(rowNum == 0){
			return null;
		}
		if(req.getClassIds() != null && req.getClassIds().size() ==0) req.setClassIds(null); 
		List<TeacherAcademic> dataList = teacherAcademicMapper.selectByClassIds(req.getClassIds(),beginNum,pageSize);
		PageDto pageDto = req.getPageDto();
        pageDto.setCount(rowNum);
        pageDto.setCurPageCount(dataList == null ? 0 : dataList.size()); 
		return dataList;
	}

	@Override
	public TeacherAcademic queryDetail(TeacherAcademic req) {
		TeacherAcademicExample exam = new TeacherAcademicExample();
		TeacherAcademicExample.Criteria cri = exam.createCriteria();
		cri.andSchoolIdEqualTo(LoginUtils.getCurrentUser().getSchoolId());
		cri.andClassIdEqualTo(req.getClassId());
		cri.andSubjectEqualTo(req.getSubject());
		List<TeacherAcademic> list = teacherAcademicMapper.selectByExample(exam);
		if(list != null && list.size() > 0) return list.get(0);
		return null;
	}

}
