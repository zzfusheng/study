package com.bjy.study.service;

import java.io.IOException;
import java.util.List;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.ExamMoblieListReq;
import com.bjy.study.dto.req.ExamStudentScoreListQueryReq;
import com.bjy.study.dto.req.SendExamMessageReq;
import com.bjy.study.model.ExamStudentScore;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;


/**
 * {}业务服务接口
 * @author zm
 *
 */
public interface ExamStudentScoreService {
	/**
	 * 添加{}数据
	 * @param req {}对象
	 * @return 结果
	 */
	int add(ExamStudentScore req, Long operatorId);
	/**
	 * 更新{}数据
	 * @param req {}对象
	 * @return 结果
	 */
	int mod(ExamStudentScore req, Long operatorId);
	/**
	 * 根据{}id删除数据
	 * @param req {}id
	 * @return
	 */
	int del(ExamStudentScore req, Long operatorId);
	/**
	 * 根据{}id查询数据信息
	 * @param req {}id
	 * @return
	 */
	ApiResult getDetail(ExamStudentScore req, Long operatorId);
	/**
	 * 根据条件查询数据
	 * @return
	 */
	ApiResult queryList(ExamStudentScoreListQueryReq req, Long operatorId);

	ApiResult exportList(ExamStudentScoreListQueryReq params, Long id, HttpServletResponse response) throws IOException;

	ApiResult proc(MultipartFile file, String examId,Long operatorId);

    ApiResult sendExamMessage(List<SendExamMessageReq> req, Long operatorId);

	ApiResult procAll(MultipartFile file, String examId, Long operatorId);

	ApiResult messageList(ExamStudentScoreListQueryReq req, Long id);

    ApiResult queryanalyseList(ExamStudentScoreListQueryReq req, Long id);

	ApiResult queryExamMobileList(ExamMoblieListReq req, Long id);

    ApiResult historyExamMobileList(ExamMoblieListReq req, Long id);
}
