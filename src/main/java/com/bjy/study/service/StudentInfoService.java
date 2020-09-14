package com.bjy.study.service;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.StudentClassDTO;
import com.bjy.study.dto.req.StudentInfoDto;
import com.bjy.study.dto.req.StudentInfoListQueryReq;
import com.bjy.study.dto.rsp.StudentListResp;
import com.bjy.study.model.StudentInfo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;


public interface StudentInfoService {
    /**
     * 添加{学生信息}数据
     * @param req {学生信息}对象
     * @return 结果
     */
    ApiResult add(StudentInfoDto req, Long operatorId);
    /**
     * 更新{学生信息}数据
     * @param req {学生信息}对象
     * @return 结果
     */
    ApiResult mod(StudentInfoDto req, Long operatorId);
    /**
     * 根据{学生信息}id删除数据
     * @param req {学生信息}id
     * @return
     */
    int del(StudentInfo req, Long operatorId);
    /**
     * 根据{学生信息}id查询数据信息
     * @param req {学生信息}id
     * @return
     */
    ApiResult getDetail(StudentInfo req, Long operatorId);
    /**
     * 根据条件查询数据
     * @return
     */
    ApiResult queryList(StudentInfoListQueryReq req, Long operatorId);

    ApiResult proc(MultipartFile file, Long operatorId,Integer procType);

    ApiResult changeStudentClass(StudentClassDTO req);

    void updatePhotos(Map<String, String> successFiles,Long classId,Long gradeId);

    void updatePhoto(StudentInfo req);

    List<StudentInfo> queryStudentByName(StudentInfoListQueryReq req);
	List<StudentInfo> queryListByClassId(long parseLong);

    ApiResult studentList(StudentInfoListQueryReq req, Long id);

    StudentInfo queryStudentById(Long studentId);

    ApiResult procParent(MultipartFile file, Long operatorId);

    List<StudentInfoDto> queryExportList(StudentInfoListQueryReq req);

    ApiResult queryStudentAnalyList(StudentInfoListQueryReq req, Long id);

	ApiResult listByIds(StudentInfoListQueryReq req, Long id);
}
