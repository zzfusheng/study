package com.bjy.study.service.impl;

import com.bjy.study.common.PageDto;
import com.bjy.study.dao.ClassesMapper;
import com.bjy.study.dao.MessageExamMapper;
import com.bjy.study.dto.BaseLoginUser;
import com.bjy.study.dto.req.MessageReceiver;
import com.bjy.study.dto.req.MessageReq;
import com.bjy.study.dto.req.SendExamMessageReq;
import com.bjy.study.model.*;
import com.bjy.study.service.MessageExamService;
import com.bjy.study.util.LoginUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class MessageExamServiceImpl implements MessageExamService {
    @Autowired
    MessageExamMapper messageExamMapper;
    @Autowired
    ClassesMapper classesMapper;

    @Override
    public void log(SendExamMessageReq req) {
        List<MessageExam> batchList = new ArrayList<>();
        BaseLoginUser loginUser = LoginUtils.getCurrentUser();
        for(MessageReceiver temp :req.getReceiver()){
            MessageExam ms = new MessageExam();
            ms.setClassesId(temp.getClassesId());
            ms.setClassesName(temp.getClassesName());
            ms.setGradeId(temp.getGreadeId());
            ms.setGradeName(temp.getGreadeName());
            ms.setMsg(req.getMsg());
            ms.setPhone(temp.getMobile());
            ms.setSchoolId(loginUser.getSchoolId());
            ms.setSendTime(new Date());
            ms.setStudentId(temp.getId());
            ms.setStudentName(temp.getName());
            ms.setStudentNo(temp.getStudentNo());
            ms.setUserId(loginUser.getId());
            ms.setUserName(loginUser.getName());
            ms.setExamId(req.getExamId());
            ms.setExamName(req.getExamName());
            batchList.add(ms);
        }
        if(batchList.size() > 0)messageExamMapper.insertAll(batchList);

    }

    @Override
    public List<MessageExam> list(MessageReq req) {

        MessageExamExample example = new MessageExamExample();
        MessageExamExample.Criteria cri = example.createCriteria();
        cri.andSchoolIdEqualTo(LoginUtils.getCurrentUser().getSchoolId());
        if(req.getGradeId() != null) cri.andGradeIdEqualTo(req.getGradeId());
        if(req.getClassId() != null) cri.andClassesIdEqualTo(req.getClassId());
        if(req.getExamId()!=null) cri.andExamIdEqualTo(req.getExamId());
        if(StringUtils.isNotEmpty(req.getStudentName())) {
            cri.andUserNameLikeOr(req.getStudentName());
        }
        if(!CollectionUtils.isEmpty(req.getClassList())){
            cri.andClassesIdIn(req.getClassList());
        }
        if(null!=req.getBeginTime()){
            cri.andSendTimeGreaterThanOrEqualTo(req.getBeginTime());
        }
        if(null!=req.getEndTime()){
            cri.andSendTimeLessThanOrEqualTo(req.getEndTime());

        }
        int count = messageExamMapper.countByExample(example);
        if(req.getPageDto() == null) req.setPageDto( new PageDto());
        req.getPageDto().setCount(count);
        example.setLimitStart((req.getPageDto().getPageNum() -1) * req.getPageDto().getPageSize());
        example.setLimitEnd(req.getPageDto().getPageSize());
        example.setOrderByClause(" send_time desc ");
        List<MessageExam> list = messageExamMapper.selectByExample(example);
        if(!CollectionUtils.isEmpty(list)){
          //  list.forEach(item->item.setPhone(item.getPhone().substring(0,3)+"****"+item.getPhone().substring(7, item.getPhone().length())));
            for(MessageExam info:list){
                info.setPhone(info.getPhone().substring(0,3)+"****"+info.getPhone().substring(7, info.getPhone().length()));
                Classes classes = classesMapper.selectByPrimaryKey(info.getClassesId());
                if(null!=classes){
                    info.setClassesName(classes.getClassName());
                }else {
                    info.setClassesName("未知班级");
                }
            }
        }
        return list;
    }
}
