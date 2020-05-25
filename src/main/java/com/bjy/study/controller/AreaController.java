package com.bjy.study.controller;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.AreaDto;
import com.bjy.study.service.AreaService;
import com.bjy.study.util.ApiResultUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/area")
public class AreaController {
    @Autowired
   private AreaService areaService;

    @RequestMapping("/list")
    public ApiResult queryList(@RequestBody AreaDto dto){
        try {
            return areaService.queryList(dto);
        } catch (Exception e) {
            // TODO 自动生成的 catch 块
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003001, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "添加失败",null);
        }

    }
}
