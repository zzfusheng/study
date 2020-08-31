package com.bjy.study.service;


import java.util.List;
import java.util.Map;

import com.bjy.study.dto.rsp.CheckStudentResp;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.fastjson.JSONObject;
import com.bjy.study.dto.req.CheckStudentDetailReq;
import com.bjy.study.dto.req.CheckStudentListReq;
import com.bjy.study.dto.rsp.CheckStudentListRsp;
import com.bjy.study.model.CheckStudent;
import com.bjy.study.model.CheckStudentPhoto;
import com.bjy.study.model.StudentLeave;

public interface CheckStudentService {

	void addCheck(StringBuffer sb);

	void insertPhoto(Long id, MultipartFile uploadFile) throws Exception;

	List<CheckStudentPhoto> selectPhotoList(List<Long> ids);

	void updatePhoto(Long id, MultipartFile uploadFile) throws Exception;

	void delete(Long studentId);

	List<CheckStudentResp> queryDetail(CheckStudentDetailReq req);

	List<CheckStudent> queryCheckDetail(CheckStudent req);

	String uploadImg(byte[] picByte)throws Exception;

	List<CheckStudentListRsp> list(CheckStudentListReq req);

	void leave(StudentLeave req);

	List<CheckStudentListRsp> listPc(CheckStudentListReq req);

	void insertBatchPhoto(Map<Long, MultipartFile> successFile);

	void addTimeCheck(List<CheckStudent> checkStudentList);
}
