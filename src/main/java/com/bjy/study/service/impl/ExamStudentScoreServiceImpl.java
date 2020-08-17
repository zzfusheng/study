package com.bjy.study.service.impl;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;

import com.bjy.study.common.*;
import com.bjy.study.dao.*;
import com.bjy.study.dto.req.*;
import com.bjy.study.dto.rsp.*;
import com.bjy.study.model.*;
import com.bjy.study.service.ExamStudentScoreService;
import com.bjy.study.service.MessageService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;
import org.apache.commons.collections.ComparatorUtils;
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
    @Autowired
    private MessageService messageService;
    @Autowired
    private ExamMapper examMapper;


    
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    

     private static final int maxRowNum = 5000;
    

    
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
        if(CollectionUtils.isEmpty(req.getClassList())){
            return ApiResultUtils.ERROR(1003003, "无权限查看",null);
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
		if(StringUtils.isNotBlank(req.getStudentQuery())){
		    cri.andStudentNameLike("%"+req.getStudentQuery()+"%");

        }
		if(!CollectionUtils.isEmpty(req.getClassList())){
		    cri.andClassIdIn(req.getClassList());
        }
		if(null!=req.getStartTime()){
            cri.andCreationDateGreaterThanOrEqualTo(req.getStartTime());
        }
		if(null!=req.getEndTime()){
            cri.andCreationDateLessThanOrEqualTo(req.getEndTime());

        }
		if(null!=req.getStudentId()){
		    cri.andStudentIdEqualTo(req.getStudentId());
        }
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
              Classes classes=  classesMapper.selectByPrimaryKey(score.getClassId());
              if(classes!=null){
                  resp.setClassName(classes.getClassName());
              }

                resp.setGradeId(score.getGradeId());
                resp.setGradeName(score.getGradeName());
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
                        resp.setTotalScore(String.valueOf(sum));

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

        Set<Long> classIds =    infoList.stream().map(it->it.getClassId()).collect(Collectors.toSet());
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
        Object[] data1 = new Object[6];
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
        export.setData(sheet,data);
        for(StudentInfo info:infoList){
            data1[0]=req.getExamName();
            data1[1]=info.getName();
            data1[2]=info.getStudentNumber();
            data1[3]=gradeMap.get(info.getGradeId());
            data1[4]=classMap.get(info.getClassId());
            export.setData(sheet,data1);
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
    /**
     * 利用正则表达式判断字符串是否是数（整数或者小数）
     * @param str
     * @return
     */
    public boolean isNumeric(String str){
        Pattern pattern = Pattern.compile("[0-9]*");
        Matcher isNum = pattern.matcher(str);
        if( !isNum.matches() ){
            pattern = 	Pattern.compile("\\d+\\.\\d+$|-\\d+\\.\\d+$"); //小数
            return pattern.matcher(str).matches();
        }
        return true;
    }

    private boolean validateNumber(String str) {

        if(StringUtils.isBlank(str)) {

            return false;

        }
       // Pattern pattern = Pattern.compile("^\\d+$|-\\d+$"); //整数
        Pattern pattern = 	Pattern.compile("\\d+\\.\\d+$|-\\d+\\.\\d+$"); //小数
        // 说明一下的是该正则只能识别4位小数；如果不限制小数位数的话，写成[+-]?[0-9]+(\\.[0-9]+)?就可以了
       // String reg = "^[0-9]+(.[0-9]+)?$";
       // return  str.matches("[+-]?[0-9]+(\\.[0-9]{1,4})?");
        return pattern.matcher(str).matches();
        //return str.matches(reg);

    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public ApiResult proc(MultipartFile file,String examIdTemp, Long operatorId) {
        log.info("queryList with params={},operatorId={}", examIdTemp, operatorId);
        Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
        if(null==schoolId){
            return ApiResultUtils.ERROR(1003003, "用户学校为空",null);
        }
        if(StringUtils.isBlank(examIdTemp)){
            return ApiResultUtils.ERROR(1003003, "考试为空",null);
        }
        Long examId =Long.valueOf(examIdTemp);
       // Integer procType=Integer.parseInt(procTypeTemp);
        ExamSubjectExample examSubjectExample = new ExamSubjectExample();
        ExamSubjectExample.Criteria criteria= examSubjectExample.createCriteria();
        criteria.andExamIdEqualTo(examId);
        criteria.andIsDeleteEqualTo(0);
        List<ExamSubject> subjectList = examSubjectMapper.selectByExample(examSubjectExample);
        if(CollectionUtils.isEmpty(subjectList)){
            return ApiResultUtils.ERROR(1003003, "考试学科为空",null);
        }
        //判断是否算分数。false为分数制
        boolean type = subjectList.stream().anyMatch(it->it.getScoreType()==1);
        List<String> headerList=new ArrayList<>();
        headerList.add("考试名称");
        headerList.add("姓名");
        headerList.add("学号");
        headerList.add("年级");
        headerList.add("班级");

        for(ExamSubject subject:subjectList){
            headerList.add(subject.getSubjectName());
        }
        String[] headers=headerList.toArray(new String[headerList.size()]);
        POIUtil resovler = new POIUtil(file, headers);
        int subjectNum = subjectList.size();
        // 1.校验头部信息
        if (!resovler.validateHeader()) {
            return ApiResultUtils.ERROR(1003003, "导入文件头部与模版头部不同",null);
        }

        // 2.校验导入数据
        List<List<Object>> bodyDatas = resovler.getBodyData();

        if (CollectionUtils.isEmpty(bodyDatas) || bodyDatas.size() > maxRowNum) {
            return ApiResultUtils.ERROR(1003003, "数据不存在或者超出5000限制",null);
        }
        List<ExamStudentScore> sucessList = new ArrayList<>();
        List<Object> failList = new ArrayList<>();
        for (List<Object> objects : bodyDatas) {
            if(StringUtils.isBlank(objects.get(0).toString())||StringUtils.isBlank(objects.get(1).toString())||StringUtils.isBlank(objects.get(2).toString())
                    ||StringUtils.isBlank(objects.get(3).toString())||StringUtils.isBlank(objects.get(4).toString())){
                objects.add("必填字段为空");
                failList.add(objects);
                continue;

            }

            //处理数字有小数点
            String studentNumer =validateNumber(objects.get(2).toString())?objects.get(2).toString().substring(0,objects.get(2).toString().indexOf(".")):objects.get(2).toString();

            GradeExample gradeExample = new GradeExample();

            GradeExample.Criteria criteria2 = gradeExample.createCriteria();
            criteria2.andGradeNameEqualTo(objects.get(3).toString());
            criteria2.andSchoolIdEqualTo(schoolId);
            List<Grade> gradeList = gradeMapper.selectByExample(gradeExample);

            if(CollectionUtils.isEmpty(gradeList)){
                objects.add("该年级不存在");
                failList.add(objects);
                continue;
            }

            ClassesExample classesExample = new ClassesExample();

            ClassesExample.Criteria criteria1 = classesExample.createCriteria();
            criteria1.andClassNameEqualTo(objects.get(4).toString());
            criteria1.andSchoolIdEqualTo(schoolId);
            criteria1.andIsGraduEqualTo(0);
            criteria1.andGradeIdEqualTo(gradeList.get(0).getId());
            List<Classes> classesList=classesMapper.selectByExample(classesExample);
            if(CollectionUtils.isEmpty(classesList)){
                objects.add("该班级不存在");
                failList.add(objects);
                continue;
            }



            StudentInfoExample studentInfoExample = new StudentInfoExample();
            StudentInfoExample.Criteria criteria3 = studentInfoExample.createCriteria();
            criteria3.andNameEqualTo(objects.get(1).toString());
            criteria3.andSchoolIdEqualTo(schoolId);
            criteria3.andStudentNumberEqualTo(studentNumer);
//            criteria3.andClassIdEqualTo(classId);
//            criteria3.andGradeIdEqualTo(gradeId);
            criteria3.andIsDeleteEqualTo(0);
           List<StudentInfo> infoList =  studentInfoMapper.selectByExample(studentInfoExample);
            if(CollectionUtils.isEmpty(infoList)){
                objects.add("该学生不存在,请检查学生信息");
                failList.add(objects);
                continue;
            }

                    ExamStudentScoreExample examStudentScoreExample = new ExamStudentScoreExample();
                    ExamStudentScoreExample.Criteria criteria4 =examStudentScoreExample.createCriteria();
                    criteria4.andStudentIdEqualTo(infoList.get(0).getId());
                    criteria4.andExamIdEqualTo(examId);
                    criteria4.andIsDeleteEqualTo(0);
                   if(!CollectionUtils.isEmpty(examStudentScoreMapper.selectByExample(examStudentScoreExample))){
//                       objects.add("该学生这次考试已有科目存在成绩");
//                       failList.add(objects);
//                       continue;
                       ExamStudentScore score = new ExamStudentScore();
                       score.setIsDelete(1);
                       examStudentScoreMapper.updateByExampleSelective(score,examStudentScoreExample);
                   }


                   //分数制是否正常
           boolean  isGood = true;
            int j =1;
            for(ExamSubject subject:subjectList) {

                //分数制度
                if (subject.getScoreType() == 2 && StringUtils.isNotBlank(objects.get(4 + j).toString())&&!isNumeric(objects.get(4 + j).toString())) {
                    objects.add("该学生成绩不是分数");
                    failList.add(objects);
                    isGood=false;
                    break;
                }
                j=j+1;
            }

            int i =1;
            for(ExamSubject subject:subjectList){
                if(!isGood){
                    break;
                }
                ExamStudentScore studentScore = new ExamStudentScore();
                studentScore.setStudentId(infoList.get(0).getId());
                studentScore.setStudentName(objects.get(1).toString());
                studentScore.setStudentNumber(studentNumer);
                studentScore.setExamName(objects.get(0).toString());
                studentScore.setExamId(examId);
                studentScore.setSchoolId(schoolId);
                studentScore.setGradeId(gradeList.get(0).getId());
                studentScore.setGradeName(objects.get(3).toString());
                studentScore.setClassId(classesList.get(0).getId());
                studentScore.setClassName(objects.get(4).toString());
                studentScore.setCreationBy(operatorId);
                studentScore.setUpdateBy(operatorId);
                studentScore.setSubjectId(subject.getSubjectId());
                studentScore.setSubjectName(subject.getSubjectName());
                studentScore.setSubjectScore(subject.getSubjectScore());
                studentScore.setScoreType(subject.getScoreType());
                if(StringUtils.isNotBlank(objects.get(4+i).toString())){
                    studentScore.setStudentScore(objects.get(4+i).toString());
                }else{
                    studentScore.setStudentScore("0");
                }

                i=i+1;
                sucessList.add(studentScore);
            }



        }

        //全量为1，
//        if(procType==1){
//            ExamStudentScoreExample examStudentScoreExample = new ExamStudentScoreExample();
//            ExamStudentScoreExample.Criteria criteria1 = examStudentScoreExample.createCriteria();
////            criteria1.andGradeIdEqualTo(gradeId);
////            criteria1.andClassIdEqualTo(classId);
//            criteria1.andExamIdEqualTo(examId);
//            ExamStudentScore examStudentScore = new ExamStudentScore();
//            examStudentScore.setIsDelete(1);
//            examStudentScoreMapper.updateByExampleSelective(examStudentScore,examStudentScoreExample);
//        }
        if(!CollectionUtils.isEmpty(sucessList)){
            examStudentScoreMapper.insertAll(sucessList);

        }
        ProcDto dto = new ProcDto();
        dto.setFailNumber(failList.size());
        dto.setFailList(failList);
        dto.setSuccessNumber(sucessList.size());
        dto.setHeaderList(headerList);
        return ApiResultUtils.SUCCESS(dto,null);
    }

    @Override
    public ApiResult sendExamMessage(List<SendExamMessageReq> req, Long operatorId) {
	   Long schoolId= LoginUtils.getCurrentUser().getSchoolId();
        if(null==schoolId) {
            return ApiResultUtils.ERROR(1003003, "用户学校为空", null);
        }
        if(CollectionUtils.isEmpty(req)){
            return ApiResultUtils.ERROR(1003003, "短信发送列表为空", null);
        }

        if(!CollectionUtils.isEmpty(req)){
            messageService.sendExamMessageList(req);
        }
        return ApiResultUtils.SUCCESS();
    }

    @Override
    public ApiResult procAll(MultipartFile file, String examIdTemp, Long operatorId) {
        log.info("queryList with params={},operatorId={}", examIdTemp, operatorId);
        Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
        if(null==schoolId){
            return ApiResultUtils.ERROR(1003003, "用户学校为空",null);
        }
        if(StringUtils.isBlank(examIdTemp)){
            return ApiResultUtils.ERROR(1003003, "考试为空",null);
        }
        Long examId =Long.valueOf(examIdTemp);
        ExamSubjectExample examSubjectExample = new ExamSubjectExample();
        ExamSubjectExample.Criteria criteria= examSubjectExample.createCriteria();
        criteria.andExamIdEqualTo(examId);
        criteria.andIsDeleteEqualTo(0);
        List<ExamSubject> subjectList = examSubjectMapper.selectByExample(examSubjectExample);
        if(CollectionUtils.isEmpty(subjectList)){
            return ApiResultUtils.ERROR(1003003, "考试学科为空",null);
        }
        //判断是否算分数。false为分数制
        boolean type = subjectList.stream().anyMatch(it->it.getScoreType()==1);
        List<String> headerList=new ArrayList<>();
        headerList.add("考试名称");
        headerList.add("姓名");
        headerList.add("学号");
        headerList.add("年级");
        headerList.add("班级");

        for(ExamSubject subject:subjectList){
            headerList.add(subject.getSubjectName());
        }
        String[] headers=headerList.toArray(new String[headerList.size()]);
        POIUtil resovler = new POIUtil(file, headers);
        int subjectNum = subjectList.size();
        // 1.校验头部信息
        if (!resovler.validateHeader()) {
            return ApiResultUtils.ERROR(1003003, "导入文件头部与模版头部不同",null);
        }

        // 2.校验导入数据
        List<List<Object>> bodyDatas = resovler.getBodyData();

        if (CollectionUtils.isEmpty(bodyDatas) || bodyDatas.size() > maxRowNum) {
            return ApiResultUtils.ERROR(1003003, "数据不存在或者超出5000限制",null);
        }
        List<ExamStudentScore> sucessList = new ArrayList<>();
        List<Object> failList = new ArrayList<>();
        for (List<Object> objects : bodyDatas) {
            if(StringUtils.isBlank(objects.get(0).toString())||StringUtils.isBlank(objects.get(1).toString())||StringUtils.isBlank(objects.get(2).toString())
                    ||StringUtils.isBlank(objects.get(3).toString())||StringUtils.isBlank(objects.get(4).toString())){
                objects.add("必填字段为空");
                failList.add(objects);
                continue;

            }

            //处理数字有小数点
            String studentNumer =validateNumber(objects.get(2).toString())?objects.get(2).toString().substring(0,objects.get(2).toString().indexOf(".")):objects.get(2).toString();

            GradeExample gradeExample = new GradeExample();

            GradeExample.Criteria criteria2 = gradeExample.createCriteria();
            criteria2.andGradeNameEqualTo(objects.get(3).toString());
            criteria2.andSchoolIdEqualTo(schoolId);
            List<Grade> gradeList = gradeMapper.selectByExample(gradeExample);

            if(CollectionUtils.isEmpty(gradeList)){
                objects.add("该年级不存在");
                failList.add(objects);
                continue;
            }

            ClassesExample classesExample = new ClassesExample();

            ClassesExample.Criteria criteria1 = classesExample.createCriteria();
            criteria1.andClassNameEqualTo(objects.get(4).toString());
            criteria1.andSchoolIdEqualTo(schoolId);
            criteria1.andIsGraduEqualTo(0);
            criteria1.andGradeIdEqualTo(gradeList.get(0).getId());
            List<Classes> classesList=classesMapper.selectByExample(classesExample);
            if(CollectionUtils.isEmpty(classesList)){
                objects.add("该班级不存在");
                failList.add(objects);
                continue;
            }


            StudentInfoExample studentInfoExample = new StudentInfoExample();
            StudentInfoExample.Criteria criteria3 = studentInfoExample.createCriteria();
            criteria3.andNameEqualTo(objects.get(1).toString());
            criteria3.andSchoolIdEqualTo(schoolId);
            criteria3.andStudentNumberEqualTo(studentNumer);
            criteria3.andIsDeleteEqualTo(0);
            List<StudentInfo> infoList =  studentInfoMapper.selectByExample(studentInfoExample);
            if(CollectionUtils.isEmpty(infoList)){
                objects.add("该学生不存在");
                failList.add(objects);
                continue;
            }

            int i =1;
            for(ExamSubject subject:subjectList){
                ExamStudentScore studentScore = new ExamStudentScore();
                studentScore.setStudentId(infoList.get(0).getId());
                studentScore.setStudentName(objects.get(1).toString());
                studentScore.setStudentNumber(studentNumer);
                studentScore.setExamName(objects.get(0).toString());
                studentScore.setExamId(examId);
                studentScore.setSchoolId(schoolId);
                studentScore.setGradeId(gradeList.get(0).getId());
                studentScore.setGradeName(objects.get(3).toString());
                studentScore.setClassId(classesList.get(0).getId());
                studentScore.setClassName(objects.get(4).toString());
                studentScore.setCreationBy(operatorId);
                studentScore.setUpdateBy(operatorId);
                studentScore.setSubjectId(subject.getSubjectId());
                studentScore.setSubjectName(subject.getSubjectName());
                studentScore.setSubjectScore(subject.getSubjectScore());
                studentScore.setScoreType(subject.getScoreType());
                studentScore.setStudentScore( objects.get(4+i).toString());
                i=i+1;
                sucessList.add(studentScore);
            }



        }

            ExamStudentScoreExample examStudentScoreExample = new ExamStudentScoreExample();
            ExamStudentScoreExample.Criteria criteria1 = examStudentScoreExample.createCriteria();
            criteria1.andExamIdEqualTo(examId);
            ExamStudentScore examStudentScore = new ExamStudentScore();
            examStudentScore.setIsDelete(1);
            examStudentScoreMapper.updateByExampleSelective(examStudentScore,examStudentScoreExample);
        if(!CollectionUtils.isEmpty(sucessList)){
            examStudentScoreMapper.insertAll(sucessList);

        }
        ProcDto dto = new ProcDto();
        dto.setFailNumber(failList.size());
        dto.setFailList(failList);
        dto.setSuccessNumber(sucessList.size());
        dto.setHeaderList(headerList);
        return ApiResultUtils.SUCCESS(dto,null);
    }

    @Override
    public ApiResult messageList(ExamStudentScoreListQueryReq req, Long id) {
        Long schoolId= LoginUtils.getCurrentUser().getSchoolId();
        if(null==schoolId){
            return ApiResultUtils.ERROR(1003003, "用户学校为空",null);
        }
        if(null==req.getExamId()){
            return ApiResultUtils.ERROR(1003003, "考试不能为空",null);
        }
        if(CollectionUtils.isEmpty(req.getClassList())){
            return ApiResultUtils.ERROR(1003003, "无权限查看",null);
        }
        ExamSubjectExample examSubjectExample = new ExamSubjectExample();
        ExamSubjectExample.Criteria criteria= examSubjectExample.createCriteria();
        criteria.andExamIdEqualTo(req.getExamId());
        criteria.andIsDeleteEqualTo(0);
        List<ExamSubject> subjectList = examSubjectMapper.selectByExample(examSubjectExample);
        if(CollectionUtils.isEmpty(subjectList)){
            return ApiResultUtils.ERROR(1003003, "考试学科为空",null);
        }
        ExamExample examExample = new ExamExample();
        ExamExample.Criteria criteria2 = examExample.createCriteria();
        criteria2.andIdEqualTo(req.getExamId());
        criteria2.andIsDeleteEqualTo(0);
        criteria2.andSchoolIdEqualTo(schoolId);
        List<Exam> examList = examMapper.selectByExample(examExample);
        if(CollectionUtils.isEmpty(examList)){
            return ApiResultUtils.ERROR(1003003, "考试列表为空",null);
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
        if(!CollectionUtils.isEmpty(req.getClassList())){
            criteria1.andClassIdIn(req.getClassList());
        }
        criteria1.andIsDeleteEqualTo(0);
        List<StudentInfo> infoList= studentInfoMapper.selectByExample(infoExample);
        if(CollectionUtils.isEmpty(infoList)){
            return ApiResultUtils.ERROR(1003003, "学生为空",null);
        }
        Map<Long,String> telMap =  infoList.stream().collect(Collectors.toMap(e->e.getId(),e->e.getTelNumber()));


        ExamStudentScoreExample examStudentScoreExample = new ExamStudentScoreExample();
        ExamStudentScoreExample.Criteria criteria4 = examStudentScoreExample.createCriteria();
        criteria4.andExamIdEqualTo(req.getExamId());
        criteria4.andSchoolIdEqualTo(schoolId);
        if(null!=req.getClassId()){
            criteria4.andClassIdEqualTo(req.getClassId());

        }
        if(null!=req.getGradeId()){

            criteria4.andGradeIdEqualTo(req.getGradeId());
        }
        if(!CollectionUtils.isEmpty(req.getClassList())){
            criteria4.andClassIdIn(req.getClassList());
        }
        criteria4.andIsDeleteEqualTo(0);
        if(null!=req.getStartTime()){
            criteria4.andCreationDateGreaterThanOrEqualTo(req.getStartTime());
        }
        if(null!=req.getEndTime()){
            criteria4.andCreationDateLessThanOrEqualTo(req.getEndTime());

        }
        List<ExamStudentScore> studentScoreList = examStudentScoreMapper.selectByExample(examStudentScoreExample);
        List<ExamMessage> sendList=new ArrayList<>();
        if(!CollectionUtils.isEmpty(studentScoreList)){
            Map<Long,List<ExamStudentScore>> scoreMap= studentScoreList.stream().collect(Collectors.groupingBy(ExamStudentScore::getStudentId));
            for(Iterator ite = scoreMap.entrySet().iterator(); ite.hasNext();){
                Map.Entry entry = (Map.Entry) ite.next();
                List<ExamStudentScore> scoreList= (List<ExamStudentScore>) entry.getValue();
                ExamStudentScore score = scoreList.get(0);
                SendExamMessageReq sendMessageReq =new SendExamMessageReq();
                StringBuffer buffer = new StringBuffer(score.getStudentName()+"家长您好，您小孩在");
                buffer.append(examList.get(0).getExamYear()+examList.get(0).getTerm()+score.getExamName()+"考试中的成绩为");
                for(ExamStudentScore examStudentScore:scoreList){
                    buffer.append(examStudentScore.getSubjectName()+examStudentScore.getStudentScore());
                }
                String msg = buffer.toString();
                ExamMessage examMessage = new ExamMessage();
                examMessage.setStudentId(score.getStudentId());//学生id
                examMessage.setStudentName(score.getStudentName());//学生姓名
                examMessage.setTelNUmber(telMap.get(score.getStudentId()));
                examMessage.setStudentNumer(score.getStudentNumber());
                examMessage.setClassId(score.getClassId());
                Classes classes=  classesMapper.selectByPrimaryKey(score.getClassId());
                if(classes!=null){
                    examMessage.setClassName(classes.getClassName());
                }
                examMessage.setGradeId(score.getGradeId());
                examMessage.setGradeName(score.getGradeName());
                examMessage.setMsg(msg);
                examMessage.setExamId(req.getExamId());
                examMessage.setExamName(examList.get(0).getExamName());
                sendList.add(examMessage);
            }



        }
        return ApiResultUtils.SUCCESS(sendList,null);
    }

    @Override
    public ApiResult queryanalyseList(ExamStudentScoreListQueryReq req, Long operatorId) {
        log.info("queryanalyseList with params={},operatorId={}", req, operatorId);
        Long schoolId = LoginUtils.getParentCurrentUser().getCurrentStudent().getSchoolId();
        if(null==req.getStudentId()){
            return ApiResultUtils.ERROR(1003003, "学生id为空",null);
        }
        if(null==req.getExamId()){
            return ApiResultUtils.ERROR(1003003, "考试为空",null);
        }
//        if(CollectionUtils.isEmpty(req.getClassList())){
//            return ApiResultUtils.ERROR(1003003, "无权限查看",null);
//        }
//       StudentInfo studentInfo =  studentInfoMapper.selectByPrimaryKey(req.getStudentId());
//        if(null==studentInfo){
//            return ApiResultUtils.ERROR(1003003, "学生信息为空",null);
//        }
//        req.setSchoolId(studentInfo.getSchoolId());
        AnalyScoreDto dto = new AnalyScoreDto();
        boolean  type=false;
        List<String> headList = new ArrayList<>();
        List<Long> subjectIds=  new ArrayList<>();

        req.setSchoolId(schoolId);
        ExamSubjectExample examSubjectExample = new ExamSubjectExample();
        ExamSubjectExample.Criteria criteria= examSubjectExample.createCriteria();
        criteria.andExamIdEqualTo(req.getExamId());
        criteria.andIsDeleteEqualTo(0);
        List<ExamSubject> subjectList = examSubjectMapper.selectByExample(examSubjectExample);
        if(CollectionUtils.isEmpty(subjectList)){
            return  ApiResultUtils.ERROR(1003003, "考试科目不存在",null);
        }
            //判断是否算分数。false为分数制
            type = subjectList.stream().anyMatch(it->it.getScoreType()==1);
            List<String> subjectNames = subjectList.stream().map(it->it.getSubjectName()).collect(Collectors.toList());
            subjectIds =  subjectList.stream().map(it->it.getSubjectId()).collect(Collectors.toList());
            for(String name:subjectNames){
                headList.add(name);
            }
        headList.add("总分");
//            if(!type){
//                headList.add("总分");
//            }
        dto.setHeadList(headList);
        ExamStudentScoreExample exam = new ExamStudentScoreExample();
        ExamStudentScoreExample.Criteria cri = exam.createCriteria();


        cri.andSchoolIdEqualTo(req.getSchoolId());
        cri.andExamIdEqualTo(req.getExamId());
        cri.andIsDeleteEqualTo(0);
        if(StringUtils.isNotBlank(req.getStudentQuery())){
            cri.andStudentNameLike("%"+req.getStudentQuery()+"%");

        }
        if(!CollectionUtils.isEmpty(req.getClassList())){
            cri.andClassIdIn(req.getClassList());
        }
        if(null!=req.getStartTime()){
            cri.andCreationDateGreaterThanOrEqualTo(req.getStartTime());
        }
        if(null!=req.getEndTime()){
            cri.andCreationDateLessThanOrEqualTo(req.getEndTime());

        }
        exam.setOrderByClause("student_score+0 DESC");
//        if(null!=req.getStudentId()){
//            cri.andStudentIdEqualTo(req.getStudentId());
//        }
        //查询数据列表
        List<ExamStudentScore> dataList = examStudentScoreMapper.selectByExample(exam);
        if(!CollectionUtils.isEmpty(dataList)){
            //学生自己的分数
           List<ExamStudentScore> scoreList= dataList.stream().filter(s->s.getStudentId().longValue()==req.getStudentId().longValue()).collect(Collectors.toList());
           if(CollectionUtils.isEmpty(scoreList)){
               return  ApiResultUtils.SUCCESS(dto,null);
           }
            Map<Long,String> studentScoreMap = scoreList.stream().collect(Collectors.toMap(ExamStudentScore::getSubjectId,ExamStudentScore::getStudentScore));
            ExamStudentScore score = scoreList.get(0);

            //自己的分数
            List<String> scoreList1 = new ArrayList<>();
            //班级排名
            List<String> scoreList2 = new ArrayList<>();
            List<String> classEveryList = new ArrayList<>();

            List<StudentTotalScoreDto> classTotalList = new ArrayList<>();
            //年级排名
            List<String> scoreList3 = new ArrayList<>();
            List<StudentTotalScoreDto> gradeTotalList = new ArrayList<>();
            //班级最高分
            List<String> scoreList4 = new ArrayList<>();

            //年级最高分
            List<String> scoreList5 = new ArrayList<>();
            //班级平均分
            List<String> scoreList6 = new ArrayList<>();
            //年级平均分
            List<String> scoreList7 = new ArrayList<>();

            for(Long subjectId:subjectIds){

                String point=  studentScoreMap.get(subjectId);
                scoreList1.add(point);
            }
            if(!type){
                BigDecimal sum = scoreList1.stream().map(x -> new BigDecimal(x)).reduce(BigDecimal.ZERO,BigDecimal::add);
                scoreList1.add(String.valueOf(sum));
            }
            dto.setSelfScoreList(scoreList1);
            //分数制
            if(!type){

                //班级排序
                List<ExamStudentScore> classScoreList= dataList.stream().filter(s->s.getClassId().longValue()==score.getClassId().longValue()).collect(Collectors.toList());
                //班级各个单科
                for(Long subjectId:subjectIds){
                    List<ExamStudentScore> classList=   classScoreList.stream().filter(s->s.getSubjectId().longValue()==subjectId.longValue()).collect(Collectors.toList());
                    List<Long> studentIds = classList.stream().map(it->it.getStudentId()).collect(Collectors.toList());
                    int i= studentIds.indexOf(req.getStudentId())+1;

                    scoreList2.add(String.valueOf(i));
                    //班级各个科目最高分
                    ExamStudentScore studentScore = new ExamStudentScore();
                    studentScore.setSubjectId(subjectId);
                    studentScore.setClassId(score.getClassId());
                    studentScore.setExamId(req.getExamId());
                    studentScore.setSchoolId(req.getSchoolId());
                   String maxScore= examStudentScoreMapper.selectMaxScore(studentScore);
                    scoreList4.add(maxScore);

                    //班级各个科目平均分
                    BigDecimal sumSubject = classList.stream().map(x -> new BigDecimal(x.getStudentScore())).reduce(BigDecimal.ZERO,BigDecimal::add);
                    sumSubject= sumSubject.divide(new BigDecimal(classList.size()),2,BigDecimal.ROUND_HALF_UP);
                    scoreList6.add(String.valueOf(sumSubject));
                }
                //班级总分
                Map<Long,List<ExamStudentScore>> scoreMap= classScoreList.stream().collect(Collectors.groupingBy(ExamStudentScore::getStudentId));
                for(Iterator ite = scoreMap.entrySet().iterator(); ite.hasNext();) {
                    Map.Entry entry = (Map.Entry) ite.next();
                    List<ExamStudentScore> classList = (List<ExamStudentScore>) entry.getValue();
                    BigDecimal sum = classList.stream().map(x -> new BigDecimal(x.getStudentScore())).reduce(BigDecimal.ZERO,BigDecimal::add);
                    StudentTotalScoreDto totalScoreDto = new StudentTotalScoreDto();
                    totalScoreDto.setStudentId(classList.get(0).getStudentId());
                    totalScoreDto.setTotalScore(String.valueOf(sum));
                    classTotalList.add(totalScoreDto);
                }
              List<StudentTotalScoreDto>  dtolist= classTotalList.stream().sorted(Comparator.comparing(StudentTotalScoreDto::getTotalScore,Comparator.reverseOrder())).collect(Collectors.toList());
                List<Long> studentIdList = dtolist.stream().map(it->it.getStudentId()).collect(Collectors.toList());
                int j = studentIdList.indexOf(req.getStudentId())+1;
                scoreList2.add(String.valueOf(j));
                //班级总分最高分
                scoreList4.add(String.valueOf(dtolist.get(0).getTotalScore()));
                dto.setRankClassList(scoreList2);
                dto.setHighClassList(scoreList4);
                //班级总分平均分
                BigDecimal sumTotal = dtolist.stream().map(x -> new BigDecimal(x.getTotalScore())).reduce(BigDecimal.ZERO,BigDecimal::add);
                sumTotal= sumTotal.divide(new BigDecimal(dtolist.size()),2,BigDecimal.ROUND_HALF_UP);
                scoreList6.add(String.valueOf(sumTotal));
                dto.setAvgClassList(scoreList6);

                //年级排序
                List<ExamStudentScore> gradeScoreList= dataList.stream().filter(s->s.getGradeId().longValue()==score.getGradeId().longValue()).collect(Collectors.toList());
                //年级各个单科
                for(Long subjectId:subjectIds){
                    List<ExamStudentScore> gradeList=   gradeScoreList.stream().filter(s->s.getSubjectId().longValue()==subjectId.longValue()).collect(Collectors.toList());
                    List<Long> studentIds = gradeList.stream().map(it->it.getStudentId()).collect(Collectors.toList());
                    int k= studentIds.indexOf(req.getStudentId())+1;

                    scoreList3.add(String.valueOf(k));
                    //年级各个科目最高分
                    ExamStudentScore studentScore = new ExamStudentScore();
                    studentScore.setSubjectId(subjectId);
                    studentScore.setGradeId(score.getGradeId());
                    studentScore.setExamId(req.getExamId());
                    studentScore.setSchoolId(req.getSchoolId());
                    String maxScore= examStudentScoreMapper.selectMaxScore(studentScore);
                    scoreList5.add(maxScore);

                    //年级各个科目平均分
                    BigDecimal sumSubject = gradeList.stream().map(x -> new BigDecimal(x.getStudentScore())).reduce(BigDecimal.ZERO,BigDecimal::add);
                    sumSubject= sumSubject.divide(new BigDecimal(gradeList.size()),2,BigDecimal.ROUND_HALF_UP);
                    scoreList7.add(String.valueOf(sumSubject));
                }
                //年级总分
                Map<Long,List<ExamStudentScore>> scoreGradeMap= gradeScoreList.stream().collect(Collectors.groupingBy(ExamStudentScore::getStudentId));
                for(Iterator ite = scoreGradeMap.entrySet().iterator(); ite.hasNext();) {
                    Map.Entry entry = (Map.Entry) ite.next();
                    List<ExamStudentScore> gradeStudentList = (List<ExamStudentScore>) entry.getValue();
                    BigDecimal sum = gradeStudentList.stream().map(x -> new BigDecimal(x.getStudentScore())).reduce(BigDecimal.ZERO,BigDecimal::add);
                    StudentTotalScoreDto totalScoreDto = new StudentTotalScoreDto();
                    totalScoreDto.setStudentId(gradeStudentList.get(0).getStudentId());
                    totalScoreDto.setTotalScore(String.valueOf(sum));
                    gradeTotalList.add(totalScoreDto);
                }
                List<StudentTotalScoreDto>  dtoGradelist= gradeTotalList.stream().sorted(Comparator.comparing(StudentTotalScoreDto::getTotalScore,Comparator.reverseOrder())).collect(Collectors.toList());
                List<Long> studentIdGradeList = dtoGradelist.stream().map(it->it.getStudentId()).collect(Collectors.toList());
                int m = studentIdGradeList.indexOf(req.getStudentId())+1;
                scoreList3.add(String.valueOf(m));
                //年级总分最高分
                scoreList5.add(String.valueOf(dtoGradelist.get(0).getTotalScore()));
                dto.setRankGradeList(scoreList3);
                dto.setHighGradeList(scoreList5);

                //年级总分平均分
                BigDecimal sumGradeTotal = dtoGradelist.stream().map(x -> new BigDecimal(x.getTotalScore())).reduce(BigDecimal.ZERO,BigDecimal::add);
                sumGradeTotal= sumGradeTotal.divide(new BigDecimal(dtoGradelist.size()),2,BigDecimal.ROUND_HALF_UP);
                scoreList7.add(String.valueOf(sumGradeTotal));
               dto.setAvgGradeList(scoreList7);

            }


        }
        return ApiResultUtils.SUCCESS(dto,null);
    }

    /**
     * 家长端考试列表
     * @param req
     * @param operatorId
     * @return
     */
    @Override
    public ApiResult queryExamMobileList(ExamMoblieListReq req, Long operatorId) {
        log.info("queryExamMobileList with params={},operatorId={}", req, operatorId);
       Long schoolId= LoginUtils.getParentCurrentUser().getCurrentStudent().getSchoolId();
        if(null==req.getStudentId()){
            return  ApiResultUtils.ERROR(1003003, "学生id不存在",null);
        }
        req.setSchoolId(schoolId);
        if(req.getPageDto() == null){
            req.setPageDto(new PageDto());
        }
        int count = examStudentScoreMapper.qryListCount(req);
        req.getPageDto().setCount(count);
      List<MobileExamScoreResp>  respList =examStudentScoreMapper.qryMobileList(req,
                (req.getPageDto().getPageNum()-1)*req.getPageDto().getPageSize(),
                req.getPageDto().getPageSize());
      if(CollectionUtils.isEmpty(respList)){
          return ApiResultUtils.SUCCESS(respList,req.getPageDto());

      }
      boolean type=false;
        List<MobileExamListResp> headList = new ArrayList<>();

      for(MobileExamScoreResp resp:respList){
          List<String> scoreList=  new ArrayList<>();
          List<String> singleScoreList = new ArrayList<>();
          MobileExamListResp listResp = new MobileExamListResp();
          listResp.setCreationDate(resp.getCreationDate());
          listResp.setExamId(resp.getExamId());
          listResp.setSchoolId(schoolId);

          ExamExample examExample = new ExamExample();
          ExamExample.Criteria criteria1 = examExample.createCriteria();
          criteria1.andSchoolIdEqualTo(schoolId);
          criteria1.andIdEqualTo(resp.getExamId());
         List<Exam> examList= examMapper.selectByExample(examExample);
         //考试为空
         if(CollectionUtils.isEmpty(examList)){
             continue;
         }
          listResp.setExamName(examList.get(0).getExamYear()+examList.get(0).getTerm()+examList.get(0).getExamName());
         listResp.setLongTime(resp.getCreationDate().getTime());
          ExamSubjectExample examSubjectExample = new ExamSubjectExample();
          ExamSubjectExample.Criteria criteria= examSubjectExample.createCriteria();
          criteria.andExamIdEqualTo(resp.getExamId());
          criteria.andIsDeleteEqualTo(0);
          //考试科目为空
          List<ExamSubject> subjectList = examSubjectMapper.selectByExample(examSubjectExample);
          if(CollectionUtils.isEmpty(subjectList)){
             continue;
          }
          //判断是否算分数。false为分数制
          type = subjectList.stream().anyMatch(it->it.getScoreType()==1);
          ExamStudentScoreExample exam = new ExamStudentScoreExample();
          ExamStudentScoreExample.Criteria cri = exam.createCriteria();


          cri.andSchoolIdEqualTo(req.getSchoolId());
          cri.andExamIdEqualTo(resp.getExamId());
          cri.andIsDeleteEqualTo(0);

        if(null!=req.getStudentId()){
            cri.andStudentIdEqualTo(req.getStudentId());
        }
          //查询数据列表
          List<ExamStudentScore> dataList = examStudentScoreMapper.selectByExample(exam);
          Map<Long,String> studentScoreMap = dataList.stream().collect(Collectors.toMap(ExamStudentScore::getSubjectId,ExamStudentScore::getStudentScore));
          for(ExamSubject examSubject:subjectList){
              String point=  studentScoreMap.get(examSubject.getSubjectId());
              singleScoreList.add(point);
              scoreList.add(examSubject.getSubjectName()+"："+point);

          }

          if(!type){
              BigDecimal sum = singleScoreList.stream().map(x -> new BigDecimal(x)).reduce(BigDecimal.ZERO,BigDecimal::add);
              scoreList.add("总分："+String.valueOf(sum));
          }
         listResp.setScoreList(scoreList);
          listResp.setType(type);
          headList.add(listResp);
      }
      return ApiResultUtils.SUCCESS(headList,req.getPageDto());
    }

    @Override
    public ApiResult historyExamMobileList(ExamMoblieListReq req, Long operatorId) {
        log.info("historyExamMobileList with params={},operatorId={}", req, operatorId);
        Long schoolId= LoginUtils.getParentCurrentUser().getCurrentStudent().getSchoolId();
        StudentRsp resp =  LoginUtils.getParentCurrentUser().getCurrentStudent();
        System.out.println(resp.getName());
        if(null==req.getStudentId()){
            return  ApiResultUtils.ERROR(1003003, "学生id不存在",null);
        }
        req.setSchoolId(schoolId);
        //找最近5次分数类型的考试
        List<Long>  respList =examStudentScoreMapper.qryHistoryMobileScoreList(req,
                0,5);
        if(CollectionUtils.isEmpty(respList)){
            return  ApiResultUtils.SUCCESS();
        }

        List<Long> subjectIds = new ArrayList<>();
        List<IdAndNameDto> nameDtoList = new ArrayList<>();
        //自己的分数
        List<String> selfList = new ArrayList<>();
        //班级最高分
        List<String> maxClassList  =new ArrayList<>();
        //年级最高分
        List<String> maxGradeList  =new ArrayList<>();

        //年级平均分
        List<String> avgGradeList  =new ArrayList<>();
        //班级排名
        List<String> rankClassList  =new ArrayList<>();
        //年级排名
        List<String> rankGradeList  =new ArrayList<>();
        //考试名称
        List<String> nameList  =new ArrayList<>();
        for(Long examId:respList){
            ExamSubjectExample examSubjectExample = new ExamSubjectExample();
            ExamSubjectExample.Criteria criteria= examSubjectExample.createCriteria();
            criteria.andExamIdEqualTo(examId);
            criteria.andIsDeleteEqualTo(0);
            //考试科目为空
            List<ExamSubject> subjectList = examSubjectMapper.selectByExample(examSubjectExample);
            if(CollectionUtils.isEmpty(subjectList)) {
                continue;
            }
            //判断是否算分数。false为分数制
           boolean type = subjectList.stream().anyMatch(it->it.getScoreType()==1);
            //等级制跳出
            if(type){
                continue;
            }

            for(ExamSubject examSubject:subjectList){
                //获取他们的科目
                if(!subjectIds.contains(examSubject.getSubjectId())){
                    subjectIds.add(examSubject.getSubjectId());
                    IdAndNameDto idAndNameDto = new IdAndNameDto();
                    idAndNameDto.setName(examSubject.getSubjectName());
                    idAndNameDto.setId(examSubject.getSubjectId());
                    nameDtoList.add(idAndNameDto);
                }
            }
            ExamStudentScoreExample exam = new ExamStudentScoreExample();
            ExamStudentScoreExample.Criteria cri = exam.createCriteria();


            cri.andSchoolIdEqualTo(schoolId);
            cri.andExamIdEqualTo(examId);
            cri.andIsDeleteEqualTo(0);
//        if(null!=req.getStudentId()){
//            cri.andStudentIdEqualTo(req.getStudentId());
//        }
            exam.setOrderByClause("student_score+0 DESC");
            //查询数据列表
            List<ExamStudentScore> dataList = examStudentScoreMapper.selectByExample(exam);
            if(!CollectionUtils.isEmpty(dataList)){
                //学生自己的分数
                List<ExamStudentScore> scoreList= dataList.stream().filter(s->s.getStudentId().longValue()==req.getStudentId().longValue()).collect(Collectors.toList());
                if(CollectionUtils.isEmpty(scoreList)){
                    continue;
                }

                Map<Long,String> studentScoreMap = scoreList.stream().collect(Collectors.toMap(ExamStudentScore::getSubjectId,ExamStudentScore::getStudentScore));
                ExamStudentScore score = scoreList.get(0);
                nameList.add(score.getExamName());

                //班级分数
                List<ExamStudentScore> classScoreList= dataList.stream().filter(s->s.getClassId().longValue()==score.getClassId().longValue()).collect(Collectors.toList());

                //年级分数
                List<ExamStudentScore> gradeScoreList= dataList.stream().filter(s->s.getGradeId().longValue()==score.getGradeId().longValue()).collect(Collectors.toList());
                List<StudentTotalScoreDto> classTotalList = new ArrayList<>();
                List<StudentTotalScoreDto> gradeTotalList = new ArrayList<>();

                //总分
                if(0==req.getSubjectId()){
                    //自己的总分
                    BigDecimal sumSelf = scoreList.stream().map(x -> new BigDecimal(x.getStudentScore())).reduce(BigDecimal.ZERO,BigDecimal::add);
                    selfList.add(String.valueOf(sumSelf));
                    //班级总分
                    Map<Long,List<ExamStudentScore>> scoreMap= classScoreList.stream().collect(Collectors.groupingBy(ExamStudentScore::getStudentId));
                    for(Iterator ite = scoreMap.entrySet().iterator(); ite.hasNext();) {
                        Map.Entry entry = (Map.Entry) ite.next();
                        List<ExamStudentScore> classList = (List<ExamStudentScore>) entry.getValue();
                        BigDecimal sum = classList.stream().map(x -> new BigDecimal(x.getStudentScore())).reduce(BigDecimal.ZERO,BigDecimal::add);
                        StudentTotalScoreDto totalScoreDto = new StudentTotalScoreDto();
                        totalScoreDto.setStudentId(classList.get(0).getStudentId());
                        totalScoreDto.setTotalScore(String.valueOf(sum));
                        classTotalList.add(totalScoreDto);
                    }
                    List<StudentTotalScoreDto>  dtolist= classTotalList.stream().sorted(Comparator.comparing(StudentTotalScoreDto::getTotalScore,Comparator.reverseOrder())).collect(Collectors.toList());
                    List<Long> studentIdList = dtolist.stream().map(it->it.getStudentId()).collect(Collectors.toList());
                    int i = studentIdList.indexOf(req.getStudentId())+1;
                    //班级排名
                    rankClassList.add(String.valueOf(i));
                    //班级总分最高分
                    maxClassList.add(dtolist.get(0).getTotalScore());

                    //年级总分
                    Map<Long,List<ExamStudentScore>> scoreGradeMap= gradeScoreList.stream().collect(Collectors.groupingBy(ExamStudentScore::getStudentId));
                    for(Iterator ite = scoreGradeMap.entrySet().iterator(); ite.hasNext();) {
                        Map.Entry entry = (Map.Entry) ite.next();
                        List<ExamStudentScore> gradeList = (List<ExamStudentScore>) entry.getValue();
                        BigDecimal sumGrade = gradeList.stream().map(x -> new BigDecimal(x.getStudentScore())).reduce(BigDecimal.ZERO,BigDecimal::add);
                        StudentTotalScoreDto totalScoreDto = new StudentTotalScoreDto();
                        totalScoreDto.setStudentId(gradeList.get(0).getStudentId());
                        totalScoreDto.setTotalScore(String.valueOf(sumGrade));
                        gradeTotalList.add(totalScoreDto);
                    }

                    List<StudentTotalScoreDto>  dtoGradelist= gradeTotalList.stream().sorted(Comparator.comparing(StudentTotalScoreDto::getTotalScore,Comparator.reverseOrder())).collect(Collectors.toList());
                    List<Long> studentIdsList = dtoGradelist.stream().map(it->it.getStudentId()).collect(Collectors.toList());
                    int j = studentIdsList.indexOf(req.getStudentId())+1;
                    //年级排名
                    rankGradeList.add(String.valueOf(j));
                    //年级总分最高分
                    maxGradeList.add(dtoGradelist.get(0).getTotalScore());

                    //年级总分平均分
                    BigDecimal sumGradeTotal = dtoGradelist.stream().map(x -> new BigDecimal(x.getTotalScore())).reduce(BigDecimal.ZERO,BigDecimal::add);
                    sumGradeTotal= sumGradeTotal.divide(new BigDecimal(dtoGradelist.size()),2,BigDecimal.ROUND_HALF_UP);
                    avgGradeList.add(String.valueOf(sumGradeTotal));

                }else{//单科目的
                    //自己的总分
                    BigDecimal sumSelf = scoreList.stream().filter(it->it.getSubjectId().longValue()==req.getSubjectId()).map(x -> new BigDecimal(x.getStudentScore())).reduce(BigDecimal.ZERO,BigDecimal::add);
                    selfList.add(String.valueOf(sumSelf));

                    //班级总分
                    Map<Long,List<ExamStudentScore>> scoreMap= classScoreList.stream().collect(Collectors.groupingBy(ExamStudentScore::getStudentId));
                    for(Iterator ite = scoreMap.entrySet().iterator(); ite.hasNext();) {
                        Map.Entry entry = (Map.Entry) ite.next();
                        List<ExamStudentScore> classList = (List<ExamStudentScore>) entry.getValue();
                        BigDecimal sum = classList.stream().filter(x->x.getSubjectId().longValue()==req.getSubjectId()).map(x -> new BigDecimal(x.getStudentScore())).reduce(BigDecimal.ZERO,BigDecimal::add);
                        StudentTotalScoreDto totalScoreDto = new StudentTotalScoreDto();
                        totalScoreDto.setStudentId(classList.get(0).getStudentId());
                        totalScoreDto.setTotalScore(String.valueOf(sum));
                        classTotalList.add(totalScoreDto);
                    }
                    List<StudentTotalScoreDto>  dtolist= classTotalList.stream().sorted(Comparator.comparing(StudentTotalScoreDto::getTotalScore,Comparator.reverseOrder())).collect(Collectors.toList());
                    List<Long> studentIdList = dtolist.stream().map(it->it.getStudentId()).collect(Collectors.toList());
                    int i = studentIdList.indexOf(req.getStudentId())+1;
                    //班级单科排名
                    rankClassList.add(String.valueOf(i));
                    //班级单科总分最高分
                    maxClassList.add(dtolist.get(0).getTotalScore());

                    //年级总分
                    Map<Long,List<ExamStudentScore>> scoreGradeMap= gradeScoreList.stream().collect(Collectors.groupingBy(ExamStudentScore::getStudentId));
                    for(Iterator ite = scoreGradeMap.entrySet().iterator(); ite.hasNext();) {
                        Map.Entry entry = (Map.Entry) ite.next();
                        List<ExamStudentScore> gradeList = (List<ExamStudentScore>) entry.getValue();
                        BigDecimal sumGrade = gradeList.stream().filter(x->x.getSubjectId().longValue()==req.getSubjectId()).map(x -> new BigDecimal(x.getStudentScore())).reduce(BigDecimal.ZERO,BigDecimal::add);
                        StudentTotalScoreDto totalScoreDto = new StudentTotalScoreDto();
                        totalScoreDto.setStudentId(gradeList.get(0).getStudentId());
                        totalScoreDto.setTotalScore(String.valueOf(sumGrade));
                        gradeTotalList.add(totalScoreDto);
                    }

                    List<StudentTotalScoreDto>  dtoGradelist= gradeTotalList.stream().sorted(Comparator.comparing(StudentTotalScoreDto::getTotalScore,Comparator.reverseOrder())).collect(Collectors.toList());
                    List<Long> studentIdsList = dtoGradelist.stream().map(it->it.getStudentId()).collect(Collectors.toList());
                    int j = studentIdsList.indexOf(req.getStudentId())+1;
                    //年级单科排名
                    rankGradeList.add(String.valueOf(j));
                    //年级单科总分最高分
                    maxGradeList.add(dtoGradelist.get(0).getTotalScore());

                    //年级单科平均分
                    BigDecimal sumGradeTotal = dtoGradelist.stream().map(x -> new BigDecimal(x.getTotalScore())).reduce(BigDecimal.ZERO,BigDecimal::add);
                    sumGradeTotal= sumGradeTotal.divide(new BigDecimal(dtoGradelist.size()),2,BigDecimal.ROUND_HALF_UP);
                    avgGradeList.add(String.valueOf(sumGradeTotal));
                }


            }


        }
        IdAndNameDto dto = new IdAndNameDto();
        dto.setId(0L);
        dto.setName("总分");
        nameDtoList.add(dto);

        HistoryExamListResp historyExamListResp = new HistoryExamListResp();
        historyExamListResp.setNameDtoList(nameDtoList);
        historyExamListResp.setSelfList(selfList);
        historyExamListResp.setAvgGradeList(avgGradeList);
        historyExamListResp.setMaxClassList(maxClassList);
        historyExamListResp.setMaxGradeList(maxGradeList);
        historyExamListResp.setRankClassList(rankClassList);
        historyExamListResp.setRankGradeList(rankGradeList);
        historyExamListResp.setNameList(nameList);
        return ApiResultUtils.SUCCESS(historyExamListResp,null);
    }


}
