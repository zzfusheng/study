package com.bjy.study.service.impl;

import java.io.ByteArrayInputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.bjy.study.dto.rsp.CheckStudentResp;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.bjy.study.common.Conf;
import com.bjy.study.common.FileDTO;
import com.bjy.study.common.FileVO;
import com.bjy.study.common.PageDto;
import com.bjy.study.dao.CheckStudentMapper;
import com.bjy.study.dao.CheckStudentPhotoMapper;
import com.bjy.study.dao.ParentMapper;
import com.bjy.study.dao.StudentInfoMapper;
import com.bjy.study.dto.req.CheckStudentDetailReq;
import com.bjy.study.dto.req.CheckStudentListReq;
import com.bjy.study.dto.rsp.CheckStudentListRsp;
import com.bjy.study.model.CheckStudent;
import com.bjy.study.model.CheckStudentExample;
import com.bjy.study.model.CheckStudentPhoto;
import com.bjy.study.model.CheckStudentPhotoExample;
import com.bjy.study.model.Device;
import com.bjy.study.model.Parent;
import com.bjy.study.model.ParentExample;
import com.bjy.study.model.StudentInfo;
import com.bjy.study.model.StudentInfoExample;
import com.bjy.study.model.StudentLeave;
import com.bjy.study.service.CheckStudentService;
import com.bjy.study.service.DeviceService;
import com.bjy.study.service.MessageService;
import com.bjy.study.service.ModelMessageService;
import com.bjy.study.util.LoginUtils;
import com.bjy.study.util.OSSPlugin;
import com.sun.org.apache.xerces.internal.impl.dv.util.Base64;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@PropertySource(value = {"classpath:application.properties"})
public class CheckStudentServiceImpl implements CheckStudentService{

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
	
	private Integer CHECK_MESSAGE_TYPE=1;// 1 微信  2 短信  3 微信+短信
	
	
	private Integer CHECK_TYPE=1;// 1 记录每次打开  2时间段考勤
	
	private static final SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMddHHmmssSSS");
	
	private static final SimpleDateFormat formater = new SimpleDateFormat("yyyyMMdd");
	
	private static final SimpleDateFormat fmtHHmm = new SimpleDateFormat("HHmm");
	
	private static final SimpleDateFormat fmtCheck = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
	
	@Autowired
	private CheckStudentMapper checkStudentMapper;
	
	@Autowired
	private ParentMapper parentMapper;
	
	@Autowired
	private CheckStudentPhotoMapper checkStudentPhotoMapper;
	
	@Autowired
	private OSSPlugin ossPlugin;
	
	@Autowired
	 private ModelMessageService  modelMessageService;
	
	@Autowired
	private MessageService messageService;
	
	@Autowired
	private StudentInfoMapper studentInfoMapper;
	
	@Autowired
	private DeviceService deviceService;
	
	private static final SimpleDateFormat sdfYYYYMMDD = new SimpleDateFormat("yyyyMMdd");
	

