package com.bjy.study.controller;


import com.bjy.study.common.ApiResult;
import com.bjy.study.common.FileDTO;
import com.bjy.study.common.FileVO;
import com.bjy.study.dto.req.StudentClassDTO;
import com.bjy.study.dto.req.StudentInfoDto;
import com.bjy.study.dto.req.StudentInfoListQueryReq;
import com.bjy.study.dto.rsp.TeacherImageResult;
import com.bjy.study.model.StudentInfo;
import com.bjy.study.model.StudentInfoExample;
import com.bjy.study.model.Teacher;
import com.bjy.study.service.StudentInfoService;
import com.bjy.study.util.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/student")
@Slf4j
public class StudentController {

    @Autowired
    StudentInfoService studentInfoService;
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
    @ResponseBody
    @RequestMapping("add.json")
    public ApiResult add(@RequestBody StudentInfoDto req)
    {
        try {
            return  studentInfoService.add(req, LoginUtils.getCurrentUser().getId());
        }catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003001, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() : "添加失败",null);
        }
    }

    @ResponseBody
    @RequestMapping("mod.json")
    public ApiResult mod(@RequestBody StudentInfoDto req)
    {
        try {
           return studentInfoService.mod(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003002, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"修改失败",null);
        }
    }

    @ResponseBody
    @RequestMapping("del.json")
    public ApiResult del(@RequestBody StudentInfo req)
    {
        try {
        studentInfoService.del(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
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
    public ApiResult upload(@RequestParam("file") MultipartFile file ,@RequestParam("procType") Integer procType) {
//        ,@RequestParam("id") Long id
        Long operatorId = LoginUtils.getCurrentUser().getId();


       return studentInfoService.proc(file, operatorId,procType);
    }


    /**
     * 信息导入
     *
     */
    @RequestMapping("/parentUpload.json")
    @ResponseBody
    public ApiResult parentUpload(@RequestParam("file") MultipartFile file) {
//        ,@RequestParam("id") Long id
        Long operatorId = LoginUtils.getCurrentUser().getId();


        return studentInfoService.procParent(file, operatorId);
    }




    /**
     * 学生信息下载模版(废弃)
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
//           String rootPath = request.getSession().getServletContext()
//                   .getRealPath("/");
           String excelPath = "/Users/zhuqiang/Desktop/test.xls";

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

        return ApiResultUtils.SUCCESS(response,null);
    }


    @RequestMapping(value = "/changeStudentClass.json")
    @ResponseBody
    public ApiResult changeStudentClass(@RequestBody StudentClassDTO req) {

        return  studentInfoService.changeStudentClass(req);

    }

    /**
     * 头像入库
     * @param files
     * @return
     */
    @ResponseBody
    @RequestMapping(value = "/imgImport.json")
    public ApiResult imgImport(@RequestParam("files") MultipartFile[] files,@RequestParam("classId") Long classId,@RequestParam("gradeId") Long gradeId){
        Long operatorId = LoginUtils.getCurrentUser().getId();
        TeacherImageResult result = new TeacherImageResult();
        System.out.println("上传的图片数："+files.length);
        result.setTotal(files.length);
        Map<String,String> successFiles = new HashMap<>();
        Map<String,String> failFiles = new HashMap<>();
        for (MultipartFile file : files) {    //循环保存文件获取文件名
            //
            String fileName = file.getOriginalFilename();
            //获取文件后缀名
            String suffixName = fileName.substring(fileName.lastIndexOf("."));
            if (file.getSize() / 1000 > 10000){//大小
                failFiles.put(fileName, "图片大小超过10M");
            }else{
                //判断上传文件格式
                String fileType = file.getContentType();
                if (fileType.equals("image/jpg") || fileType.equals("image/png") || fileType.equals("image/jpeg")) {
                    try {
                     String name=   fileName.substring(0,fileName.lastIndexOf("."));
                        StudentInfoListQueryReq req=new StudentInfoListQueryReq();
                        req.setStudentQuery(name);
                        req.setClassId(classId);
                        req.setGradeId(gradeId);
                      List<StudentInfo> infoList= studentInfoService.queryStudentByName(req);
                   if(CollectionUtils.isEmpty(infoList)){
                       failFiles.put(fileName, "该学生不在该班级");
                       continue;
                   }
                        FileDTO input = new FileDTO();
                        input.setName(fileName);
                        input.setExt(suffixName);
                        input.setStream(file.getInputStream());
                        String scene = "STUDENT_PHOTO_UPLOAD";
                        Map config = new HashMap<>();
                        config.put("endpoint", endpoint);
                        config.put("bucketName", bucketName);
                        config.put("picLocation",picLocation);
                        config.put("accessKeyId", accessKeyId);
                        config.put("accessKeySecret", accessKeySecret);
                        FileVO fv = ossPlugin.upload(input,scene,config);
                        successFiles.put(fileName.substring(0,fileName.lastIndexOf(".")), fv.getUrl());
                    } catch (Exception e) {
                        // TODO 自动生成的 catch 块
                        e.printStackTrace();
                        failFiles.put(fileName, "图片上传失败");
                    }
                }else{//图片格式不正确
                    failFiles.put(fileName, "图片格式不正确");
                }
            }
        }
        result.setSuccess(successFiles.size());
        result.setFail(failFiles.size());
        result.setFailDetail(failFiles);

        //头像入库
        studentInfoService.updatePhotos(successFiles,classId,gradeId);

        return ApiResultUtils.SUCCESS(result,null);
    }

    /**
     * 编辑上传头像
     * @param file
     * @param id
     * @return
     */
    @ResponseBody
    @RequestMapping(value = {"/imgUpload.json","imgUpload.m"})
    public ApiResult imgUpload(@RequestParam("file") MultipartFile file){
        if(file == null ){
            ApiResultUtils.ERROR(-4, "文件不能为空。", null);
        }
        String resultUrl = "";
        //获取文件名
        String fileName = file.getOriginalFilename();
        //获取文件后缀名
        String suffixName = fileName.substring(fileName.lastIndexOf("."));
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
                    String scene = "STUDENT_PHOTO_UPLOAD";
                    Map config = new HashMap<>();
                    config.put("endpoint", endpoint);
                    config.put("bucketName", bucketName);
                    config.put("picLocation",picLocation);
                    config.put("accessKeyId", accessKeyId);
                    config.put("accessKeySecret", accessKeySecret);
                    FileVO fv = ossPlugin.upload(input,scene,config);
                    return ApiResultUtils.SUCCESS(fv,null);
                } catch (Exception e) {
                    e.printStackTrace();
                    return ApiResultUtils.ERROR(-5, "图片上传失败", null);
                }
            }else{//图片格式不正确
                ApiResultUtils.ERROR(-3, "图片格式不正确", null);
            }
        }

        return ApiResultUtils.SUCCESS(resultUrl,null);
    }

    @RequestMapping("test.json")
    @ResponseBody
    public ApiResult test(){
Map<String,String>  map = new HashMap<>();
map.put("1","student/photo/1/22ae9c6b-b0b2-4065-a931-d8cb000ed668.jpeg");
map.put("2","student/photo/1/01ca3485-2bd1-40bf-ab59-f7bb3dccb99c.jpg");
map.put("4","student/photo/1/0f39f5f8-5ac6-4f1b-a948-e4ccc61c97cb.jpg");
       // studentInfoService.updatePhotos(map);

        return  ApiResultUtils.SUCCESS();
    }

    /**
     * 学生信年级班级list
     * @param req
     * @return
     */
    @ResponseBody
    @RequestMapping("studentList.json")
    public ApiResult studentList(@RequestBody StudentInfoListQueryReq req)
    {
        try {
            return studentInfoService.studentList(req, LoginUtils.getCurrentUser().getId());
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResultUtils.ERROR(1003003, StringUtils.isNotEmpty(e.getMessage())? e.getMessage() :"查询失败",null);
        }
    }

    public  static void  main(String[] args){
        System.out.println(CryptoUtil.encode("202020")) ;

//        String date="2020/04/05";
//        if(StringUtils.isNotBlank(date)){
//            if(!("/").equals(date.substring(4,5))||!("/").equals(date.substring(7,8))){
//                System.out.println(date.substring(4,5));
//                System.out.println(date.substring(7,8));
//                System.out.println("不符合");
//            }else{
//                //Date birth=DateUtil.getStrToDate("yyyy-MM-dd", date);
//                System.out.println(date.substring(4,5));
//                System.out.println(date.substring(7,8));
//                System.out.println("符合");
//            }
//
//        }
    }

}
