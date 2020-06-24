package com.bjy.study.service;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.StudentInfoListQueryReq;

public interface SysNationService {

    ApiResult queryList(StudentInfoListQueryReq req, Long id);
}
