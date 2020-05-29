package com.bjy.study.controller;


import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.BehaviorTypeListQueryReq;
import com.bjy.study.model.BehaviorType;
import com.bjy.study.service.BehaviorTypeService;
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
 * 考核类型 控制层
 * @author zm
 *
 */
@Controller
@RequestMapping("/behaviorType")
@Slf4j
public class BehaviorTypeController {
	@Autowired
	private BehaviorTypeService behaviorTypeService;
	
    @ResponseBody
    @RequestMapping("add.json")
	public ApiResult add(@RequestBody BehaviorType req)
	{
        try {
            behaviorTypeService.add(req, LoginUtils.getCurrentUser().getId());
        }catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003001, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "添加失败",null);
        }
        return ApiResultUtils.SUCCESS();
	}
	
    @ResponseBody
    @RequestMapping("mod.json")
	public ApiResult mod(@RequestBody BehaviorType req)
	{
        try {
            behaviorTypeService.mod(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003002, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"修改失败",null);
        }
        return ApiResultUtils.SUCCESS();
	}
	
    @ResponseBody
    @RequestMapping("del.json")
	public ApiResult del(@RequestBody BehaviorType req)
	{
        try {
            behaviorTypeService.del(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"删除失败",null);
        }
        return ApiResultUtils.SUCCESS();
	}
	
    @ResponseBody
    @RequestMapping("detail.json")
	public ApiResult detail(@RequestBody BehaviorType req)
	{
        try {
            return   behaviorTypeService.getDetail(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003004, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
	}
	
    @ResponseBody
    @RequestMapping("list.json")
	public ApiResult list(@RequestBody BehaviorTypeListQueryReq req)
	{
        try {
            return behaviorTypeService.queryList(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
	}
	
	
    

}
