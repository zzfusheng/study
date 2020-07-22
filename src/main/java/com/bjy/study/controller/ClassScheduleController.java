package com.bjy.study.controller;

import com.bjy.study.common.ApiResult;
import com.bjy.study.common.FileDTO;
import com.bjy.study.common.FileVO;
import com.bjy.study.dto.req.ClassScheduleReq;
import com.bjy.study.dto.req.StudentInfoDto;
import com.bjy.study.dto.req.StudentInfoListQueryReq;
import com.bjy.study.model.ClassSchedule;
import com.bjy.study.model.Classes;
import com.bjy.study.service.ClassScheduleService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;
import com.bjy.study.util.OSSPlugin;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/classSchedule")
@Slf4j
public class ClassScheduleController {

    @Value("${picture.endpoint}")
    private String endpoint;
    @Value("${picture.bucketName}")
    private String bucketName;
    @Value("${picture.picLocation}")
    private String picLocation;
    @Value("${picture.accessKeyId}")
    private String accessKeyId;
    @Value("${picture.accessKeySecret}")
    private String accessKeySecret;

    @Autowired
    private OSSPlugin ossPlugin;
    @Autowired
    ClassScheduleService classScheduleService;

    /**
     * 上传课程表
     * @param file
     * @param classId
     * @param gradeId
     * @return
     */
    @ResponseBody
    @RequestMapping("add.json")
    public ApiResult add(@RequestParam("file") MultipartFile file,@RequestParam("classId") Long classId,@RequestParam("gradeId") Long gradeId)
    {
        try {
            if(file == null ){
                ApiResultUtils.ERROR(-4, "文件不能为空。", null);
            }
            String resultUrl = "";
            //获取文件名
            String fileName = file.getOriginalFilename();
            String name=   fileName.substring(0,fileName.lastIndexOf("."));
            //获取文件后缀名
            String suffixName = fileName.substring(fileName.lastIndexOf("."));
            FileVO fv =null;
            if (file.getSize() / 1000 > 10000){//大小
                ApiResultUtils.ERROR(-1, "图片大小超过10M", null);
            }else{
                //判断上传文件格式
                String fileType = file.getContentType();
                if (fileType.equals("image/jpg") || fileType.equals("image/png") || fileType.equals("image/jpeg")) {
                    try {
                        FileDTO input = new FileDTO();
                        input.setName(fileName);
                        input.setExt(suffixName);
                        input.setStream(file.getInputStream());
                        String scene = "SCHEDULE_PHOTO_UPLOAD";
                        Map config = new HashMap<>();
                        config.put("endpoint", endpoint);
                        config.put("bucketName", bucketName);
                        config.put("picLocation",picLocation);
                        config.put("accessKeyId", accessKeyId);
                        config.put("accessKeySecret", accessKeySecret);
                         fv = ossPlugin.upload(input,scene,config);
                    } catch (Exception e) {
                        e.printStackTrace();
                        return ApiResultUtils.ERROR(-5, "图片上传失败", null);
                    }
                }else{//图片格式不正确
                    ApiResultUtils.ERROR(-3, "图片格式不正确", null);
                }
            }
          Long schoolId =   LoginUtils.getCurrentUser().getSchoolId();
            ClassSchedule req = new ClassSchedule();
            req.setSchoolId(schoolId);
            req.setClassId(classId);
            req.setGradeId(gradeId);
            req.setCreationBy(LoginUtils.getCurrentUser().getId());
            req.setPic(fv.getUrl());
            req.setPicName(name);
            req.setUpdateBy(LoginUtils.getCurrentUser().getId());
            classScheduleService.add(req);
        }catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003001, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "添加失败",null);
        }
        return ApiResultUtils.SUCCESS();
    }


    @ResponseBody
    @RequestMapping("list.json")
    public ApiResult list(@RequestBody ClassScheduleReq req)
    {
        try {
            return classScheduleService.queryList(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
    }


    @RequestMapping("/delete")
    public ApiResult delete(@RequestBody ClassSchedule req){
        try {

            classScheduleService.delete(req);
            return ApiResultUtils.SUCCESS();
        } catch (Exception e) {
            // TODO 自动生成的 catch 块
            e.printStackTrace();
            return ApiResultUtils.ERROR(1006006,StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "删除失败！",null);
        }
    }

}
