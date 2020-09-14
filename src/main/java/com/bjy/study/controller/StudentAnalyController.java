package com.bjy.study.controller;

import com.bjy.study.common.ApiResult;
import com.bjy.study.common.ExcelExport;
import com.bjy.study.common.FileDownLoad;
import com.bjy.study.dto.req.StudentInfoDto;
import com.bjy.study.dto.req.StudentInfoListQueryReq;
import com.bjy.study.dto.rsp.StudentAnalyDto;
import com.bjy.study.service.StudentInfoService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Sheet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/studentAnaly")
@Slf4j
public class StudentAnalyController {
    @Autowired
    StudentInfoService studentInfoService;


    @ResponseBody
    @RequestMapping("list.json")
    public ApiResult list(@RequestBody StudentInfoListQueryReq req)
    {
        try {
            return studentInfoService.queryStudentAnalyList(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
    }



    @RequestMapping("export.json")
    public ApiResult export(@RequestBody StudentInfoListQueryReq req, HttpServletRequest request, HttpServletResponse response) {
//        String json = request.getParameter("param");
//        ProductDetailResp params = JsonUtil.fromJson(json, ProductDetailResp.class);

        try {
            File file = new File(("/tmp/" + UUID.randomUUID() + ".xlsx"));
            com.bjy.study.common.ExcelExport export = new ExcelExport(1000);
            Object[] data = new Object[7];
            Sheet sheet = export.createSheet("sheet0");
            data[0] = "学校";
            data[1] = "年级";
            data[2] = "班级";
            data[3] = "男生人数";
            data[4] = "女生人数";
            data[5] = "合计人数";



            export.setData(sheet, data);

            ApiResult apiResult= studentInfoService.queryStudentAnalyList(req, LoginUtils.getCurrentUser().getId());
            if (null!=apiResult.getData()) {
                List<StudentAnalyDto> studentAnalyDtoList = (List<StudentAnalyDto>)apiResult.getData();
                for (StudentAnalyDto dto : studentAnalyDtoList) {
                    data[0] = dto.getSchoolName();
                    data[1] = dto.getClassName();
                    data[2] = dto.getGradeName();
                    data[3] = dto.getManCount();
                    data[4] = dto.getWomanCount();
                    data[5] = dto.getTotalCount();


                    export.setData(sheet, data);
                }
            }
            export.write(file);
            FileDownLoad fileDownLoad = new FileDownLoad(response);
            fileDownLoad.write(file, "学生信息统计");
            response.flushBuffer();
            if (file.exists()) {
                file.delete();
            }
        } catch (Exception e) {
            log.error("学生信息统计导出异常", e);
            return ApiResultUtils.ERROR(-1,"学生信息统计导出异常",null);
        }
        return  ApiResultUtils.SUCCESS();
    }


}
