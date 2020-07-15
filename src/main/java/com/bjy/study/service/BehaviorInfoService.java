package com.bjy.study.service;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.BehaviorInfoDto;
import com.bjy.study.model.BehaviorInfo;
import com.bjy.study.model.BehaviorInfoListQueryReq;


/**
 * {操行记录表}业务服务接口
 * @author zq
 *
 */
public interface BehaviorInfoService {
	/**
	 * 添加{操行记录表}数据
	 * @param req {操行记录表}对象
	 * @return 结果
	 */
	ApiResult add(BehaviorInfoDto req, Long operatorId);
	/**
	 * 更新{操行记录表}数据
	 * @param req {操行记录表}对象
	 * @return 结果
	 */
	int mod(BehaviorInfo req, Long operatorId);
	/**
	 * 根据{操行记录表}id删除数据
	 * @param req {操行记录表}id
	 * @return
	 */
	int del(BehaviorInfo req, Long operatorId);
	/**
	 * 根据{操行记录表}id查询数据信息
	 * @param req {操行记录表}id
	 * @return
	 */
	ApiResult getDetail(BehaviorInfo req, Long operatorId);
	/**
	 * 根据条件查询数据
	 * @return
	 */
	ApiResult queryList(BehaviorInfoListQueryReq req, Long operatorId);

	ApiResult behaviorInfolist(BehaviorInfoListQueryReq req, Long id);
}
