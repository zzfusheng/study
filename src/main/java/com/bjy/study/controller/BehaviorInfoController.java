package com.bjy.study.controller;


import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.BehaviorInfoDto;
import com.bjy.study.model.BehaviorInfo;
import com.bjy.study.model.BehaviorInfoListQueryReq;
import com.bjy.study.service.BehaviorInfoService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import lombok.extern.slf4j.Slf4j;
/**
 * 操行记录表 控制层
 * @author zm
 *
 */
@Controller
@RequestMapping("/behaviorInfo")
@Slf4j
public class BehaviorInfoController {
	@Autowired
	private BehaviorInfoService behaviorInfoService;
	
    @ResponseBody
    @RequestMapping("add.json")
	public ApiResult add(@RequestBody BehaviorInfoDto req)
	{
        try {
          return   behaviorInfoService.add(req, LoginUtils.getCurrentUser().getId());
        }catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003001, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "添加失败",null);
        }
	}
	
    @ResponseBody
    @RequestMapping("mod.json")
	public ApiResult mod(@RequestBody BehaviorInfo req)
	{
        try {
            behaviorInfoService.mod(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003002, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"修改失败",null);
        }
        return ApiResultUtils.SUCCESS();
	}
	
    @ResponseBody
    @RequestMapping("del.json")
	public ApiResult del(@RequestBody BehaviorInfo req)
	{
        try {
            behaviorInfoService.del(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"删除失败",null);
        }
        return ApiResultUtils.SUCCESS();
	}
	
    @ResponseBody
    @RequestMapping("detail.json")
	public ApiResult detail(@RequestBody BehaviorInfo req)
	{
        try {
            return   behaviorInfoService.getDetail(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003004, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
	}
	
    @ResponseBody
    @RequestMapping("list.json")
	public ApiResult list(@RequestBody BehaviorInfoListQueryReq req)
	{
        try {
            return behaviorInfoService.queryList(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
	}




	
}
