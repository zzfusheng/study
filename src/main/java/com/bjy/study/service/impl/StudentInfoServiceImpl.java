package com.bjy.study.service.impl;

import java.util.ArrayList;
import java.util.List;


import com.bjy.study.common.ApiResult;
import com.bjy.study.common.POIUtil;
import com.bjy.study.dao.StudentInfoMapper;
import com.bjy.study.dto.req.StudentClassDTO;
import com.bjy.study.dto.req.StudentInfoDto;
import com.bjy.study.dto.req.StudentInfoListQueryReq;
import com.bjy.study.dto.rsp.StudentListResp;
import com.bjy.study.model.ChangeClassInfo;
import com.bjy.study.model.StudentInfo;
import com.bjy.study.model.StudentInfoExample;
import com.bjy.study.service.ChangeClassInfoService;
import com.bjy.study.service.StudentInfoService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;
import com.google.common.base.Preconditions;

import lombok.extern.slf4j.Slf4j;


/**
 * 服务实现类
 * @author zm
 *
 */
@Slf4j
@Service
public class StudentInfoServiceImpl implements StudentInfoService {
	
	@Autowired
	private StudentInfoMapper studentInfoMapper;
	@Autowired
	private ChangeClassInfoService changeClassInfoService;


	

	private static final int maxRowNum = 4000;
    

    
    /**
	 * 添加{学生信息}数据
	 * @param req
	 * {学生信息}对象
	 * @return 结果
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int add(StudentInfoDto req, Long operatorId) {
        log.info("addStudentInfo with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");
		StudentInfo studentInfo = new StudentInfo();
        BeanUtils.copyProperties(req, studentInfo);
        return this.studentInfoMapper.insertSelective(studentInfo);
	}

	/**
	 * 更新{学生信息}数据
	 * @param req {学生信息}对象
	 * @return 结果
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int mod(StudentInfoDto req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
		StudentInfo studentInfo = new StudentInfo();
        BeanUtils.copyProperties(req, studentInfo);
        
        return this.studentInfoMapper.updateByPrimaryKeySelective(studentInfo);
	}
	/**
	 * 根据{学生信息}id删除数据
	 * @param req {学生信息}id
	 * @return
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int del(StudentInfo req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
		StudentInfo studentInfo = new StudentInfo();
        BeanUtils.copyProperties(req, studentInfo);
        StudentInfoExample exam = new StudentInfoExample();
        StudentInfoExample.Criteria cri = exam.createCriteria();
     cri.andIdEqualTo(req.getId());
        return this.studentInfoMapper.deleteByExample(exam);
         
	}
	/**
	 * 根据{学生信息}id查询数据信息
	 * @param req {学生信息}id
	 * @return
	  */
	@Override
	public ApiResult getDetail(StudentInfo req, Long operatorId) {
        log.info("query studentInfo details with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");
		StudentInfoExample exam = new StudentInfoExample();
        StudentInfoExample.Criteria cri = exam.createCriteria();
        cri.andIdEqualTo(req.getId());
        //查询数据列表
        List<StudentInfo> dataList = studentInfoMapper.selectByExample(exam);
		if(CollectionUtils.isEmpty(dataList)){
			return ApiResultUtils.SUCCESS();
		}

		return ApiResultUtils.SUCCESS(dataList.get(0), null);
	}
	/**
	 * 根据条件查询数据
	 * @return
	  */
	@Override
	public ApiResult queryList(StudentInfoListQueryReq req, Long operatorId) {
        log.info("queryList with params={},operatorId={}", req, operatorId);
		List<StudentListResp> dataList = studentInfoMapper.queryStudentList(req);

		if(CollectionUtils.isEmpty(dataList)){
			return ApiResultUtils.SUCCESS();
		}

		return ApiResultUtils.SUCCESS(dataList.get(0), null);
	}

	@Override
	public ApiResult proc(MultipartFile file, Long operatorId) {
		String[] headers= {"工号", "所属事业部", "所属师资单元", "教师姓名" };
		POIUtil resovler = new POIUtil(file, headers);

		// 1.校验头部信息
		if (!resovler.validateHeader()) {
			return ApiResultUtils.ERROR(1003003, "头部异常",null);
		}

		// 2.校验导入数据
		List<List<Object>> bodyDatas = resovler.getBodyData();

		if (CollectionUtils.isEmpty(bodyDatas) || bodyDatas.size() > maxRowNum) {
			return ApiResultUtils.ERROR(1003003, "数据不存在或者超出4000限制",null);
		}
		//todo
		List<StudentInfo> list = new ArrayList<>();
		studentInfoMapper.insertAll(list);

		return ApiResultUtils.SUCCESS(null, null);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ApiResult changeStudentClass(StudentClassDTO req) {
		Long operateId = LoginUtils.getCurrentUser().getId();
		Long schoolId =  LoginUtils.getCurrentUser().getSchoolId();
		Long[] studentIds = req.getStudentsId();
		Long fromClassId = req.getFromClassId();
		Long toClassId = req.getToClassId();
		if(null==fromClassId){
			return ApiResultUtils.ERROR(1003003, "没有需要转出的班级",null);
		}
		if(null==toClassId){
			return ApiResultUtils.ERROR(1003003, "没有需要转入的班级",null);
		}
		if(null==studentIds&&studentIds.length==0){
			return ApiResultUtils.ERROR(1003003, "没有需要转入的学生",null);
		}
		if(fromClassId.longValue()==toClassId.longValue()){
			return ApiResultUtils.ERROR(1003003, "转入班级和转出班级相同",null);
		}
		List<StudentInfo> studentInfos = new ArrayList<>();
		List<ChangeClassInfo>  changeClassInfoList = new ArrayList<>();
		for (int i = 0; i < studentIds.length; i++) {
			StudentInfo info = new StudentInfo();
			ChangeClassInfo changeClassInfo = new ChangeClassInfo();
			info.setId(studentIds[i]);
			info.setClassId(toClassId);
			info.setUpdateBy(operateId);
			studentInfos.add(info);

			changeClassInfo.setRemark(req.getRemark());
			changeClassInfo.setFromClass(req.getFromClassId());
			changeClassInfo.setToClass(req.getToClassId());
			changeClassInfo.setCreationBy(operateId);
			changeClassInfo.setUpdateBy(operateId);
			changeClassInfo.setSchoolId(schoolId);
			changeClassInfo.setStudentId(studentIds[i]);
			changeClassInfoList.add(changeClassInfo);
		}
		int i =studentInfoMapper.updateClassBatch(studentInfos);
		if(i<=0){
			return ApiResultUtils.ERROR(1003003, "调班失败",null);
		}

	changeClassInfoService.insertInfo(changeClassInfoList);

		return ApiResultUtils.SUCCESS();
	}


}
