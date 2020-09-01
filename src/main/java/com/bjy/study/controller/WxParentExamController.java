package com.bjy.study.controller;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.*;
import com.bjy.study.dto.rsp.ProductDetailResp;
import com.bjy.study.model.BehaviorInfoListQueryReq;
import com.bjy.study.model.ExamStudentScore;
import com.bjy.study.service.*;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
@RequestMapping("/wx/parentExam")
@Slf4j
public class WxParentExamController {
    @Autowired
    private ExamStudentScoreService examStudentScoreService;

    @Autowired
    private ExamService examService;
    @Autowired
    private BehaviorInfoService behaviorInfoService;


    @Autowired
    ClassScheduleService classScheduleService;
    @Autowired
    StudentInfoService studentInfoService;
    @Autowired
    ProductDetailService productDetailService;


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


    /**
     * 家长端搜索
     * @param req
     * @return
     */
    @ResponseBody
    @RequestMapping("searchExamByName.json")
    public ApiResult searchExamByName(@RequestBody ExamStudentScore req)
    {
        try {
            return examService.searchExamByNameList(req);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
    }


    @ResponseBody
    @RequestMapping("behaviorInfolist.json")
    public ApiResult behaviorInfolist(@RequestBody BehaviorInfoListQueryReq req)
    {
        try {
            return behaviorInfoService.behaviorInfolist(req, LoginUtils.getParentCurrentUser().getParent().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
    }




    @ResponseBody
    @RequestMapping("classSchedule.json")
    public ApiResult classSchedule()
    {
        try {
            return classScheduleService.classScheduleDetail();
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
    }



    @ResponseBody
    @RequestMapping("list.json")
    public ApiResult list(@RequestBody ProductDetailReq req) {
        List<ProductDetailResp> detailList =productDetailService.queryMobileList(req);
        return ApiResultUtils.SUCCESS(detailList,req.getPageDto());
    }




}