	@Async
	@Override
	public void addCheck(StringBuffer sb) {
		log.info(sb.toString());
		//组装请求
		JSONObject jsonObject = JSON.parseObject(sb.toString());
		JSONObject dataObj = jsonObject.getJSONObject("Data");
		if(dataObj == null){ 
			log.info("data obj is null");
			return; 
		}
		JSONObject compareObj = dataObj.getJSONObject("CompareInfo");
		if(compareObj == null){
			log.info("compareObj is null");
			return; 
		}
		JSONObject personInfo = compareObj.getJSONObject("PersonInfo");
		if(personInfo == null){
			log.info("personInfo is null");
			return ; 
		}
		String personId = personInfo.getString("PersonId");
		if(StringUtils.isEmpty(personId)){
			log.info("personId is null");
			return ; 
		}
		JSONObject personExtension = personInfo.getJSONObject("PersonExtension");
		
		JSONObject device = dataObj.getJSONObject("DeviceInfo");
		if(device == null){
			log.info("device is null");
			return;
		}
		String UUID = device.getString("DeviceUUID");
		
		if(personExtension.getString("PersonData1") == null 
				|| personExtension.getString("PersonData2") == null
				|| personId == null
				|| UUID == null){
			log.info(" UUID or personId or PersonData2 or PersonData1  is null");
			return;
		}
		List<Device> deviceList = deviceService.list(Long.parseLong(personExtension.getString("PersonData1")));
		
		Map<String,Device> mapDevice = deviceList.stream().collect(Collectors.toMap( e -> e.getDeviceUuid(), e -> e));		
		if(!mapDevice.containsKey(UUID)){
			log.info("data:"+JSON.toJSONString(mapDevice)+"uuid:"+UUID+" 上传设备未加入管理");
			return;
		}
		
		CheckStudent checkStudent = new CheckStudent();
		//checkStudent.setCheckDate(sdfYYYYMMDD.format(new Date()));
		checkStudent.setCheckTime(compareObj.getDate("CompareTime"));
		//checkDate与考勤时间一致
        checkStudent.setCheckDate(sdfYYYYMMDD.format(compareObj.getDate("CompareTime")));
		checkStudent.setStudentId(Long.parseLong(personId));
		StudentInfo tempStu = studentInfoMapper.selectByPrimaryKey(checkStudent.getStudentId());
		if(tempStu == null){
			log.info("学生信息不存在！");
			return;
		}
		checkStudent.setClassId(tempStu.getClassId());
		checkStudent.setSchoolId(Long.parseLong(personExtension.getString("PersonData1")));
		checkStudent.setStudentName(personInfo.getString("PersonName"));
		
		//图片
		String pic = dataObj.getJSONObject("CaptureInfo").getString("FacePicture");
		byte[] picByte = Base64.decode(pic);
		//上传图片
		String url;
		try {
			url = uploadImg(picByte);
		} catch (Exception e1) {
			log.info("图片上传失败");
			url="";
		}
		checkStudent.setCheckPhoto(url);
		//获取抓拍设备
		Device photoDevice = mapDevice.get(UUID);
		checkStudent.setDeviceId(photoDevice.getDeviceId());
		checkStudent.setDeviceUuid(photoDevice.getDeviceUuid());
		checkStudent.setDeviceName(photoDevice.getName());
		checkStudent.setType(photoDevice.getInOrOut());
		if(CHECK_TYPE == 2){//时间段考勤
			
		}else{
			try {
				//  消息发送
				if(CHECK_MESSAGE_TYPE == null || CHECK_MESSAGE_TYPE.intValue() == 1 || CHECK_MESSAGE_TYPE.intValue() == 3){//微信
					modelMessageService.sendStudentCheck(checkStudent,photoDevice);
				}
				if(CHECK_MESSAGE_TYPE.intValue() == 2 || CHECK_MESSAGE_TYPE.intValue() == 3){//短信
					String message = "";
					String phone="";
					if(photoDevice.getInOrOut() ==1){//进校
						//家长您好，您的孩子%s在%s%s，如有问题，请尽快联系学校及老师。"
						message = String.format(Conf.IN_OR_OUT_MESSAGE, checkStudent.getStudentName(),fmtCheck.format(checkStudent.getCheckTime()),"进校");
					}else{//出校
						message = String.format(Conf.IN_OR_OUT_MESSAGE, checkStudent.getStudentName(),fmtCheck.format(checkStudent.getCheckTime()),"离校");
					}
					ParentExample example = new ParentExample();
					ParentExample.Criteria cri = example.createCriteria();
					cri.andStudentIdEqualTo(checkStudent.getStudentId());
					List<Parent> list = parentMapper.selectByExample(example);
					if(list == null || list.size() <1) return;
					for(Parent temp : list){
						if(StringUtils.isNotEmpty(temp.getTel())){
							phone = temp.getTel();
							messageService.sendCode(phone,message);
						}
					}
				}
				checkStudent.setType(CHECK_MESSAGE_TYPE);
				checkStudent.setCondition(photoDevice.getInOrOut());
				checkStudentMapper.insert(checkStudent);
			} catch (Exception e) {
				// TODO 自动生成的 catch 块
				e.printStackTrace();
				checkStudent.setType(CHECK_MESSAGE_TYPE);
				checkStudent.setCondition(photoDevice.getInOrOut());
				checkStudentMapper.insert(checkStudent);
			}
		}
		
	}

