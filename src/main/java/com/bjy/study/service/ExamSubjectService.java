package com.bjy.study.service;

import java.util.List;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.ExamSubjectListQueryReq;
import com.bjy.study.model.ExamSubject;


/**
 * {考试科目表}业务服务接口
 * @author zm
 *
 */
public interface ExamSubjectService {
	/**
	 * 添加{考试科目表}数据
	 * @param req {考试科目表}对象
	 * @return 结果
	 */
	int add(ExamSubject req, Long operatorId);
	/**
	 * 更新{考试科目表}数据
	 * @param req {考试科目表}对象
	 * @return 结果
	 */
	int mod(ExamSubject req, Long operatorId);
	/**
	 * 根据{考试科目表}id删除数据
	 * @param req {考试科目表}id
	 * @return
	 */
	int del(ExamSubject req, Long operatorId);
	/**
	 * 根据{考试科目表}id查询数据信息
	 * @param req {考试科目表}id
	 * @return
	 */
	ApiResult getDetail(ExamSubject req, Long operatorId);
	/**
	 * 根据条件查询数据
	 * @return
	 */
	ApiResult queryList(ExamSubjectListQueryReq req, Long operatorId);
}
