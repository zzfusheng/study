package com.bjy.study.service.impl;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;

import com.bjy.study.common.ApiResult;
import com.bjy.study.common.ExcelExport;
import com.bjy.study.common.FileDownLoad;
import com.bjy.study.dao.*;
import com.bjy.study.dto.req.ExamStudentScoreListQueryReq;
import com.bjy.study.dto.rsp.StudentExamResp;
import com.bjy.study.dto.rsp.StudentScoreDto;
import com.bjy.study.model.*;
import com.bjy.study.service.ExamStudentScoreService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.base.Preconditions;

import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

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


    @Autowired
    private StudentInfoMapper studentInfoMapper;
    @Autowired
    private ClassesMapper classesMapper;
    @Autowired
    private GradeMapper gradeMapper;

    
    
    
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    

     private static final int maxRowNum = 1000;
    

    
    /**
	 * 添加{}数据
	 * @param req {}对象
	 * @return 结果
	 */
	@Override
    @Transactional(rollbackFor = Exception.class)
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
    @Transactional(rollbackFor = Exception.class)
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

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiResult exportList(ExamStudentScoreListQueryReq req, Long operatorId, HttpServletResponse response) throws IOException {
        log.info("exportList with params={},operatorId={}", req, operatorId);
        Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
        if(null==schoolId){
            return ApiResultUtils.ERROR(1003003, "用户学校为空",null);
        }
        if(null==req.getExamId()){
            return ApiResultUtils.ERROR(1003003, "考试为空",null);
        }
        if(StringUtils.isBlank(req.getExamName())){
            return ApiResultUtils.ERROR(1003003, "考试名称为空",null);
        }
        ExamSubjectExample examSubjectExample = new ExamSubjectExample();
        ExamSubjectExample.Criteria criteria= examSubjectExample.createCriteria();
        criteria.andExamIdEqualTo(req.getExamId());
        criteria.andIsDeleteEqualTo(0);
        List<ExamSubject> subjectList = examSubjectMapper.selectByExample(examSubjectExample);
        if(CollectionUtils.isEmpty(subjectList)){
            return ApiResultUtils.ERROR(1003003, "考试学科为空",null);
        }

        StudentInfoExample infoExample = new StudentInfoExample();
        StudentInfoExample.Criteria criteria1 = infoExample.createCriteria();
        criteria1.andSchoolIdEqualTo(schoolId);
        if(null!=req.getClassId()){
            criteria1.andClassIdEqualTo(req.getClassId());

        }
        if(null!=req.getGradeId()){

            criteria1.andGradeIdEqualTo(req.getGradeId());
        }
        criteria1.andIsDeleteEqualTo(0);
        List<StudentInfo> infoList= studentInfoMapper.selectByExample(infoExample);
        if(CollectionUtils.isEmpty(infoList)){
            return ApiResultUtils.ERROR(1003003, "学生为空",null);
        }

        Set<Long> classIds =    infoList.stream().map(it->it.getId()).collect(Collectors.toSet());
        List<Long> classIdList = new ArrayList<>(classIds);
        Set<Long> gradeIds = infoList.stream().map(it->it.getGradeId()).collect(Collectors.toSet());
        List<Long> gradeIdsList = new ArrayList<>(gradeIds);
        //班级信息
        ClassesExample example = new ClassesExample();
        ClassesExample.Criteria criteria3 = example.createCriteria();
        criteria3.andIdIn(classIdList);
        List<Classes> classes = classesMapper.selectByExample(example);
        Map<Long,String> classMap =  classes.stream().collect(Collectors.toMap(e->e.getId(),e->e.getClassName()));
        //年级信息
        GradeExample gradeExample = new GradeExample();
        GradeExample.Criteria criteriaGrade = gradeExample.createCriteria();
        criteriaGrade.andIdIn(gradeIdsList);
        List<Grade> grades = gradeMapper.selectByExample(gradeExample);

        Map<Long,String> gradeMap =  grades.stream().collect(Collectors.toMap(e->e.getId(),e->e.getGradeName()));

        //判断是否算分数。false为分数制
       boolean type = subjectList.stream().anyMatch(it->it.getScoreType()==1);
        File file = new File(("/tmp/" + UUID.randomUUID() + ".xlsx"));
        ExcelExport export = new ExcelExport(3000);
        Object[] data = new Object[6+subjectList.size()];
        Sheet sheet = export.createSheet("sheet0");
        data[0]="考试名称";
        data[1]="姓名";
        data[2]="学号";
        data[3]="年级";
        data[4]="班级";
        int i =1;
        for(ExamSubject subject:subjectList){
            data[4+i]=subject.getSubjectName();
            i=i+1;
        }
        if(!type){
            data[5+subjectList.size()]="总分";
        }
        export.setData(sheet,data);
        for(StudentInfo info:infoList){
            data[0]=req.getExamName();
            data[1]=info.getName();
            data[2]=info.getStudentNumber();
            data[3]=gradeMap.get(info.getGradeId());
            data[4]=classMap.get(info.getClassId());
            export.setData(sheet,data);
        }
        export.write(file);
        FileDownLoad fileDownLoad = new FileDownLoad(response);
        fileDownLoad.write(file,"成绩模版下载");
        response.flushBuffer();
        if (file.exists()) {
            file.delete();
        }

        return ApiResultUtils.SUCCESS();
    }

    @Override
    public ApiResult proc(MultipartFile file,Long examId, Long operatorId) {
        log.info("queryList with params={},operatorId={}", examId, operatorId);
        Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
        if(null==schoolId){
            return ApiResultUtils.ERROR(1003003, "用户学校为空",null);
        }
        if(null==examId){
            return ApiResultUtils.ERROR(1003003, "考试为空",null);
        }
        ExamSubjectExample examSubjectExample = new ExamSubjectExample();
        ExamSubjectExample.Criteria criteria= examSubjectExample.createCriteria();
        criteria.andExamIdEqualTo(examId);
        criteria.andIsDeleteEqualTo(0);
        List<ExamSubject> subjectList = examSubjectMapper.selectByExample(examSubjectExample);
        if(CollectionUtils.isEmpty(subjectList)){
            return ApiResultUtils.ERROR(1003003, "考试学科为空",null);
        }

        return null;
    }


}
