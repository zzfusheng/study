package com.bjy.study.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.Resource;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dao.ExamStudentScoreMapper;
import com.bjy.study.dto.req.ExamStudentScoreListQueryReq;
import com.bjy.study.model.ExamStudentScore;
import com.bjy.study.model.ExamStudentScoreExample;
import com.bjy.study.service.ExamStudentScoreService;
import com.bjy.study.util.ApiResultUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.multipart.MultipartFile;
import com.google.common.base.Preconditions;

import lombok.extern.slf4j.Slf4j;

/**
 * 服务实现类
 * @author zq
 *
 */
@Slf4j
@Service
public class ExamStudentScoreServiceImpl implements ExamStudentScoreService {
	
	@Autowired
	private ExamStudentScoreMapper examStudentScoreMapper;
	

	
    
    
    
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    

     private static final int maxRowNum = 1000;
    

    
    /**
	 * 添加{}数据
	 * @param req {}对象
	 * @return 结果
	 */
	@Override
	public int add(ExamStudentScore req, Long operatorId) {
        log.info("addExamStudentScore with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");
		ExamStudentScore examStudentScore = new ExamStudentScore();
        BeanUtils.copyProperties(req, examStudentScore);
        return this.examStudentScoreMapper.insertSelective(examStudentScore);
	}

	/**
	 * 更新{}数据
	 * @param req {}对象
	 * @return 结果
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int mod(ExamStudentScore req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
		ExamStudentScore examStudentScore = new ExamStudentScore();
        BeanUtils.copyProperties(req, examStudentScore);
        
        return this.examStudentScoreMapper.updateByPrimaryKeySelective(examStudentScore);
	}
	/**
	 * 根据{}id删除数据
	 * @param req {}id
	 * @return
	 */
	@Override
	public int del(ExamStudentScore req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
		ExamStudentScore examStudentScore = new ExamStudentScore();
        BeanUtils.copyProperties(req, examStudentScore);
        ExamStudentScoreExample exam = new ExamStudentScoreExample();
        ExamStudentScoreExample.Criteria cri = exam.createCriteria();
        cri.andIdEqualTo(req.getId());
        
        
        return this.examStudentScoreMapper.deleteByExample(exam);
         
	}
	/**
	 * 根据{}id查询数据信息
	 * @param req {}id
	 * @return
	  */
	@Override
	public ApiResult getDetail(ExamStudentScore req, Long operatorId) {
        log.info("query examStudentScore details with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");
		ExamStudentScoreExample exam = new ExamStudentScoreExample();
        ExamStudentScoreExample.Criteria cri = exam.createCriteria();
        cri.andIdEqualTo(req.getId());
        //查询数据列表
        List<ExamStudentScore> dataList = examStudentScoreMapper.selectByExample(exam);
         
        if(dataList!=null && dataList.size()>0){
        	ExamStudentScore examStudentScore=dataList.get(0);
        	
        		 
        }
        
        return ApiResultUtils.SUCCESS();
	}
	/**
	 * 根据条件查询数据
	 * @return
	  */
	@Override
	public ApiResult queryList(ExamStudentScoreListQueryReq req, Long operatorId) {
        log.info("queryList with params={},operatorId={}", req, operatorId);
         
          
		ExamStudentScoreExample exam = new ExamStudentScoreExample();
        ExamStudentScoreExample.Criteria cri = exam.createCriteria();


        if(req.getExamName()!=null && !"".equals(req.getExamName())){
             cri.andExamNameLike("%"+req.getExamName()+"%");
        }


        //查询数据列表
        List<ExamStudentScore> dataList = examStudentScoreMapper.selectByExample(exam);
        
		return ApiResultUtils.SUCCESS(dataList,null);
	}
	

}
