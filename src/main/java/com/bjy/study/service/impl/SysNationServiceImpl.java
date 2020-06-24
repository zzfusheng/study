package com.bjy.study.service.impl;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dao.SysNationMapper;
import com.bjy.study.dto.req.StudentInfoListQueryReq;
import com.bjy.study.model.SysNation;
import com.bjy.study.model.SysNationExample;
import com.bjy.study.service.SysNationService;
import com.bjy.study.util.ApiResultUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class SysNationServiceImpl implements SysNationService {
    @Autowired
    SysNationMapper sysNationMapper;
    @Override
    public ApiResult queryList(StudentInfoListQueryReq req, Long id) {
        SysNationExample sysNationExample = new SysNationExample();
        SysNationExample.Criteria criteria = sysNationExample.createCriteria();
        if(StringUtils.isNotBlank(req.getStudentQuery())){
            criteria.andNationLike(req.getStudentQuery());
        }
       List<SysNation> list =  sysNationMapper.selectByExample(sysNationExample);
        return ApiResultUtils.SUCCESS(list,null);
    }
}
