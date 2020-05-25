package com.bjy.study.service;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.AreaDto;

public interface AreaService {
    ApiResult queryList(AreaDto dto);
}
