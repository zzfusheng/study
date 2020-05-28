package com.bjy.study.controller;


import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.StudentClassDTO;
import com.bjy.study.dto.req.StudentInfoDto;
import com.bjy.study.dto.req.StudentInfoListQueryReq;
import com.bjy.study.model.StudentInfo;
import com.bjy.study.service.StudentInfoService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;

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

    /**
     * 信息导入
     *
     */
    @RequestMapping("/upload.json")
    @ResponseBody
    public ApiResult upload(HttpServletRequest request) {
        Long operatorId = LoginUtils.getCurrentUser().getId();

        MultipartHttpServletRequest mRequest = (MultipartHttpServletRequest) request;

       return studentInfoService.proc(mRequest.getFile("file"), operatorId);
    }

    /**
     * 学生信息下载模版
     * @param request
     * @param response
     * @return
     * @throws IOException
     */

    @RequestMapping("/download.json")
    @ResponseBody
    public ApiResult download(HttpServletRequest request,
                              HttpServletResponse response)throws IOException {
        OutputStream out = null;
        FileInputStream in = null;
       try {
        String fileName="学生信息下载模版";
           // 读取模板
           String excelPath = request.getSession().getServletContext()
                   .getRealPath("/Excel/tempalte.xls");

           fileName = URLEncoder.encode(fileName, "UTF-8");

           response.reset();
           // 追加时间
           response.addHeader("Content-Disposition", "attachment;filename="
                   + fileName  + ".xls");
           response.setContentType("application/octet-stream;charset=UTF-8");

           out = response.getOutputStream();
           in = new FileInputStream(excelPath);

           byte[] b = new byte[1024];
           int len;

           while ((len = in.read(b)) > 0) {
               response.getOutputStream().write(b, 0, len);
           }
           out.flush();

       }catch (Exception e){
            e.printStackTrace();
       }finally {
           if (null != in) {
               in.close();
               in = null;
           }
           if (null != out) {
               out.close();
               out = null;
           }

       }

        return ApiResultUtils.SUCCESS();
    }


    @RequestMapping(value = "/changeStudentClass")
    @ResponseBody
    public ApiResult changeStudentClass(@RequestBody StudentClassDTO req) {

        return  studentInfoService.changeStudentClass(req);

    }
}
