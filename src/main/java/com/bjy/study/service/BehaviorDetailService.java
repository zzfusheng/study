package com.bjy.study.service;

import com.bjy.study.common.ApiResult;
import com.bjy.study.model.BehaviorDetail;
import com.bjy.study.model.BehaviorDetailListQueryReq;

import java.util.List;


/**
 * {考核明细}业务服务接口
 * @author zm
 *
 */
public interface BehaviorDetailService {
	/**
	 * 添加{考核明细}
	 * @param req {考核明细}对象
	 * @return 结果
	 */
	int add(BehaviorDetail req, Long operatorId);
	/**
	 * 更新{考核明细}数据
	 * @param req {考核明细}对象
	 * @return 结果
	 */
	int mod(BehaviorDetail req, Long operatorId);
	/**
	 * 根据{考核明细}id删除数据
	 * @param req {考核明细}id
	 * @return
	 */
	int del(BehaviorDetail req, Long operatorId);
	/**
	 * 根据{考核明细}id查询数据信息
	 * @param req {考核明细}id
	 * @return
	 */
	ApiResult getDetail(BehaviorDetail req, Long operatorId);
	/**
	 * 根据条件查询数据
	 * @return
	 */
	ApiResult queryList(BehaviorDetailListQueryReq req, Long operatorId);
}
