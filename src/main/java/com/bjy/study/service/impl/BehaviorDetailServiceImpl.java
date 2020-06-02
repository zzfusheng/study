package com.bjy.study.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.Resource;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dao.BehaviorDetailMapper;
import com.bjy.study.model.BehaviorDetail;
import com.bjy.study.model.BehaviorDetailExample;
import com.bjy.study.model.BehaviorDetailListQueryReq;
import com.bjy.study.service.BehaviorDetailService;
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
public class BehaviorDetailServiceImpl implements BehaviorDetailService {
	
	@Autowired
	private BehaviorDetailMapper behaviorDetailMapper;
	

	
    
    
    

    

    
    /**
	 * 添加{考核明细}数据
	 * @param req {考核明细}对象
	 * @return 结果
	 */
	@Override
	public int add(BehaviorDetail req, Long operatorId) {
        log.info("addBehaviorDetail with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");
        req.setCreationBy(operatorId);
        req.setUpdateBy(operatorId);
        return this.behaviorDetailMapper.insertSelective(req);
	}

	/**
	 * 更新{考核明细}数据
	 * @param req {考核明细}对象
	 * @return 结果
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int mod(BehaviorDetail req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
//		BehaviorDetail behaviorDetail = new BehaviorDetail();
//        BeanUtils.copyProperties(req, behaviorDetail);
		req.setUpdateBy(operatorId);
        return this.behaviorDetailMapper.updateByPrimaryKeySelective(req);
	}
	/**
	 * 根据{考核明细}id删除数据
	 * @param req {考核明细}id
	 * @return
	 */
	@Override
	public int del(BehaviorDetail req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
        BehaviorDetail exam = new BehaviorDetail();
        exam.setUpdateBy(operatorId);
        exam.setIsDelete(1);
        exam.setId(req.getId());
        return this.behaviorDetailMapper.updateByPrimaryKeySelective(exam);
         
	}
	/**
	 * 根据{考核明细}id查询数据信息
	 * @param req {考核明细}id
	 * @return
	  */
	@Override
	public ApiResult getDetail(BehaviorDetail req, Long operatorId) {
        log.info("query behaviorDetail details with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");
		BehaviorDetailExample exam = new BehaviorDetailExample();
        BehaviorDetailExample.Criteria cri = exam.createCriteria();
        cri.andIdEqualTo(req.getId());
        //查询数据列表
        List<BehaviorDetail> dataList = behaviorDetailMapper.selectByExample(exam);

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
	public ApiResult queryList(BehaviorDetailListQueryReq req, Long operatorId) {
		log.info("queryList with params={},operatorId={}", req, operatorId);


		BehaviorDetailExample exam = new BehaviorDetailExample();
		BehaviorDetailExample.Criteria cri = exam.createCriteria();
		cri.andTypeIdEqualTo(req.getTypeId());
		cri.andIsDeleteEqualTo(0);

		List<BehaviorDetail> dataList = behaviorDetailMapper.selectByExample(exam);

		if (CollectionUtils.isEmpty(dataList)) {
			return ApiResultUtils.SUCCESS();
		}

		return ApiResultUtils.SUCCESS(dataList.get(0), null);

	}
}
