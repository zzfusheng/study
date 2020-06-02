package com.bjy.study.service.impl;

import java.util.ArrayList;
import java.util.List;


import com.bjy.study.common.ApiResult;
import com.bjy.study.dao.BehaviorDetailMapper;
import com.bjy.study.dao.BehaviorTypeMapper;
import com.bjy.study.dto.req.BehaviorTypeListQueryReq;
import com.bjy.study.model.BehaviorDetailExample;
import com.bjy.study.model.BehaviorType;
import com.bjy.study.model.BehaviorTypeExample;
import com.bjy.study.service.BehaviorTypeService;
import com.bjy.study.util.ApiResultUtils;
import com.google.common.base.Preconditions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.util.CollectionUtils;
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


	@Autowired
	private BehaviorDetailMapper behaviorDetailMapper;



	/**
	 * 添加{考核类型}数据
	 * @param req {考核类型}对象
	 * @return 结果
	 */
	@Override
	public int add(BehaviorType req, Long operatorId) {
        log.info("addBehaviorType with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");
        req.setCreationBy(operatorId);
        req.setUpdateBy(operatorId);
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
		req.setUpdateBy(operatorId);
        return this.behaviorTypeMapper.updateByPrimaryKeySelective(req);
	}
	/**
	 * 根据{考核类型}id删除数据
	 * @param req {考核类型}id
	 * @return
	 */
	@Override
	public ApiResult del(BehaviorType req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
		BehaviorDetailExample example = new BehaviorDetailExample();
		BehaviorDetailExample.Criteria criteria = example.createCriteria();
		criteria.andTypeIdEqualTo(req.getId());
		criteria.andIsDeleteEqualTo(0);

		if(!CollectionUtils.isEmpty(behaviorDetailMapper.selectByExample(example))){
			return ApiResultUtils.ERROR(1003003,"该操行设置下还有使用的考核项",null);
		}

        BehaviorType exam = new BehaviorType();
      exam.setId(req.getId());
      exam.setIsDelete(1);
		behaviorTypeMapper.updateByPrimaryKeySelective(exam);
		return ApiResultUtils.SUCCESS();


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
		cri.andSchoolIdEqualTo(req.getSchoolId());
		cri.andIsDeleteEqualTo(0);

 

        //查询数据列表
        List<BehaviorType> dataList = behaviorTypeMapper.selectByExample(exam);

		if(CollectionUtils.isEmpty(dataList)){
			return ApiResultUtils.SUCCESS();
		}

		return ApiResultUtils.SUCCESS(dataList.get(0), null);
	}
	

	
    
}
