package com.bjy.study.controller;


import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.ExamAddReq;
import com.bjy.study.dto.req.ExamListQueryReq;
import com.bjy.study.model.Exam;
import com.bjy.study.service.ExamService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
/**
 * 考试信息 控制层
 * @author zm
 *
 */
@Controller
@RequestMapping("/exam")
@Slf4j
public class ExamController {
	@Autowired
	private ExamService examService;
	
    @ResponseBody
    @RequestMapping("add.json")
	public ApiResult add(@RequestBody ExamAddReq req)
	{
        try {
           return examService.add(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1002001, "添加失败",null);
        }
	}
	
    @ResponseBody
    @RequestMapping("mod.json")
	public ApiResult mod(@RequestBody ExamAddReq req)
	{
        try {
           return examService.mod(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1002002, "更新失败",null);
        }
	}
	
    @ResponseBody
    @RequestMapping("del.json")
	public ApiResult del(@RequestBody Exam req)
	{
        try {
            return examService.del(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"删除失败",null);
        }
	}
	
    @ResponseBody
    @RequestMapping("detail.json")
	public ApiResult detail(@RequestBody Exam req)
	{
        try {
            return   examService.getDetail(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003004, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
	}
	
    @ResponseBody
    @RequestMapping("list.json")
	public ApiResult list(@RequestBody ExamListQueryReq req)
	{
        try {
            return examService.queryList(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
	}



    @ResponseBody
    @RequestMapping("search.json")
    public ApiResult searchList(@RequestBody ExamListQueryReq req)
    {
        try {
            return examService.searchList(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
    }


    /**
     * 家长端搜索
     * @param req
     * @return
     */
    @ResponseBody
    @RequestMapping("searchByName.json")
    public ApiResult searchByName(@RequestBody ExamListQueryReq req)
    {
        try {
            return examService.searchByNameList(req);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
    }



}
