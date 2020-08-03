package com.bjy.study.service.impl;

import com.bjy.study.common.ApiResult;
import com.bjy.study.common.PageDto;
import com.bjy.study.dao.ClassScheduleMapper;
import com.bjy.study.dao.ClassesMapper;
import com.bjy.study.dao.GradeMapper;
import com.bjy.study.dto.req.ClassScheduleReq;
import com.bjy.study.dto.rsp.ClassScheduleResp;
import com.bjy.study.dto.rsp.StudentRsp;
import com.bjy.study.model.*;
import com.bjy.study.service.ClassScheduleService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class ClassScheduleServicImpl implements ClassScheduleService {
    @Autowired
    ClassScheduleMapper classScheduleMapper;

    @Autowired
    ClassesMapper classesMapper;
    @Autowired
    GradeMapper gradeMapper;
    /**
     * 上传课程表
     * @param req
     */
    @Override
    public ApiResult add(ClassSchedule req) {

        ClassScheduleExample example = new ClassScheduleExample();
        ClassScheduleExample.Criteria criteria = example.createCriteria();
        criteria.andSchoolIdEqualTo(req.getSchoolId());
        criteria.andClassIdEqualTo(req.getClassId());
        criteria.andGradeIdEqualTo(req.getGradeId());
        criteria.andIsDeleteEqualTo(0);

       List<ClassSchedule>  scheduleList =classScheduleMapper.selectByExample(example);
       if(CollectionUtils.isEmpty(scheduleList)){

           classScheduleMapper.insertSelective(req);
       }else{
           ClassSchedule classSchedule = new ClassSchedule();
           classSchedule.setPicName(req.getPicName());
           classSchedule.setPic(req.getPic());
           classScheduleMapper.updateByExampleSelective(classSchedule,example);
       }
       return ApiResultUtils.SUCCESS(req,null);
    }

    @Override
    public ApiResult queryList(ClassScheduleReq req, Long id) {
        Long schoolId= LoginUtils.getCurrentUser().getSchoolId();
        if(req.getPageDto() == null){
            req.setPageDto(new PageDto());
        }
        ClassesExample classesExample = new ClassesExample();
        ClassesExample.Criteria criteria = classesExample.createCriteria();
        if(null!=req.getGradeId()){
            criteria.andGradeIdEqualTo(req.getGradeId());
        }
        if(null!=req.getClassId()){
            criteria.andIdEqualTo(req.getClassId());
        }
       criteria.andSchoolIdEqualTo(schoolId);
        criteria.andIsDelEqualTo(0);
        criteria.andIsGraduEqualTo(0);
       int count= classesMapper.countByExample(classesExample);
        req.getPageDto().setCount(count);
        classesExample.setLimitStart((req.getPageDto().getPageNum() -1) * req.getPageDto().getPageSize());
        classesExample.setLimitEnd(req.getPageDto().getPageSize());
        classesExample.setOrderByClause(" grade_id asc");
        List<Classes> classesList =  classesMapper.selectByExample(classesExample);
        List<ClassScheduleResp> respList =new ArrayList<>();
        if(!CollectionUtils.isEmpty(classesList)){
            for(Classes classes :classesList){
                ClassScheduleResp resp = new ClassScheduleResp();
                ClassScheduleExample classScheduleExample = new ClassScheduleExample();
                ClassScheduleExample.Criteria criteria1 = classScheduleExample.createCriteria();
                criteria1.andIsDeleteEqualTo(0);
                criteria1.andSchoolIdEqualTo(schoolId);
                criteria1.andClassIdEqualTo(classes.getId());
                criteria1.andGradeIdEqualTo(classes.getGradeId());
               List<ClassSchedule> classScheduleList = classScheduleMapper.selectByExample(classScheduleExample);
               if(!CollectionUtils.isEmpty(classScheduleList)){
                  resp.setPic(classScheduleList.get(0).getPic());
                  resp.setPicName(classScheduleList.get(0).getPicName());

               }
               resp.setSchoolId(schoolId);
               resp.setClassId(classes.getId());
               resp.setClassName(classes.getClassName());
               resp.setGradeId(classes.getGradeId());
                Grade grade = gradeMapper.selectByPrimaryKey(classes.getGradeId());
                if(null!=grade){
                    resp.setGradeName(grade.getGradeName());
                }
                respList.add(resp);

            }


        }
        return ApiResultUtils.SUCCESS(respList,req.getPageDto());
    }

    @Override
    public void delete(ClassSchedule req) {
        Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
        ClassScheduleExample scheduleExample = new ClassScheduleExample();
        ClassScheduleExample.Criteria criteria = scheduleExample.createCriteria();
        criteria.andSchoolIdEqualTo(schoolId);
       criteria.andClassIdEqualTo(req.getClassId());
       criteria.andGradeIdEqualTo(req.getGradeId());
       criteria.andIsDeleteEqualTo(0);

       ClassSchedule classSchedule = new ClassSchedule();
       classSchedule.setIsDelete(1);
       classScheduleMapper.updateByExampleSelective(classSchedule,scheduleExample);

    }

    @Override
    public ApiResult classScheduleDetail() {
        StudentRsp studentRsp =  LoginUtils.getParentCurrentUser().getCurrentStudent();
        if(null==studentRsp){
            return ApiResultUtils.ERROR(1003003, "用户下学生不存在",null);
        }
        Long schoolId = LoginUtils.getParentCurrentUser().getCurrentStudent().getSchoolId();
       Long classId =  studentRsp.getClassId();
       Long gradeId =  studentRsp.getGradeId();
       ClassScheduleExample classScheduleExample = new ClassScheduleExample();
       ClassScheduleExample.Criteria criteria = classScheduleExample.createCriteria();
       criteria.andSchoolIdEqualTo(schoolId);
       criteria.andClassIdEqualTo(classId);
       criteria.andGradeIdEqualTo(gradeId);
       criteria.andIsDeleteEqualTo(0);
     List<ClassSchedule> classScheduleList =   classScheduleMapper.selectByExample(classScheduleExample);
        return ApiResultUtils.SUCCESS(classScheduleList,null);
    }
}