	@Override
	public void insertPhoto(Long id, MultipartFile file) throws Exception {
		CheckStudentPhotoExample example = new CheckStudentPhotoExample();
		CheckStudentPhotoExample.Criteria cri = example.createCriteria();
		cri.andStudentIdEqualTo(id);
		List<CheckStudentPhoto> cspList = checkStudentPhotoMapper.selectByExample(example);
		if(cspList != null && cspList.size() > 0) {
			updatePhoto(id,file);
			return;
		}
		
		//获取文件名
        String fileName = file.getOriginalFilename();
        //获取文件后缀名
        String suffixName = fileName.substring(fileName.lastIndexOf(".")+1);
		FileDTO input = new FileDTO();
        input.setName(fileName);
        input.setExt(suffixName);
        input.setStream(file.getInputStream());
        String scene = "CHECK_PHOTO_UPLOAD";
        Map config = new HashMap<>();
		config.put("endpoint", endpoint);
		config.put("bucketName", bucketName);
		config.put("picLocation",picLocation);
		config.put("accessKeyId", accessKeyId);
		config.put("accessKeySecret", accessKeySecret);
		FileVO fv = ossPlugin.upload(input,scene,config);
		
		CheckStudentPhoto record = new CheckStudentPhoto();
		record.setPicUrl(fv.getUrl());
		record.setStudentId(id);
		checkStudentPhotoMapper.insert(record);
		
	}

	@Override
	public List<CheckStudentPhoto> selectPhotoList(List<Long> ids) {
		CheckStudentPhotoExample example = new CheckStudentPhotoExample();
		CheckStudentPhotoExample.Criteria cri = example.createCriteria();
		cri.andStudentIdIn(ids);
		return checkStudentPhotoMapper.selectByExample(example);
	}

	@Override
	public void updatePhoto(Long id, MultipartFile file) throws Exception{
		//获取文件名
        String fileName = file.getOriginalFilename();
        //获取文件后缀名
        String suffixName = fileName.substring(fileName.lastIndexOf(".")+1);
		FileDTO input = new FileDTO();
        input.setName(fileName);
        input.setExt(suffixName);
        input.setStream(file.getInputStream());
        String scene = "CHECK_PHOTO_UPLOAD";
        Map config = new HashMap<>();
		config.put("endpoint", endpoint);
		config.put("bucketName", bucketName);
		config.put("picLocation",picLocation);
		config.put("accessKeyId", accessKeyId);
		config.put("accessKeySecret", accessKeySecret);
		FileVO fv = ossPlugin.upload(input,scene,config);
		
		checkStudentPhotoMapper.updateByStudentId(id,fv.getUrl());
		
	}

	@Override
	public void delete(Long studentId) {
		CheckStudentPhotoExample example = new CheckStudentPhotoExample();
		CheckStudentPhotoExample.Criteria cri = example.createCriteria();
		cri.andStudentIdEqualTo(studentId);
		checkStudentPhotoMapper.deleteByExample(example);
	}

	@Override
	public List<CheckStudentResp> queryDetail(CheckStudentDetailReq req) {
		CheckStudentExample example = new CheckStudentExample();
		CheckStudentExample.Criteria cri = example.createCriteria();
		cri.andCheckDateEqualTo(req.getDate());
		cri.andStudentIdEqualTo(LoginUtils.getParentCurrentUser().getCurrentStudent().getId());
		example.setOrderByClause(" check_time DESC");
		List<CheckStudent> result = checkStudentMapper.selectByExample(example);
		if(result == null || result.size() <1 ) return null;
		List<CheckStudentResp> respList = new ArrayList<>();
		for(CheckStudent checkStudent:result){
			CheckStudentResp resp=new CheckStudentResp();
			resp.setCheckTimeLong(checkStudent.getCheckTime().getTime());
			resp.setSchoolId(checkStudent.getSchoolId());
			resp.setStudentId(checkStudent.getStudentId());
			resp.setStudentName(checkStudent.getStudentName());
			resp.setClassId(checkStudent.getClassId());
			resp.setCheckPhoto(checkStudent.getCheckPhoto());
			resp.setCheckDate(checkStudent.getCheckDate());
			resp.setCheckTime(checkStudent.getCheckTime());
			resp.setType(checkStudent.getType());
			resp.setCondition(checkStudent.getCondition());
			resp.setDeviceId(checkStudent.getDeviceId());
			resp.setDeviceUuid(checkStudent.getDeviceUuid());
			resp.setDeviceName(checkStudent.getDeviceName());
			respList.add(resp);
		}
		return respList;
	}

	@Override
	public List<CheckStudent> queryCheckDetail(CheckStudent req) {
		CheckStudentExample example = new CheckStudentExample();
		CheckStudentExample.Criteria cri = example.createCriteria();
		cri.andCheckTimeEqualTo(req.getCheckTime());
		cri.andStudentIdEqualTo(req.getStudentId());
		List<CheckStudent> result = checkStudentMapper.selectByExample(example);
		if(result == null || result.size() <1 ) return null;
		return result;
	}


