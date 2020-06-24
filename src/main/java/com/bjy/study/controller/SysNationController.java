package com.bjy.study.controller;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.StudentInfoListQueryReq;
import com.bjy.study.model.SysNation;
import com.bjy.study.service.SysNationService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sysNation")
@Slf4j
public class SysNationController {
    @Autowired
    SysNationService sysNationService;
    @ResponseBody
    @RequestMapping("list.json")
    public ApiResult list(@RequestBody StudentInfoListQueryReq req)
    {
        try {
            return sysNationService.queryList(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
    }

}
