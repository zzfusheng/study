package com.bjy.study.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import javax.annotation.Resource;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dao.ExamSubjectMapper;
import com.bjy.study.dto.req.ExamSubjectListQueryReq;
import com.bjy.study.model.ExamSubject;
import com.bjy.study.model.ExamSubjectExample;
import com.bjy.study.service.ExamSubjectService;
import com.bjy.study.util.ApiResultUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.base.Preconditions;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import lombok.extern.slf4j.Slf4j;

/**
 * 服务实现类
 * @author zq
 *
 */
@Slf4j
@Service
public class ExamSubjectServiceImpl implements ExamSubjectService {
	
	@Autowired
	private ExamSubjectMapper examSubjectMapper;
	

	
    
    
    

    
     private static final int maxRowNum = 1000;
    
    /**
     * 异步处理导入数据
     */
    private static int corePoolSize = Runtime.getRuntime().availableProcessors();

    private final static ExecutorService executorService = Executors.newFixedThreadPool(corePoolSize);
    
    
    /**
	 * 添加{考试科目表}数据
	 * @param req {考试科目表}对象
	 * @return 结果
	 */
	@Override
	public int add(ExamSubject req, Long operatorId) {
        log.info("addExamSubject with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");
		ExamSubject examSubject = new ExamSubject();
        BeanUtils.copyProperties(req, examSubject);
        return this.examSubjectMapper.insertSelective(examSubject);
	}

	/**
	 * 更新{考试科目表}数据
	 * @param req {考试科目表}对象
	 * @return 结果
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int mod(ExamSubject req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
		ExamSubject examSubject = new ExamSubject();
        BeanUtils.copyProperties(req, examSubject);
        
        return this.examSubjectMapper.updateByPrimaryKeySelective(examSubject);
	}
	/**
	 * 根据{考试科目表}id删除数据
	 * @param req {考试科目表}id
	 * @return
	 */
	@Override
	public int del(ExamSubject req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
		ExamSubject examSubject = new ExamSubject();
        BeanUtils.copyProperties(req, examSubject);
        ExamSubjectExample exam = new ExamSubjectExample();
        ExamSubjectExample.Criteria cri = exam.createCriteria();
        cri.andIdEqualTo(req.getId());
        return this.examSubjectMapper.deleteByExample(exam);
         
	}
	/**
	 * 根据{考试科目表}id查询数据信息
	 * @param req {考试科目表}id
	 * @return
	  */
	@Override
	public ApiResult getDetail(ExamSubject req, Long operatorId) {
        log.info("query examSubject details with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");
		ExamSubjectExample exam = new ExamSubjectExample();
        ExamSubjectExample.Criteria cri = exam.createCriteria();
        cri.andIdEqualTo(req.getId());
        //查询数据列表
        List<ExamSubject> dataList = examSubjectMapper.selectByExample(exam);
         
        if(dataList!=null && dataList.size()>0){
        	ExamSubject examSubject=dataList.get(0);
        	
        		 
        }
        
        return ApiResultUtils.SUCCESS();
	}
	/**
	 * 根据条件查询数据
	 * @return
	  */
	@Override
	public ApiResult queryList(ExamSubjectListQueryReq req, Long operatorId) {
        log.info("queryList with params={},operatorId={}", req, operatorId);
         
          
		ExamSubjectExample exam = new ExamSubjectExample();
        ExamSubjectExample.Criteria cri = exam.createCriteria();


        if(req.getSubjectName()!=null && !"".equals(req.getSubjectName())){
             cri.andSubjectNameLike("%"+req.getSubjectName()+"%");
        }


        //查询数据列表
        List<ExamSubject> dataList = examSubjectMapper.selectByExample(exam);
        
       return ApiResultUtils.SUCCESS();
	}
	

	
    
}
