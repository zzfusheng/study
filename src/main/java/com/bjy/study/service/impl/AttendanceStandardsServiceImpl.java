package com.bjy.study.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bjy.study.dao.AttendanceStandardsMapper;
import com.bjy.study.model.AttendanceStandards;
import com.bjy.study.model.AttendanceStandardsExample;
import com.bjy.study.service.AttendanceStandardsService;
import com.bjy.study.util.LoginUtils;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class AttendanceStandardsServiceImpl implements AttendanceStandardsService {

	@Autowired
	private AttendanceStandardsMapper attendanceStandardsMapper;

	@Override
	public void add(AttendanceStandards req) {
		req.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		attendanceStandardsMapper.insert(req);
	}

	@Override
	public void update(AttendanceStandards req) {
		attendanceStandardsMapper.updateByPrimaryKeySelective(req);
	}

	@Override
	public AttendanceStandards detail(AttendanceStandards req) {
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		AttendanceStandardsExample example = new AttendanceStandardsExample();
		AttendanceStandardsExample.Criteria cri = example.createCriteria();
		cri.andSchoolIdEqualTo(schoolId);
		cri.andGradeIdEqualTo(req.getGradeId());
		List<AttendanceStandards> result = attendanceStandardsMapper.selectByExample(example);
		if(result == null || result.size() < 1) return null;
		return result.get(0);
	}
}
