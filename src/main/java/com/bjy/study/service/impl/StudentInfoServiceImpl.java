package com.bjy.study.service.impl;

import java.util.ArrayList;
import java.util.List;


import com.bjy.study.common.ApiResult;
import com.bjy.study.dao.StudentInfoMapper;
import com.bjy.study.dto.req.StudentInfoDto;
import com.bjy.study.dto.req.StudentInfoListQueryReq;
import com.bjy.study.dto.rsp.StudentListResp;
import com.bjy.study.model.StudentInfo;
import com.bjy.study.model.StudentInfoExample;
import com.bjy.study.service.StudentInfoService;
import com.bjy.study.util.ApiResultUtils;
import org.apache.logging.log4j.core.util.UuidUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;
import com.google.common.base.Preconditions;

import lombok.extern.slf4j.Slf4j;

import javax.xml.bind.annotation.adapters.CollapsedStringAdapter;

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
    StudentInfoService studentInfoService;
    

    
    /**
	 * 添加{学生信息}数据
	 * @param req
	 * {学生信息}对象
	 * @return 结果
	 */
	@Override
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

    
}