	@Override
	public String uploadImg(byte[] picByte) throws Exception {
        //获取文件后缀名
		FileDTO input = new FileDTO();
        input.setName(fmt.format(new Date(System.currentTimeMillis())));
        input.setExt("jpg");
        input.setStream(new ByteArrayInputStream(picByte));
        String scene = "CHECK_PHOTO_UPLOAD";
        Map config = new HashMap<>();
		config.put("endpoint", endpoint);
		config.put("bucketName", bucketName);
		config.put("picLocation",picLocation);
		config.put("accessKeyId", accessKeyId);
		config.put("accessKeySecret", accessKeySecret);
		FileVO fv = ossPlugin.upload(input,scene,config);
		return fv.getUrl();
	}

	@Override
	public List<CheckStudentListRsp> list(CheckStudentListReq req) {
		List<CheckStudentListRsp> rsp = new ArrayList<>();
		CheckStudentExample csExample = new CheckStudentExample();
		CheckStudentExample.Criteria cri = csExample.createCriteria();
		cri.andCheckDateEqualTo(req.getDate());
		cri.andClassIdEqualTo(req.getClassId());
		if(StringUtils.isNotEmpty(req.getName())) cri.andStudentNameLike("%"+req.getName()+"%");
		if(req.getCondition() != null) cri.andConditionEqualTo(req.getCondition());
		if(req.getStartTime() != null) cri.andCheckTimeGreaterThanOrEqualTo(req.getStartTime());
		if(req.getEndTime() != null) cri.andCheckTimeLessThanOrEqualTo(req.getEndTime());
		csExample.setOrderByClause("check_time DESC");
		List<CheckStudent> csList =  checkStudentMapper.selectByExample(csExample);
		
		List<Long> stuIds = csList.stream().map(it->it.getStudentId()).collect(Collectors.toList());
		if(stuIds.size() < 1){
			return null;
		}
		//查询学生信息
		StudentInfoExample studentExample = new StudentInfoExample();
		StudentInfoExample.Criteria stuCri = studentExample.createCriteria();
		stuCri.andIdIn(stuIds);
		if(StringUtils.isNotEmpty(req.getName())) stuCri.andNameLike("%"+req.getName()+"%");
		List<StudentInfo> stuList = studentInfoMapper.selectByExample(studentExample);
		Map<Long,StudentInfo> mapStu = stuList.stream().collect(Collectors.toMap(e -> e.getId(), e -> e));
		for(CheckStudent temp : csList){
			StudentInfo tempInfo = mapStu.get(temp.getStudentId());
			CheckStudentListRsp tempRsp = new CheckStudentListRsp();
			tempRsp.setCheckDate(temp.getCheckDate());
			tempRsp.setCheckTime(temp.getCheckTime());
			tempRsp.setClassId(temp.getClassId());
			tempRsp.setId(tempInfo.getId());
			tempRsp.setName(tempInfo.getName());
			tempRsp.setPic(temp.getCheckPhoto());
			tempRsp.setPinyin(tempInfo.getPinyin());
			tempRsp.setStudentNo(tempInfo.getStudentNo());
			tempRsp.setStudentNumber(tempInfo.getStudentNumber());
			tempRsp.setTelNumber(tempInfo.getTelNumber());
			tempRsp.setInOrOut(temp.getCondition());
			tempRsp.setDeviceId(temp.getDeviceId());
			tempRsp.setDeviceName(temp.getDeviceName());
			tempRsp.setDeviceUuid(temp.getDeviceUuid());
			rsp.add(tempRsp);
		}
		return rsp;
	}
	
	/**
	 * 请假
	 */
	@Override
	public void leave(StudentLeave req) {
		
	}

