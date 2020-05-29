package com.bjy.study.service.impl;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Resource;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dao.BehaviorTypeMapper;
import com.bjy.study.dto.req.BehaviorTypeListQueryReq;
import com.bjy.study.model.BehaviorType;
import com.bjy.study.model.BehaviorTypeExample;
import com.bjy.study.service.BehaviorTypeService;
import com.bjy.study.util.ApiResultUtils;
import com.google.common.base.Preconditions;
import org.apache.logging.log4j.core.util.UuidUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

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
public class BehaviorTypeServiceImpl implements BehaviorTypeService {
	
	@Autowired
	private BehaviorTypeMapper behaviorTypeMapper;
	

	

    /**
	 * 添加{考核类型}数据
	 * @param req {考核类型}对象
	 * @return 结果
	 */
	@Override
	public int add(BehaviorType req, Long operatorId) {
        log.info("addBehaviorType with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");
        return this.behaviorTypeMapper.insertSelective(req);
	}

	/**
	 * 更新{考核类型}数据
	 * @param req {考核类型}对象
	 * @return 结果
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int mod(BehaviorType req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
//		BehaviorType behaviorType = new BehaviorType();
//        BeanUtils.copyProperties(req, behaviorType);
//
        return this.behaviorTypeMapper.updateByPrimaryKeySelective(req);
	}
	/**
	 * 根据{考核类型}id删除数据
	 * @param req {考核类型}id
	 * @return
	 */
	@Override
	public int del(BehaviorType req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");

        BehaviorTypeExample exam = new BehaviorTypeExample();
        BehaviorTypeExample.Criteria cri = exam.createCriteria();
        cri.andIdEqualTo(req.getId());

        return this.behaviorTypeMapper.deleteByExample(exam);
         
	}
	/**
	 * 根据{考核类型}id查询数据信息
	 * @param req {考核类型}id
	 * @return
	  */
	@Override
	public ApiResult getDetail(BehaviorType req, Long operatorId) {
        log.info("query behaviorType details with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");
		BehaviorTypeExample exam = new BehaviorTypeExample();
        BehaviorTypeExample.Criteria cri = exam.createCriteria();
        cri.andIdEqualTo(req.getId());
        //查询数据列表
        List<BehaviorType> dataList = behaviorTypeMapper.selectByExample(exam);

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
	public ApiResult queryList(BehaviorTypeListQueryReq req, Long operatorId) {
        log.info("queryList with params={},operatorId={}", req, operatorId);
         
          

        
        log.info("query params={}", req);
		BehaviorTypeExample exam = new BehaviorTypeExample();
        BehaviorTypeExample.Criteria cri = exam.createCriteria();


 

        //查询数据列表
        List<BehaviorType> dataList = behaviorTypeMapper.selectByExample(exam);

		if(CollectionUtils.isEmpty(dataList)){
			return ApiResultUtils.SUCCESS();
		}

		return ApiResultUtils.SUCCESS(dataList.get(0), null);
	}
	

	
    
}
