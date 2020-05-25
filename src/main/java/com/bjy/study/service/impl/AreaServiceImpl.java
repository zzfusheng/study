package com.bjy.study.service.impl;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dao.CityMapper;
import com.bjy.study.dto.req.AreaDto;
import com.bjy.study.dto.rsp.IdAndNameDto;
import com.bjy.study.service.AreaService;
import com.bjy.study.util.ApiResultUtils;
import com.google.common.base.Preconditions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;

@Service
public class AreaServiceImpl implements AreaService {
    @Autowired
    CityMapper cityMapper;
    @Override
    public ApiResult queryList(AreaDto dto) {
        Preconditions.checkArgument(null != dto.getLevel(), "请求省市区级别不能为空");
        List<IdAndNameDto> areaDtoList= cityMapper.queryAreaList(dto);

        return ApiResultUtils.SUCCESS(areaDtoList, null);
    }
}