	@Override
	public List<CheckStudentListRsp> listPc(CheckStudentListReq req) {
		List<CheckStudentListRsp> rsp = new ArrayList<>();
		CheckStudentExample csExample = new CheckStudentExample();
		CheckStudentExample.Criteria cri = csExample.createCriteria();
		cri.andCheckDateEqualTo(req.getDate());
		cri.andClassIdEqualTo(req.getClassPcId());
		if(req.getCondition() != null) cri.andConditionEqualTo(req.getCondition());
		if(req.getStartTime() != null) cri.andCheckTimeGreaterThanOrEqualTo(req.getStartTime());
		if(req.getEndTime() != null) cri.andCheckTimeLessThanOrEqualTo(req.getEndTime());
		if(StringUtils.isNotEmpty(req.getName())) cri.andStudentNameEqualTo(req.getName());
		csExample.setOrderByClause("check_time DESC");
		if(req.getPageDto() ==null){
			req.setPageDto(new PageDto());
			req.getPageDto().setPageNum(1);
			req.getPageDto().setPageSize(10);
		}
		int rows = checkStudentMapper.countByExample(csExample);
		req.getPageDto().setCount(rows);
		csExample.setLimitStart((req.getPageDto().getPageNum()-1)*req.getPageDto().getPageSize());
		csExample.setLimitEnd(req.getPageDto().getPageSize());
		List<CheckStudent> csList =  checkStudentMapper.selectByExample(csExample);
		
		List<Long> stuIds = new ArrayList<>();
		for(CheckStudent cs : csList){
			stuIds.add(cs.getStudentId());
		}
		if(stuIds.size() < 1){
			return null;
		}
		req.getPageDto().setCurPageCount(csList != null? csList.size():0);
		
		//查询学生信息
		StudentInfoExample studentExample = new StudentInfoExample();
		StudentInfoExample.Criteria stuCri = studentExample.createCriteria();
		stuCri.andIdIn(stuIds);
		if(StringUtils.isNotEmpty(req.getName())) stuCri.andNameEqualTo(req.getName());
		List<StudentInfo> stuList = studentInfoMapper.selectByExample(studentExample);
		Map<Long,StudentInfo> mapStu = stuList.stream().collect(Collectors.toMap(e -> e.getId(), e -> e));
		for(CheckStudent temp : csList){
			StudentInfo tempInfo = mapStu.get(temp.getStudentId());
			if(tempInfo == null) continue;
			CheckStudentListRsp tempRsp = new CheckStudentListRsp();
			tempRsp.setCheckDate(temp.getCheckDate());
			tempRsp.setCheckTime(temp.getCheckTime());
			tempRsp.setClassId(temp.getClassId());
			tempRsp.setId(tempInfo.getId());
			tempRsp.setName(tempInfo.getName());
			tempRsp.setPic(temp.getCheckPhoto());
			tempRsp.setPinyin(tempInfo.getPinyin());
			tempRsp.setStudentNo(tempInfo.getStudentNo());
			tempRsp.setStudentNumber(tempInfo.getStudentNumber());
			tempRsp.setTelNumber(tempInfo.getTelNumber());
			tempRsp.setInOrOut(temp.getCondition());
			tempRsp.setDeviceId(temp.getDeviceId());
			tempRsp.setDeviceName(temp.getDeviceName());
			tempRsp.setDeviceUuid(temp.getDeviceUuid());
			rsp.add(tempRsp);
		}
		return rsp;
	}

	@Override
	public void insertBatchPhoto(Map<Long, MultipartFile> successFile) {
		CheckStudentPhotoExample example = new CheckStudentPhotoExample();
		CheckStudentPhotoExample.Criteria cri = example.createCriteria();
		cri.andStudentIdIn(new ArrayList<>(successFile.keySet()));
		checkStudentPhotoMapper.deleteByExample(example);
		
		
		for(Long key : successFile.keySet()){
			MultipartFile file = successFile.get(key);
			//获取文件名
	        String fileName = file.getOriginalFilename();
	        //获取文件后缀名
	        String suffixName = fileName.substring(fileName.lastIndexOf(".")+1);
			FileDTO input = new FileDTO();
	        FileVO fv;
			try {
				input.setName(fileName);
				input.setExt(suffixName);
				input.setStream(file.getInputStream());
				String scene = "CHECK_PHOTO_UPLOAD";
				Map config = new HashMap<>();
				config.put("endpoint", endpoint);
				config.put("bucketName", bucketName);
				config.put("picLocation",picLocation);
				config.put("accessKeyId", accessKeyId);
				config.put("accessKeySecret", accessKeySecret);
				fv = ossPlugin.upload(input,scene,config);
			} catch (Exception e) {
				// TODO 自动生成的 catch 块
				e.printStackTrace();
				continue;
			}
			
			CheckStudentPhoto record = new CheckStudentPhoto();
			record.setPicUrl(fv.getUrl());
			record.setStudentId(key);
			checkStudentPhotoMapper.insert(record);
		}
		
	}


	@Async
	@Override
	public void addTimeCheck(List<CheckStudent> checkStudentList) {
		checkStudentMapper.insertAll(checkStudentList);

	}
}
