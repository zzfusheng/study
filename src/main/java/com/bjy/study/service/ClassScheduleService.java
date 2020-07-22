package com.bjy.study.service;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.ClassScheduleReq;
import com.bjy.study.model.ClassSchedule;

public interface ClassScheduleService {

    ApiResult add(ClassSchedule req);

    ApiResult queryList(ClassScheduleReq req, Long id);

    void delete(ClassSchedule req);

    ApiResult classScheduleDetail();
}
