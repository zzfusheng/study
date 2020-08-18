package com.bjy.study.service;

import java.util.List;

import com.bjy.study.dto.rsp.GradeClassesForUserRsp;
import com.bjy.study.model.Grade;

public interface GradeService {

	public List<Grade> queryList();
	
	public void update(Grade grade);
	
	public void add(Grade grade) throws Exception;
	
	public void delete(Long id) throws Exception;

	public List<Grade> list(List<Long> tempLongList,Long schoolId);

	/**
	 * 毕业
	 * @param id
	 */
	public void graduation(Long id);

	/**
	 * 升级
	 */
	public void upgrade();

	public List<GradeClassesForUserRsp> queryListForUser();

    Grade qureryGradeById(Long gradeId);
}
