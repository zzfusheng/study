package com.bjy.study.service.impl;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.annotation.Resource;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dao.ExamStudentScoreMapper;
import com.bjy.study.dao.ExamSubjectMapper;
import com.bjy.study.dto.req.ExamStudentScoreListQueryReq;
import com.bjy.study.dto.rsp.StudentExamResp;
import com.bjy.study.dto.rsp.StudentScoreDto;
import com.bjy.study.model.ExamStudentScore;
import com.bjy.study.model.ExamStudentScoreExample;
import com.bjy.study.model.ExamSubject;
import com.bjy.study.model.ExamSubjectExample;
import com.bjy.study.service.ExamStudentScoreService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.base.Preconditions;

import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

/**
 * 服务实现类
 * @author zq
 *
 */
@Slf4j
@Service
public class ExamStudentScoreServiceImpl implements ExamStudentScoreService {
	
	@Autowired
	private ExamStudentScoreMapper examStudentScoreMapper;

    @Autowired
    private ExamSubjectMapper examSubjectMapper;
	
    
    
    
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    

     private static final int maxRowNum = 1000;
    

    
    /**
	 * 添加{}数据
	 * @param req {}对象
	 * @return 结果
	 */
	@Override
	public int add(ExamStudentScore req, Long operatorId) {
        log.info("addExamStudentScore with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");
		ExamStudentScore examStudentScore = new ExamStudentScore();
        BeanUtils.copyProperties(req, examStudentScore);
        return this.examStudentScoreMapper.insertSelective(examStudentScore);
	}

	/**
	 * 更新{}数据
	 * @param req {}对象
	 * @return 结果
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int mod(ExamStudentScore req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
		ExamStudentScore examStudentScore = new ExamStudentScore();
        BeanUtils.copyProperties(req, examStudentScore);
        
        return this.examStudentScoreMapper.updateByPrimaryKeySelective(examStudentScore);
	}
	/**
	 * 根据{}id删除数据
	 * @param req {}id
	 * @return
	 */
	@Override
	public int del(ExamStudentScore req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
		ExamStudentScore examStudentScore = new ExamStudentScore();
        BeanUtils.copyProperties(req, examStudentScore);
        ExamStudentScoreExample exam = new ExamStudentScoreExample();
        ExamStudentScoreExample.Criteria cri = exam.createCriteria();
        cri.andIdEqualTo(req.getId());
        
        
        return this.examStudentScoreMapper.deleteByExample(exam);
         
	}
	/**
	 * 根据{}id查询数据信息
	 * @param req {}id
	 * @return
	  */
	@Override
	public ApiResult getDetail(ExamStudentScore req, Long operatorId) {
        log.info("query examStudentScore details with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");
		ExamStudentScoreExample exam = new ExamStudentScoreExample();
        ExamStudentScoreExample.Criteria cri = exam.createCriteria();
        cri.andIdEqualTo(req.getId());
        //查询数据列表
        List<ExamStudentScore> dataList = examStudentScoreMapper.selectByExample(exam);
         
        if(dataList!=null && dataList.size()>0){
        	ExamStudentScore examStudentScore=dataList.get(0);
        	
        		 
        }
        
        return ApiResultUtils.SUCCESS();
	}
	/**
	 * 根据条件查询数据
	 * @return
	  */
	@Override
	public ApiResult queryList(ExamStudentScoreListQueryReq req, Long operatorId) {
        log.info("queryList with params={},operatorId={}", req, operatorId);
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		if(null==schoolId){
			return ApiResultUtils.ERROR(1003003, "用户学校为空",null);
		}
		if(null==req.getExamId()){
			return ApiResultUtils.ERROR(1003003, "考试为空",null);
		}
        StudentScoreDto dto = new StudentScoreDto();
        boolean  type=false;
		List<String> headList = new ArrayList<>();
        List<Long> subjectIds=  new ArrayList<>();
		headList.add("序号");
        headList.add("考试名称");
        headList.add("姓名");
        headList.add("学号");
        headList.add("班级");
		req.setSchoolId(schoolId);
        ExamSubjectExample examSubjectExample = new ExamSubjectExample();
        ExamSubjectExample.Criteria criteria= examSubjectExample.createCriteria();
        criteria.andExamIdEqualTo(req.getExamId());
        criteria.andIsDeleteEqualTo(0);
       List<ExamSubject> subjectList = examSubjectMapper.selectByExample(examSubjectExample);
       if(!CollectionUtils.isEmpty(subjectList)){
           //判断是否算分数。false为分数制
           type = subjectList.stream().anyMatch(it->it.getScoreType()==1);
           List<String> subjectNames = subjectList.stream().map(it->it.getSubjectName()).collect(Collectors.toList());
           subjectIds =  subjectList.stream().map(it->it.getSubjectId()).collect(Collectors.toList());
           for(String name:subjectNames){
               headList.add(name);
           }
           if(!type){
               headList.add("总分");
           }
       }
       dto.setHeadList(headList);

		ExamStudentScoreExample exam = new ExamStudentScoreExample();
        ExamStudentScoreExample.Criteria cri = exam.createCriteria();


		cri.andSchoolIdEqualTo(req.getSchoolId());
		cri.andExamIdEqualTo(req.getExamId());
		if(null!=req.getClassId()){
			cri.andClassIdEqualTo(req.getClassId());
		}
		if(null!=req.getGradeId()){
			cri.andGradeIdEqualTo(req.getGradeId());
		}

		cri.andIsDeleteEqualTo(0);
        //查询数据列表
        List<ExamStudentScore> dataList = examStudentScoreMapper.selectByExample(exam);
        List<StudentExamResp> respList =new ArrayList<>();
        if(!CollectionUtils.isEmpty(dataList)){
            Map<Long,List<ExamStudentScore>> scoreMap= dataList.stream().collect(Collectors.groupingBy(ExamStudentScore::getStudentId));
            for(Iterator ite = scoreMap.entrySet().iterator(); ite.hasNext();){
                Map.Entry entry = (Map.Entry) ite.next();
                List<ExamStudentScore> scoreList= (List<ExamStudentScore>) entry.getValue();
                Map<Long,String> studentScoreMap = scoreList.stream().collect(Collectors.toMap(ExamStudentScore::getSubjectId,ExamStudentScore::getStudentScore));
                ExamStudentScore score = scoreList.get(0);
                StudentExamResp resp = new StudentExamResp();
                resp.setClassId(score.getClassId());
                resp.setClassName(score.getClassName());
                resp.setStudentName(score.getStudentName());
                resp.setStudentNumber(score.getStudentNumber());
                resp.setExamId(score.getExamId());
                resp.setExamname(score.getExamName());
                List<String> scoreList1 = new ArrayList<>();
                for(Long subjectId:subjectIds){

                  String point=  studentScoreMap.get(subjectId);
                  scoreList1.add(point);
                }
                if(!type){
                    BigDecimal sum = scoreList1.stream().map(x -> new BigDecimal(x)).reduce(BigDecimal.ZERO,BigDecimal::add);
                    scoreList1.add(String.valueOf(sum));
                }
                resp.setScore(scoreList1);
                respList.add(resp);
            }
		}
        dto.setExamRespList(respList);



        return ApiResultUtils.SUCCESS(dto,null);
	}
	

}
