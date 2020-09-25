package com.bjy.study.service.impl;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Resource;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dao.ExamMapper;
import com.bjy.study.dao.ExamStudentScoreMapper;
import com.bjy.study.dao.ExamSubjectMapper;
import com.bjy.study.dto.req.ExamAddReq;
import com.bjy.study.dto.req.ExamListQueryReq;
import com.bjy.study.dto.rsp.IdAndNameDto;
import com.bjy.study.dto.rsp.StudentScoreDto;
import com.bjy.study.model.*;
import com.bjy.study.service.ExamService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;
import org.apache.commons.lang3.StringUtils;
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
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;

/**
 * 服务实现类
 * @author zq
 *
 */
@Slf4j
@Service
public class ExamServiceImpl implements ExamService {
	
	@Autowired
	private ExamMapper examMapper;
	@Autowired
	private ExamSubjectMapper examSubjectMapper;
	@Autowired
	private ExamStudentScoreMapper examStudentScoreMapper;
	

    
    /**
	 * 添加{考试信息}数据
	 * @param req {考试信息}对象
	 * @return 结果
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public ApiResult add(ExamAddReq req, Long operatorId) {
        log.info("addExam with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");
        Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
        if(null==schoolId){
            return ApiResultUtils.ERROR(1003003, "学校为空",null);
        }
        if(StringUtils.isBlank(req.getExamYear())||StringUtils.isBlank(req.getTerm())){
			return ApiResultUtils.ERROR(1002001, "年份或者学期不能为空",null);

		}
        if(CollectionUtils.isEmpty(req.getSubjectList())){
			return ApiResultUtils.ERROR(1002001, "考试科目不能为空",null);
		}
        req.setSchoolId(schoolId);
        Exam exam = new Exam();
        exam.setSchoolId(req.getSchoolId());
        exam.setExamName(req.getExamName());
        exam.setStartTime(req.getStartTime());
        exam.setEndTime(req.getEndTime());
        exam.setUpdateBy(operatorId);

        exam.setCreationBy(operatorId);
        exam.setExamYear(req.getExamYear());
        exam.setTerm(req.getTerm());
        exam.setExamSubject(req.getExamSubject());
		examMapper.insertSelective(exam);


		for(ExamSubject subject :req.getSubjectList()){
			subject.setExamId(exam.getId());
			subject.setCreationBy(operatorId);
			subject.setUpdateBy(operatorId);
		}
		examSubjectMapper.insertAll(req.getSubjectList());

        return ApiResultUtils.SUCCESS();
	}

	/**
	 * 更新{考试信息}数据
	 * @param req {考试信息}对象
	 * @return 结果
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public ApiResult mod(ExamAddReq req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
		if(CollectionUtils.isEmpty(req.getSubjectList())){
			return ApiResultUtils.ERROR(1002001, "考试科目不能为空",null);
		}
		if(null==req.getId()){
			return ApiResultUtils.ERROR(1002001, "考试主键不能为空",null);
		}
        ExamStudentScoreExample examStudentScoreExample = new ExamStudentScoreExample();
        ExamStudentScoreExample.Criteria criteria =examStudentScoreExample.createCriteria();
        criteria.andExamIdEqualTo(req.getId()) ;
        criteria.andIsDeleteEqualTo(0);
        if(!CollectionUtils.isEmpty(examStudentScoreMapper.selectByExample(examStudentScoreExample))){
            return ApiResultUtils.ERROR(1002001, "该考试已有学生成绩录入，无法修改",null);
        }
		Exam exam = new Exam();
		exam.setId(req.getId());
		exam.setSchoolId(req.getSchoolId());
		exam.setExamName(req.getExamName());
		exam.setStartTime(req.getStartTime());
		exam.setEndTime(req.getEndTime());
		exam.setUpdateBy(operatorId);
		exam.setExamYear(req.getExamYear());
		exam.setTerm(req.getTerm());
		exam.setExamSubject(req.getExamSubject());
		examMapper.updateByPrimaryKeySelective(exam);

		ExamSubjectExample examSubjectExample = new ExamSubjectExample();
		ExamSubjectExample.Criteria criteria1 = examSubjectExample.createCriteria();
		criteria1.andExamIdEqualTo(req.getId());
		ExamSubject examSubject = new ExamSubject();
		examSubject.setIsDelete(1);
		examSubject.setUpdateBy(operatorId);
		examSubjectMapper.updateByExampleSelective(examSubject,examSubjectExample);
		if(!CollectionUtils.isEmpty(req.getSubjectList())){

            for(ExamSubject subject :req.getSubjectList()){
            	subject.setCreationBy(operatorId);
                subject.setUpdateBy(operatorId);

            }
			examSubjectMapper.insertAll(req.getSubjectList());
        }

        
        return ApiResultUtils.SUCCESS();
	}
	/**
	 * 根据{考试信息}id删除数据
	 * @param req{考试信息}id
	 * @return
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public ApiResult del(Exam req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
		if(null==req.getId()){
			return ApiResultUtils.ERROR(1002001, "考试主键不能为空",null);
		}
		ExamStudentScoreExample examStudentScoreExample = new ExamStudentScoreExample();
		ExamStudentScoreExample.Criteria criteria =examStudentScoreExample.createCriteria();
		criteria.andExamIdEqualTo(req.getId()) ;
		criteria.andIsDeleteEqualTo(0);
		if(!CollectionUtils.isEmpty(examStudentScoreMapper.selectByExample(examStudentScoreExample))){
			return ApiResultUtils.ERROR(1002001, "该考试已有学生成绩录入，无法删除",null);
		}

        Exam examExample = new Exam();
		examExample.setId(req.getId());
		examExample.setIsDelete(1);
		examExample.setUpdateBy(operatorId);
		examMapper.updateByPrimaryKeySelective(examExample);

		ExamSubject subject = new ExamSubject();
		subject.setIsDelete(1);
		subject.setUpdateBy(operatorId);
		ExamSubjectExample examSubjectExample = new ExamSubjectExample();
		ExamSubjectExample.Criteria criteria1 = examSubjectExample.createCriteria();
		criteria1.andExamIdEqualTo(req.getId());
		examSubjectMapper.updateByExampleSelective(subject,examSubjectExample);

		return ApiResultUtils.SUCCESS();
         
	}
	/**
	 * 根据{考试信息}id查询数据信息
	 * @param req {考试信息}id
	 * @return
	  */
	@Override
	public ApiResult getDetail(Exam req, Long operatorId) {
        Preconditions.checkArgument(null != req, "请求参数不能为空");
		ExamExample exam = new ExamExample();
        ExamExample.Criteria cri = exam.createCriteria();
        cri.andIdEqualTo(req.getId());
        //查询数据列表
        List<Exam> dataList = examMapper.selectByExample(exam);

		if(CollectionUtils.isEmpty(dataList)){
			return ApiResultUtils.SUCCESS();
		}

		ExamSubjectExample examSubjectExample = new ExamSubjectExample();
		ExamSubjectExample.Criteria criteria = examSubjectExample.createCriteria();
		criteria.andExamIdEqualTo(req.getId());
		criteria.andIsDeleteEqualTo(0);
		List<ExamSubject> subjectList = examSubjectMapper.selectByExample(examSubjectExample);
		Exam exam1 =dataList.get(0);

		ExamAddReq examAddReq = new ExamAddReq();
		examAddReq.setSchoolId(exam1.getSchoolId());
		examAddReq.setId(exam1.getId());
		examAddReq.setStartTime(exam1.getStartTime());
		examAddReq.setEndTime(exam1.getEndTime());
		examAddReq.setExamName(exam1.getExamName());
		examAddReq.setExamSubject(exam1.getExamSubject());
        examAddReq.setTerm(exam1.getTerm());
        examAddReq.setExamYear(exam1.getExamYear());
		examAddReq.setSubjectList(subjectList);
		return ApiResultUtils.SUCCESS(examAddReq, null);
	}
	/**
	 * 根据条件查询数据
	 * @return
	  */
	@Override
	public ApiResult queryList(ExamListQueryReq req, Long operatorId) {
        log.info("queryList with params={},operatorId={}", req, operatorId);

		if(StringUtils.isBlank(req.getExamYear())||StringUtils.isBlank(req.getTerm())){
			return ApiResultUtils.ERROR(1002001, "年份或者学期不能为空",null);

		}
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		if(null==schoolId){
			return ApiResultUtils.ERROR(1003003, "用户学校为空",null);
		}
		req.setSchoolId(schoolId);

		ExamExample exam = new ExamExample();
        ExamExample.Criteria cri = exam.createCriteria();

        if(req.getExamName()!=null && !"".equals(req.getExamName())){
             cri.andExamNameLike("%"+req.getExamName()+"%");
        }
        if(null!=req.getExamId()){
        	cri.andIdEqualTo(req.getExamId());
		}
        cri.andExamYearEqualTo(req.getExamYear());
        cri.andTermEqualTo(req.getTerm());
        cri.andSchoolIdEqualTo(req.getSchoolId());
        cri.andIsDeleteEqualTo(0);
        exam.setOrderByClause("creation_date desc");

        //查询数据列表
        List<Exam> dataList = examMapper.selectByExample(exam);


		return ApiResultUtils.SUCCESS(dataList, null);
	}

