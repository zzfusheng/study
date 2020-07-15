package com.bjy.study.controller;


import com.alibaba.fastjson.JSON;
import com.bjy.study.common.ApiResult;
import com.bjy.study.common.ExcelExport;
import com.bjy.study.dto.req.ExamMoblieListReq;
import com.bjy.study.dto.req.ExamStudentScoreListQueryReq;
import com.bjy.study.dto.req.MessageExamReq;
import com.bjy.study.dto.req.SendExamMessageReq;
import com.bjy.study.model.ExamStudentScore;
import com.bjy.study.service.ExamStudentScoreService;
import com.bjy.study.service.MessageService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.util.List;
import java.util.UUID;

/**
 *  控制层
 * @author zq
 *
 */
@Controller
@RequestMapping("/examStudentScore")
@Slf4j
public class ExamStudentScoreController {
	@Autowired
	private ExamStudentScoreService examStudentScoreService;

    @ResponseBody
    @RequestMapping("add.json")
	public ApiResult add(@RequestBody ExamStudentScore req)
	{
        try {
            examStudentScoreService.add(req, LoginUtils.getCurrentUser().getId());
        }catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003001, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "添加失败",null);
        }
        return ApiResultUtils.SUCCESS();
	}
	
    @ResponseBody
    @RequestMapping("mod.json")
	public ApiResult mod(@RequestBody ExamStudentScore req)
	{
        try {
            examStudentScoreService.mod(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003002, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"修改失败",null);
        }
        return ApiResultUtils.SUCCESS();
	}
	
    @ResponseBody
    @RequestMapping("del.json")
	public ApiResult del(@RequestBody ExamStudentScore req)
	{
        try {
            examStudentScoreService.del(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"删除失败",null);
        }
        return ApiResultUtils.SUCCESS();
	}
	
    @ResponseBody
    @RequestMapping("detail.json")
	public ApiResult detail(@RequestBody ExamStudentScore req)
	{
        try {
            return   examStudentScoreService.getDetail(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003004, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
	}
	
    @ResponseBody
    @RequestMapping("list.json")
	public ApiResult list(@RequestBody ExamStudentScoreListQueryReq req)
	{
        try {
            return examStudentScoreService.queryList(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
	}

    @ResponseBody
    @RequestMapping("export.json")
    public ApiResult export(HttpServletRequest request, HttpServletResponse response)
    {
        try {
            String json = request.getParameter("param");
            ExamStudentScoreListQueryReq params =  JSON.parseObject(json, ExamStudentScoreListQueryReq.class);
            return examStudentScoreService.exportList(params, LoginUtils.getCurrentUser().getId(),response);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
    }


    /**
     * 信息导入
     *
     */
    @RequestMapping("/upload.json")
    @ResponseBody
    public ApiResult upload(@RequestParam(value = "file",required = true) MultipartFile file,HttpServletRequest request) {
        //,HttpServletRequest request

        Long operatorId = LoginUtils.getCurrentUser().getId();

        String examId= request.getParameter("examId");
//        String classId = request.getParameter("classId");
//        String gradeId = request.getParameter("gradeId");
       // String procType = request.getParameter("procType");

//        String examId= "1";
//        String classId = "1";
//        String gradeId = "1";
//        String procType = "1";

        return examStudentScoreService.proc(file, examId,operatorId);
    }


    /**
     * 信息导入
     *
     */
    @RequestMapping("/uploadAllExam.json")
    @ResponseBody
    public ApiResult uploadAllExam(@RequestParam(value = "file",required = true) MultipartFile file,HttpServletRequest request) {
        //,HttpServletRequest request

        Long operatorId = LoginUtils.getCurrentUser().getId();

        String examId= request.getParameter("examId");



        return examStudentScoreService.procAll(file, examId,operatorId);
    }


    /**
     * 成绩短信发送
     *
     */
    @RequestMapping("/sendMessage.json")
    @ResponseBody
    public ApiResult sendMessage(@RequestBody List<SendExamMessageReq> req) {
        //,HttpServletRequest request

        Long operatorId = LoginUtils.getCurrentUser().getId();


        return examStudentScoreService.sendExamMessage(req,operatorId);
    }


    @ResponseBody
    @RequestMapping("messageList.json")
    public ApiResult messageList(@RequestBody ExamStudentScoreListQueryReq req)
    {
        try {
            return examStudentScoreService.messageList(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
    }


    /**
     * 家长端单次成绩分析
     * @param req
     * @return
     */
    @ResponseBody
    @RequestMapping("analyseList.json")
    public ApiResult analyseList(@RequestBody ExamStudentScoreListQueryReq req)
    {
        try {
            return examStudentScoreService.queryanalyseList(req, LoginUtils.getParentCurrentUser().getParent().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
    }


    /**
     * 家长端成绩列表
     * @param req
     * @return
     */
    @ResponseBody
    @RequestMapping("examMobileList.json")
    public ApiResult examMobileList(@RequestBody ExamMoblieListReq req)
    {
        try {
            return examStudentScoreService.queryExamMobileList(req, LoginUtils.getParentCurrentUser().getParent().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
    }


    /**
     * 家长端成绩历史分析列表
     * @param req
     * @return
     */
    @ResponseBody
    @RequestMapping("historyExamMobileList.json")
    public ApiResult historyExamMobileList(@RequestBody ExamMoblieListReq req)
    {
        try {
            return examStudentScoreService.historyExamMobileList(req,LoginUtils.getParentCurrentUser().getParent().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
    }


}
