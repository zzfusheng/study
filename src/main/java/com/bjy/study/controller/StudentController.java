package com.bjy.study.controller;


import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.StudentInfoDto;
import com.bjy.study.dto.req.StudentInfoListQueryReq;
import com.bjy.study.model.StudentInfo;
import com.bjy.study.service.StudentInfoService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/student")
public class StudentController {

    @Autowired
    StudentInfoService studentInfoService;
    @ResponseBody
    @RequestMapping("add.json")
    public ApiResult add(@RequestBody StudentInfoDto req)
    {
        try {
            studentInfoService.add(req, LoginUtils.getCurrentUser().getId());
        }catch (Exception e) {
            // TODO 自动生成的 catch 块
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003001, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "添加失败",null);
        }
        return ApiResultUtils.SUCCESS();
    }

    @ResponseBody
    @RequestMapping("mod.json")
    public ApiResult mod(@RequestBody StudentInfoDto req)
    {
        try {
            studentInfoService.mod(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            // TODO 自动生成的 catch 块
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003002, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"修改失败",null);
        }
        return ApiResultUtils.SUCCESS();
    }

    @ResponseBody
    @RequestMapping("del.json")
    public ApiResult del(@RequestBody StudentInfo req)
    {
        try {
        studentInfoService.del(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            // TODO 自动生成的 catch 块
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"删除失败",null);
        }
        return ApiResultUtils.SUCCESS();
    }

    @ResponseBody
    @RequestMapping("detail.json")
    public ApiResult detail(@RequestBody StudentInfo req)
    {
        try {
           return   studentInfoService.getDetail(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            // TODO 自动生成的 catch 块
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003004, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
    }

    @ResponseBody
    @RequestMapping("list.json")
    public ApiResult list(@RequestBody StudentInfoListQueryReq req)
    {
        try {
            return studentInfoService.queryList(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            // TODO 自动生成的 catch 块
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
    }


}