	@Override
	public ApiResult searchList(ExamListQueryReq req, Long id) {
		if(StringUtils.isBlank(req.getExamYear())||StringUtils.isBlank(req.getTerm())){
			return ApiResultUtils.ERROR(1002001, "年份或者学期不能为空",null);

		}

		ExamExample exam = new ExamExample();
		ExamExample.Criteria cri = exam.createCriteria();

		if(req.getExamName()!=null && !"".equals(req.getExamName())){
			cri.andExamNameLike("%"+req.getExamName()+"%");
		}
		cri.andExamYearEqualTo(req.getExamYear());
		cri.andTermEqualTo(req.getTerm());
		cri.andSchoolIdEqualTo(req.getSchoolId());
		cri.andIsDeleteEqualTo(0);

		//查询数据列表
		List<Exam> dataList = examMapper.selectByExample(exam);
		List<IdAndNameDto> nameDtos = new ArrayList<>();
		if(!CollectionUtils.isEmpty(dataList)){
		    for(Exam exam1 : dataList){
                IdAndNameDto dto = new IdAndNameDto();
                dto.setId(exam1.getId());
                dto.setName(exam1.getExamName());
                nameDtos.add(dto);
            }


        }

		return ApiResultUtils.SUCCESS(nameDtos, null);

	}

