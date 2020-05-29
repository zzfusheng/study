package com.bjy.study.controller;


import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.bjy.study.common.ApiResult;
import com.bjy.study.model.BehaviorDetail;
import com.bjy.study.model.BehaviorDetailListQueryReq;
import com.bjy.study.service.BehaviorDetailService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
/**
 * 考核明细 控制层
 * @author zm
 *
 */
@Controller
@RequestMapping("/behaviorDetail")
@Slf4j
public class BehaviorDetailController {
	@Autowired
	private BehaviorDetailService behaviorDetailService;
	
    @ResponseBody
    @RequestMapping("add.json")
	public ApiResult add(@RequestBody BehaviorDetail req)
	{
        try {
            behaviorDetailService.add(req, LoginUtils.getCurrentUser().getId());
        }catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003001, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "添加失败",null);
        }
        return ApiResultUtils.SUCCESS();
	}
	
    @ResponseBody
    @RequestMapping("mod.json")
	public ApiResult mod(@RequestBody BehaviorDetail req)
	{
        try {
            behaviorDetailService.mod(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003002, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"修改失败",null);
        }
        return ApiResultUtils.SUCCESS();
	}
	
    @ResponseBody
    @RequestMapping("del.json")
	public ApiResult del(@RequestBody BehaviorDetail req)
	{
        try {
            behaviorDetailService.del(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"删除失败",null);
        }
        return ApiResultUtils.SUCCESS();
	}
	
    @ResponseBody
    @RequestMapping("detail.json")
	public ApiResult detail(@RequestBody BehaviorDetail req)
	{
        try {
            return   behaviorDetailService.getDetail(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003004, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
	}
	
    @ResponseBody
    @RequestMapping("list.json")
	public ApiResult list(@RequestBody BehaviorDetailListQueryReq req)
	{
        try {
            return behaviorDetailService.queryList(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
	}
	
	

}
