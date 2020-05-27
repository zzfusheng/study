package com.bjy.study.service.impl;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Resource;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dao.ExamMapper;
import com.bjy.study.dto.req.ExamListQueryReq;
import com.bjy.study.model.Exam;
import com.bjy.study.model.ExamExample;
import com.bjy.study.service.ExamService;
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

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import lombok.extern.slf4j.Slf4j;

/**
 * 服务实现类
 * @author zm
 *
 */
@Slf4j
@Service
public class ExamServiceImpl implements ExamService {
	
	@Autowired
	private ExamMapper examMapper;
	

	

    


    

    
    /**
	 * 添加{考试信息}数据
	 * @param req {考试信息}对象
	 * @return 结果
	 */
	@Override
	public int add(Exam req, Long operatorId) {
        log.info("addExam with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");
		Exam exam = new Exam();
        BeanUtils.copyProperties(req, exam);
        return this.examMapper.insertSelective(exam);
	}

	/**
	 * 更新{考试信息}数据
	 * @param req {考试信息}对象
	 * @return 结果
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int mod(Exam req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
		Exam exam = new Exam();
        BeanUtils.copyProperties(req, exam);
        
        return this.examMapper.updateByPrimaryKeySelective(exam);
	}
	/**
	 * 根据{考试信息}id删除数据
	 * @param req{考试信息}id
	 * @return
	 */
	@Override
	public int del(Exam req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");

        ExamExample examExample = new ExamExample();
        ExamExample.Criteria cri = examExample.createCriteria();
        cri.andIdEqualTo(req.getId());

        
        return this.examMapper.deleteByExample(examExample);
         
	}
	/**
	 * 根据{考试信息}id查询数据信息
	 * @param req {考试信息}id
	 * @return
	  */
	@Override
	public ApiResult getDetail(Exam req, Long operatorId) {
        Preconditions.checkArgument(null != req, "请求参数不能为空");
		ExamExample exam = new ExamExample();
        ExamExample.Criteria cri = exam.createCriteria();
        cri.andIdEqualTo(req.getId());
        //查询数据列表
        List<Exam> dataList = examMapper.selectByExample(exam);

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
	public ApiResult queryList(ExamListQueryReq req, Long operatorId) {
        log.info("queryList with params={},operatorId={}", req, operatorId);
         
          
		ExamExample exam = new ExamExample();
        ExamExample.Criteria cri = exam.createCriteria();

        if(req.getExamName()!=null && !"".equals(req.getExamName())){
             cri.andExamNameLike("%"+req.getExamName()+"%");
        }

        //查询数据列表
        List<Exam> dataList = examMapper.selectByExample(exam);


		if(CollectionUtils.isEmpty(dataList)){
			return ApiResultUtils.SUCCESS();
		}

		return ApiResultUtils.SUCCESS(dataList.get(0), null);
	}
	


	
    
}