	@Override
	public ApiResult searchByNameList(ExamListQueryReq req) {
		if(StringUtils.isBlank(req.getExamName())){
			return ApiResultUtils.ERROR(1002001, "考试名称不能为空",null);
		}
		Long schoolId=LoginUtils.getParentCurrentUser().getCurrentStudent().getSchoolId();
		ExamExample exam = new ExamExample();
		ExamExample.Criteria cri = exam.createCriteria();

		if(req.getExamName()!=null && !"".equals(req.getExamName())){
			cri.andExamNameLike("%"+req.getExamName()+"%");
		}
		cri.andIsDeleteEqualTo(0);
		cri.andSchoolIdEqualTo(schoolId);
		List<Exam> examList = examMapper.selectByExample(exam);
		return ApiResultUtils.SUCCESS(examList,null);
	}

	@Override
	public ApiResult searchExamByNameList(ExamStudentScore req) {
		if(StringUtils.isBlank(req.getExamName())){
			return ApiResultUtils.ERROR(1002001, "考试名称不能为空",null);
		}
		Long schoolId=LoginUtils.getParentCurrentUser().getCurrentStudent().getSchoolId();
		Long studentId = LoginUtils.getParentCurrentUser().getCurrentStudent().getId();
		req.setSchoolId(schoolId);
		req.setStudentId(studentId);
		List<Exam> examList = examStudentScoreMapper.selectByExamName(req);
		return ApiResultUtils.SUCCESS(examList,null);
	}


}
