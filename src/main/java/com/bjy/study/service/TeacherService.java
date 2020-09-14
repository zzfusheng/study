package com.bjy.study.service;

import java.util.List;
import java.util.Map;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.TeacherQueryReq;
import com.bjy.study.model.Teacher;

public interface TeacherService {

	List<Teacher> list(TeacherQueryReq req);
	
	List<Teacher> listByDeptmentId(TeacherQueryReq req);

	ApiResult add(Teacher req) throws Exception;

	ApiResult update(Teacher req) throws Exception;

	void delete(Long id) throws Exception;

	/**
	 * 头像入库
	 * @param successFiles
	 * @param map 
	 * @param failFiles 
	 */
	void updatePhotos(Map<String, String> successFiles,  Map<String, String> failFiles);

	/**
	 * 批量导入
	 * @param list
	 */
	void insertBatch(List<Teacher> list)  throws Exception;

	void updatePhoto(Teacher req) throws Exception;

	List<Teacher> listTeacher(String code);

	List<Teacher> queryListByIds(TeacherQueryReq req);
}
