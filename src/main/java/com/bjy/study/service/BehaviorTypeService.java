package com.bjy.study.service;

import java.util.List;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.BehaviorTypeListQueryReq;
import com.bjy.study.model.BehaviorType;


/**
 * {考核类型}业务服务接口
 * @author zm
 *
 */
public interface BehaviorTypeService {
	/**
	 * 添加{考核类型}数据
	 * @param req {考核类型}对象
	 * @return 结果
	 */
	int add(BehaviorType req, Long operatorId);
	/**
	 * 更新{考核类型}数据
	 * @param req {考核类型}对象
	 * @return 结果
	 */
	int mod(BehaviorType req, Long operatorId);
	/**
	 * 根据{考核类型}id删除数据
	 * @param req {考核类型}id
	 * @return
	 */
	ApiResult del(BehaviorType req, Long operatorId);
	/**
	 * 根据{考核类型}id查询数据信息
	 * @param req {考核类型}id
	 * @return
	 */
	ApiResult getDetail(BehaviorType req, Long operatorId);
	/**
	 * 根据条件查询数据
	 * @return
	 */
	ApiResult queryList(BehaviorTypeListQueryReq req, Long operatorId);

}
