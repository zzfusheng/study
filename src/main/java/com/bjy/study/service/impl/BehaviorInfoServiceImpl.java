package com.bjy.study.service.impl;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Resource;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dao.BehaviorInfoMapper;
import com.bjy.study.model.BehaviorInfo;
import com.bjy.study.model.BehaviorInfoExample;
import com.bjy.study.model.BehaviorInfoListQueryReq;
import com.bjy.study.service.BehaviorInfoService;
import com.bjy.study.util.ApiResultUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.util.CollectionUtils;
import com.google.common.base.Preconditions;

import lombok.extern.slf4j.Slf4j;

/**
 * 服务实现类
 * @author zm
 *
 */
@Slf4j
@Service
public class BehaviorInfoServiceImpl implements BehaviorInfoService {
	
	@Autowired
	private BehaviorInfoMapper behaviorInfoMapper;
	

	
    
    
    

    
    /**
	 * 添加{操行记录表}数据
	 * @param req {操行记录表}对象
	 * @return 结果
	 */
	@Override
	public int add(BehaviorInfo req, Long operatorId) {
        log.info("addBehaviorInfo with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");

        return this.behaviorInfoMapper.insertSelective(req);
	}

	/**
	 * 更新{操行记录表}数据
	 * @param req {操行记录表}对象
	 * @return 结果
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int mod(BehaviorInfo req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
        return this.behaviorInfoMapper.updateByPrimaryKeySelective(req);
	}
	/**
	 * 根据{操行记录表}id删除数据
	 * @param req {操行记录表}id
	 * @return
	 */
	@Override
	public int del(BehaviorInfo req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
        BehaviorInfoExample exam = new BehaviorInfoExample();
        BehaviorInfoExample.Criteria cri = exam.createCriteria();
        cri.andIdEqualTo(req.getId());
        return this.behaviorInfoMapper.deleteByExample(exam);
         
	}
	/**
	 * 根据{操行记录表}id查询数据信息
	 * @param req {操行记录表}id
	 * @return
	  */
	@Override
	public ApiResult getDetail(BehaviorInfo req, Long operatorId) {
        log.info("query behaviorInfo details with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");
		BehaviorInfoExample exam = new BehaviorInfoExample();
        BehaviorInfoExample.Criteria cri = exam.createCriteria();
        cri.andIdEqualTo(req.getId());
        //查询数据列表
        List<BehaviorInfo> dataList = behaviorInfoMapper.selectByExample(exam);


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
	public ApiResult queryList(BehaviorInfoListQueryReq req, Long operatorId) {
        log.info("queryList with params={},operatorId={}", req, operatorId);
         
          
		BehaviorInfoExample exam = new BehaviorInfoExample();
        BehaviorInfoExample.Criteria cri = exam.createCriteria();




        //查询数据列表
        List<BehaviorInfo> dataList = behaviorInfoMapper.selectByExample(exam);
		if(CollectionUtils.isEmpty(dataList)){
			return ApiResultUtils.SUCCESS();
		}

		return ApiResultUtils.SUCCESS(dataList.get(0), null);
	}
	

	
    
}
