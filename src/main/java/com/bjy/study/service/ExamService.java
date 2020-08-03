package com.bjy.study.service;

import java.util.List;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.ExamAddReq;
import com.bjy.study.dto.req.ExamListQueryReq;
import com.bjy.study.model.Exam;
import com.bjy.study.model.ExamStudentScore;
import org.springframework.web.multipart.MultipartFile;


/**
 * {考试信息}业务服务接口
 * @author zq
 *
 */
public interface ExamService {
	/**
	 * 添加{考试信息}数据
	 * @param req {考试信息}对象
	 * @return 结果
	 */
	ApiResult add(ExamAddReq req, Long operatorId);
	/**
	 * 更新{考试信息}数据
	 * @param req {考试信息}对象
	 * @return 结果
	 */
	ApiResult mod(ExamAddReq req, Long operatorId);
	/**
	 * 根据{考试信息}id删除数据
	 * @param req {考试信息}id
	 * @return
	 */
	ApiResult del(Exam req, Long operatorId);
	/**
	 * 根据{考试信息}id查询数据信息
	 * @param req {考试信息}id
	 * @return
	 */
	ApiResult getDetail(Exam req, Long operatorId);
	/**
	 * 根据条件查询数据
	 * @return
	 */
	ApiResult queryList(ExamListQueryReq req, Long operatorId);


	ApiResult searchList(ExamListQueryReq req, Long id);

	ApiResult searchByNameList(ExamListQueryReq req);

    ApiResult searchExamByNameList(ExamStudentScore req);
}
