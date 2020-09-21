package com.bjy.study.controller;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;

import com.bjy.study.dao.KeepaliveRequestMapper;
import com.bjy.study.model.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.camera.AddPerson;
import com.bjy.study.dto.camera.PersonListRequest;
import com.bjy.study.dto.camera.PersonListRsp;
import com.bjy.study.dto.camera.RegisterRequest;
import com.bjy.study.service.CheckStudentService;
import com.bjy.study.service.DeviceService;
import com.bjy.study.service.StudentInfoService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.HttpClientUtil;
import com.bjy.study.util.LoginUtils;
import com.bjy.study.util.RedisUtil;
import com.sun.org.apache.xerces.internal.impl.dv.util.Base64;


/**
 * 摄像机
 * @author zm
 *
 */
@RestController
@RequestMapping("/camera")
@Slf4j
public class CameraController {

	@Autowired
	private DeviceService deviceService;
	
	 @Autowired
	 StudentInfoService studentInfoService; 
	 
	@Autowired
	private  CheckStudentService checkStudentService;
	
	@Autowired
	private RedisUtil redisUtil;
	@Autowired
	private KeepaliveRequestMapper keepaliveRequestMapper;
	
	/**
	 * 注册
	 * @param request
	 * @return
	 */
	@RequestMapping("/getRedisDeviceList")
	public String getRedisDeviceList(){
		Object obj = redisUtil.get("DEVICE_LIST_1");
		List<Device> device = (List<Device>) obj;
		return JSON.toJSONString(device);
	}

	/**
	 * 注册
	 * @param request
	 * @return
	 */
	@RequestMapping("/register")
	public String register(HttpServletRequest request){
		try {
			StringBuffer sb = getRequestJson(request);
			RegisterRequest req = new RegisterRequest();
			//组装请求
			JSONObject jsonObject = JSON.parseObject(sb.toString());
			req.setName(jsonObject.getString("Name"));
			req.setTimeStamp(jsonObject.getLong("TimeStamp"));
			req.setDeviceId(jsonObject.getJSONObject("Data").getJSONObject("DeviceInfo").getString("DeviceId"));
			req.setDeviceUUID(jsonObject.getJSONObject("Data").getJSONObject("DeviceInfo").getString("DeviceUUID"));
			req.setDeviceType(jsonObject.getJSONObject("Data").getJSONObject("DeviceInfo").getIntValue("DeviceType"));
			req.setDeviceIp(jsonObject.getJSONObject("Data").getJSONObject("DeviceInfo").getString("DeviceIp"));
			req.setDeviceMac(jsonObject.getJSONObject("Data").getJSONObject("DeviceInfo").getString("DeviceMac"));
			req.setWebVersion(jsonObject.getJSONObject("Data").getJSONObject("DeviceInfo").getString("WebVersion"));
			req.setCoreVersion(jsonObject.getJSONObject("Data").getJSONObject("DeviceInfo").getString("CoreVersion"));
			req.setVersionDate(jsonObject.getJSONObject("Data").getJSONObject("DeviceInfo").getString("VersionDate"));
			req.setChannelNum(jsonObject.getJSONObject("Data").getJSONObject("DeviceInfo").getIntValue("ChannelNum"));
			req.setHttpDate(jsonObject.getJSONObject("Data").getString("HTTPDate"));
			req.setHttpVersion(jsonObject.getJSONObject("Data").getString("HTTPVersion"));
			
			Device device = deviceService.queryDetail(req.getDeviceId());
			if(device == null){
				return null; 
			}else{//update
				device.setTimestamp(req.getTimeStamp().toString());
				device.setDeviceId(req.getDeviceId());
				device.setDeviceUuid(req.getDeviceUUID());
				device.setDeviceType(req.getDeviceType());
				device.setDeviceMac(req.getDeviceMac());
				device.setDeviceIp("10.0.0.6");
				device.setWebVersion(req.getWebVersion());
				device.setCoreVersion(req.getCoreVersion());
				device.setVersionDate(req.getVersionDate());
				device.setChannelNum(req.getChannelNum());
				device.setHttpDate(req.getHttpDate());
				device.setHttpVersion(req.getHttpVersion());
				deviceService.update(device);
			}
			Long timestamp = System.currentTimeMillis()/1000L;
			String session = req.getDeviceUUID()+"_"+Long.toString(timestamp);
			redisUtil.set("DEVICE_"+device.getDeviceId(), session);
			return String.format(
					"{\"Name\":\"%s\",\"TimeStamp\":%s,\"Data\":{\"Session\":\"%s\",\"ServerVersion\":\"%s\"},\"Code\":%s,\"Message\":\"%s\"}", 
					"registerResponse",
					timestamp,
					session,
					"1.1.14",
					1,
					"SUCCESS");
		} catch (Exception e) {
			e.printStackTrace();
			return String.format(
					"{\"Name\":\"%s\",\"TimeStamp\":%s,\"Data\":{\"Session\":\"%s\",\"ServerVersion\":\"%s\"},\"Code\":%s,\"Message\":\"%s\"}", 
					"registerResponse",
					System.currentTimeMillis()/1000L,
					"",
					"1.1.14",
					1,
					"FAIL");
		}
	}

	private StringBuffer getRequestJson(HttpServletRequest request) throws UnsupportedEncodingException, IOException {
		BufferedReader br = new BufferedReader(new InputStreamReader((ServletInputStream)request.getInputStream(),"utf-8"));
		StringBuffer sb = new StringBuffer("");
		String temp;
		while((temp = br.readLine()) != null) {
			sb.append(temp);
		}
		br.close();
		return sb;
	}
	
	/**
	 * 心跳
	 * @param request
	 * @return
	 */
	@RequestMapping("/keepalive")
	public String keepalive(HttpServletRequest request){
		try {
			StringBuffer sb = getRequestJson(request);
			System.out.println(sb.toString());
			
			KeepaliveRequest req = new KeepaliveRequest();
			//组装请求
			JSONObject jsonObject = JSON.parseObject(sb.toString());
			req.setName(jsonObject.getString("Name"));
			req.setTimeStamp(jsonObject.getLong("TimeStamp"));
			req.setDeviceId(jsonObject.getJSONObject("Data").getJSONObject("DeviceInfo").getString("DeviceId"));
			req.setDeviceUuid(jsonObject.getJSONObject("Data").getJSONObject("DeviceInfo").getString("DeviceUUID"));
			req.setDeviceType(jsonObject.getJSONObject("Data").getJSONObject("DeviceInfo").getIntValue("DeviceType"));
			req.setDeviceIp(jsonObject.getJSONObject("Data").getJSONObject("DeviceInfo").getString("DeviceIp"));
			req.setDeviceMac(jsonObject.getJSONObject("Data").getJSONObject("DeviceInfo").getString("DeviceMac"));
			req.setWebVersion(jsonObject.getJSONObject("Data").getJSONObject("DeviceInfo").getString("WebVersion"));
			req.setCoreVersion(jsonObject.getJSONObject("Data").getJSONObject("DeviceInfo").getString("CoreVersion"));
			req.setVersionDate(jsonObject.getJSONObject("Data").getJSONObject("DeviceInfo").getString("VersionDate"));
			req.setChannelNo(jsonObject.getJSONObject("Data").getJSONObject("DeviceInfo").getIntValue("ChannelNo"));
			req.setHttpDate(jsonObject.getJSONObject("Data").getString("HTTPDate"));
			req.setHttpVersion(jsonObject.getJSONObject("Data").getString("HTTPVersion"));
			req.setSession(jsonObject.getString("Session"));
			req.setHeartbeatCount(jsonObject.getJSONObject("Data").getIntValue("HeartbeatCount"));
			req.setCaptureCount(jsonObject.getJSONObject("Data").getIntValue("CaptureCount"));
			
			//设备心跳信息放入redis
			redisUtil.set("DEVICE_"+req.getDeviceId(), req.getSession());
			log.info("设备心跳信息："+JSONObject.toJSONString(req));
			keepaliveRequestMapper.insertSelective(req);
			return String.format("{\"Name\" : \"heartbeatResponse\",\"TimeStamp\" : %s,\"Session\" : \"%s\",\"EventCount\":0,\"Code\" : 1,\"Message\" : \"\"}"
					,System.currentTimeMillis()/1000L,req.getSession());
		} catch (Exception e) {
			e.printStackTrace();
			return String.format("{\"Name\" : \"heartbeatResponse\",\"TimeStamp\" : %s,\"Session\" : \"%s\",\"EventCount\":0,\"Code\" : 1,\"Message\" : \"%s\"}"
					,System.currentTimeMillis()/1000L,"","心跳检测失败");
		}
	}
	
	/**
	 * 时间段获取断线打卡消息
	 * @param request
	 * @return
	 */
	@RequestMapping("/timeCaptureInfo")
	public ApiResult timeCaptureInfo(@RequestBody PersonListRequest request){
		try {
			List<Device> deviceList = deviceService.list(LoginUtils.getCurrentUser().getSchoolId());
			Device device = new Device();
			for(Device temp : deviceList){
				if(StringUtils.isNotEmpty(temp.getDeviceIp())){
					device = temp;
					break;
				}
			}
			if(StringUtils.isEmpty(device.getDeviceIp())) return ApiResultUtils.ERROR(-1, "camera is not exists", null);
			List<CheckStudent> checkStudentList = new ArrayList<>();
			for(Device temp : deviceList){
				String url = "http://"+device.getDeviceIp()+":8080/eventNotification";
				String data = "{\"Name\" : \"hisComListRequest\","
						+	"\"UUID\":\""+temp.getDeviceUuid()+"\","
						+ "\"Data\" :{\"PersonType\" : 1,"
						+ "\"TimeBegin\" :\""+request.getBeginTime() +"\","
						+ "\"TimeEnd\" :\""+ request.getEndTime() +"\","
						+ "\"PageNo\":"+request.getPageNo()+","
						+ "\"PageSize\":"+request.getPageSize()+"}}";

				Map<String,String> header = new HashMap<String,String>();
				header.put("UUID", device.getDeviceUuid());
				String result = HttpClientUtil.postJson(url, data,header);
				log.info("时间段打卡数据同步："+result);
				//组装请求
				JSONObject jsonObject = JSON.parseObject(result);
				if(null==jsonObject.getInteger("Code")){
					log.info("设备获取异常"+jsonObject.getString(result));
					continue;
				}
				int code = jsonObject.getInteger("Code");
				if(code != 1){
					log.info(temp.getDeviceUuid()+"获取断线数据失败");
					continue;
				}
				JSONObject jsonData = jsonObject.getJSONObject("Data");
//				PersonListRsp rsp = new PersonListRsp();
//				rsp.setPageNo(jsonData.getIntValue("PageNo"));
//				rsp.setPageSize(jsonData.getIntValue("PageSize"));
//				rsp.setPageCount(jsonData.getIntValue("PageCount"));
//				rsp.setTotalCount(jsonData.getIntValue("TotalCount"));
				if(jsonData.getJSONArray("list") != null) {
					JSONArray array = jsonData.getJSONArray("list");
					for(int i =0 ;i < array.size() ; i++){
						JSONObject personJson = array.getJSONObject(i);
					CheckStudent checkStudent = new CheckStudent();
					if(StringUtils.isNotBlank(personJson.getString("UserID"))){
							checkStudent.setStudentId(Long.valueOf(personJson.getString("UserID")));
							SimpleDateFormat sdf=new SimpleDateFormat("yyyyMMdd");
							SimpleDateFormat sdf1 =new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
							Date date=sdf1.parse(personJson.getString("SnapTime"));
							checkStudent.setCheckTime(date);
							checkStudent.setCheckDate(sdf.format(date));
							List<CheckStudent> list = checkStudentService.queryCheckDetail(checkStudent);
							if(null==list){
								StudentInfo studentInfo = studentInfoService.queryStudentById(checkStudent.getStudentId());
								if(null!=studentInfo){
									checkStudent.setStudentName(studentInfo.getName());
									checkStudent.setSchoolId(studentInfo.getSchoolId());
									checkStudent.setClassId(studentInfo.getClassId());
									checkStudent.setCondition(temp.getInOrOut());
									checkStudent.setType(1);
									checkStudentList.add(checkStudent);
								}

							}
						}


					}
				}

			}

			if(!CollectionUtils.isEmpty(checkStudentList)){
				log.info("时间段同步list"+JSONObject.toJSONString(checkStudentList));
				checkStudentService.addTimeCheck(checkStudentList);
			}


			return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(-1, "接口调用失败", null);
		}
	}

	/**
	 * 抓拍消息
	 * @param request
	 * @return
	 */ 
	@RequestMapping("/captureinfo")
	public String captureinfo(HttpServletRequest request){
		try {
			StringBuffer sb = getRequestJson(request);
			JSONObject jsonObject = JSON.parseObject(sb.toString());
			log.info("抓拍上传："+sb.toString());
			checkStudentService.addCheck(sb);
			return "{\"Name\" : \"captureInfoResponse\",\"TimeStamp\" : "+System.currentTimeMillis()/1000L
					+",\"Session\" : \""+jsonObject.getString("Session")+"\",\"Code\" : 1,\"Message\" : \"\"}";
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return "{\"Name\" : \"captureInfoResponse\",\"TimeStamp\" : "+System.currentTimeMillis()/1000L
					+",\"Session\" : \"\",\"Code\" : 1,\"Message\" : \"\"}";
		}
	}


	/**
	 * 获取名单列表
	 * @param request
	 * @return
	 */
	@RequestMapping("/personList1")
	public ApiResult personList(@RequestBody PersonListRequest request){
		try {
			List<Device> deviceList = deviceService.list(LoginUtils.getCurrentUser().getSchoolId());
			Device device = new Device();
			for(Device temp : deviceList){
				if(StringUtils.isNotEmpty(temp.getDeviceIp())){
					device = temp;
					break;
				}
			}
			if(StringUtils.isEmpty(device.getDeviceIp())) return ApiResultUtils.ERROR(-1, "camera is not exists", null);
			String url = "http://"+device.getDeviceIp()+":8080/eventNotification";
			String data = "{\"Name\" : \"personListRequest\","
					+	"\"UUID\":\""+device.getDeviceUuid()+"\","
					+ "\"Data\" :{\"Action\" : \"getPersonList\","
					+ "\"PersonType\" : 2,"
					+ "\"PageNo\":"+request.getPageNo()+","
					+ "\"PageSize\":"+request.getPageSize()+"}}";
			Map<String,String> header = new HashMap<String,String>();
			header.put("UUID", device.getDeviceUuid());
			String result = HttpClientUtil.postJson(url, data,header);
			System.out.println(result);
			//组装请求
			JSONObject jsonObject = JSON.parseObject(result);
			int code = jsonObject.getInteger("Code");
			if(code != 1) return ApiResultUtils.ERROR(-1, "接口调用失败", null);
			JSONObject jsonData = jsonObject.getJSONObject("Data");
			PersonListRsp rsp = new PersonListRsp();
			rsp.setPageNo(jsonData.getIntValue("PageNo"));
			rsp.setPageSize(jsonData.getIntValue("PageSize"));
			rsp.setPageCount(jsonData.getIntValue("PageCount"));
			rsp.setTotalCount(jsonData.getIntValue("PersonCount"));
			List<PersonListRsp.Person> personList = new ArrayList<>();
			List<Long> ids = new ArrayList<>();
			if(jsonData.getJSONArray("PersonList") != null){
				JSONArray array = jsonData.getJSONArray("PersonList");
				for(int i =0 ;i < array.size() ; i++){
					JSONObject personJson = array.getJSONObject(i);
					PersonListRsp.Person temp = new PersonListRsp().new Person();
					temp.setPersonId(personJson.getString("PersonId"));
					temp.setPersonName(personJson.getString("PersonName"));
					personList.add(temp);
					ids.add(Long.parseLong(personJson.getString("PersonId")));
				}
				//组装图片地址
				List<CheckStudentPhoto> photoList = new ArrayList<>();
				if(ids != null && ids.size() > 0) photoList = checkStudentService.selectPhotoList(ids);
				if(photoList != null && photoList.size() > 0){
					Map<Long,CheckStudentPhoto> map = photoList.stream().collect(Collectors.toMap(e -> e.getStudentId(), e -> e));
					for(PersonListRsp.Person temp : personList){
						if(map.get(Long.parseLong(temp.getPersonId())) != null){
							temp.setPicUrl(map.get(Long.parseLong(temp.getPersonId())).getPicUrl());
						}
					}
				}
			}
			if(personList.size() > 0)rsp.setList(personList);
			
			
			return ApiResultUtils.SUCCESS(rsp,null);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(-1, "操作失败", null);
		}
	}




	/**
	 * 获取名单列表（修改）
	 * @param request
	 * @return
	 */
	@RequestMapping("/personList")
	public ApiResult personList2(@RequestBody PersonListRequest request){
		try {
			List<Device> deviceList = deviceService.list(LoginUtils.getCurrentUser().getSchoolId());
			Device device = new Device();
			for(Device temp : deviceList){
				if(StringUtils.isNotEmpty(temp.getDeviceIp())){
					device = temp;
					break;
				}
			}
			if(StringUtils.isEmpty(device.getDeviceIp())) return ApiResultUtils.ERROR(-1, "camera is not exists", null);
			PersonListRsp rsp = null;
			for(Device device1:deviceList){
				log.info("查询设备信息："+JSONObject.toJSONString(device1));
				String url = "http://"+device1.getDeviceIp()+":8080/eventNotification";
				String data = "{\"Name\" : \"personListRequest\","
						+	"\"UUID\":\""+device1.getDeviceUuid()+"\","
						+ "\"Data\" :{\"Action\" : \"getPersonList\","
						+ "\"PersonType\" : 2,"
						+ "\"PageNo\":"+request.getPageNo()+","
						+ "\"PageSize\":"+request.getPageSize()+"}}";
				Map<String,String> header = new HashMap<String,String>();
				header.put("UUID", device1.getDeviceUuid());
				String result = HttpClientUtil.postJson(url, data,header);
				System.out.println(result);
				//组装请求
				JSONObject jsonObject = JSON.parseObject(result);
				if(null==jsonObject.getInteger("Code")){
					log.info(device1.getName()+"获取失败,原因"+jsonObject.getString("Result"));
					continue;
				}
				int code = jsonObject.getInteger("Code");
				if(code != 1){
					//return ApiResultUtils.ERROR(-1, "接口调用失败", null);
					log.info(device1.getName()+"获取失败,原因code不为1");
					continue;
				}

				JSONObject jsonData = jsonObject.getJSONObject("Data");
				rsp = new PersonListRsp();
				rsp.setPageNo(jsonData.getIntValue("PageNo"));
				rsp.setPageSize(jsonData.getIntValue("PageSize"));
				rsp.setPageCount(jsonData.getIntValue("PageCount"));
				rsp.setTotalCount(jsonData.getIntValue("PersonCount"));
				List<PersonListRsp.Person> personList = new ArrayList<>();
				List<Long> ids = new ArrayList<>();
				if(jsonData.getJSONArray("PersonList") != null){
					JSONArray array = jsonData.getJSONArray("PersonList");
					for(int i =0 ;i < array.size() ; i++){
						JSONObject personJson = array.getJSONObject(i);
						PersonListRsp.Person temp = new PersonListRsp().new Person();
						temp.setPersonId(personJson.getString("PersonId"));
						temp.setPersonName(personJson.getString("PersonName"));
						personList.add(temp);
						ids.add(Long.parseLong(personJson.getString("PersonId")));
					}
					//组装图片地址
					List<CheckStudentPhoto> photoList = new ArrayList<>();
					if(ids != null && ids.size() > 0) photoList = checkStudentService.selectPhotoList(ids);
					if(photoList != null && photoList.size() > 0){
						Map<Long,CheckStudentPhoto> map = photoList.stream().collect(Collectors.toMap(e -> e.getStudentId(), e -> e));
						for(PersonListRsp.Person temp : personList){
							if(map.get(Long.parseLong(temp.getPersonId())) != null){
								temp.setPicUrl(map.get(Long.parseLong(temp.getPersonId())).getPicUrl());
							}
						}
					}
				}
				if(personList.size() > 0){
					log.info("查询设备信息personList："+JSONObject.toJSONString(personList));
					rsp.setList(personList);
					break;
				}

			}


			return ApiResultUtils.SUCCESS(rsp,null);
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(-1, "操作失败", null);
		}
	}



	
	/**
	 * 新增
	 * @param request
	 * @return
	 */
	@RequestMapping("/addPerson")
	public ApiResult addPerson(MultipartFile uploadFile, HttpServletRequest request){
		try {
			String studentId = request.getParameter("studentId");
			String type = request.getParameter("type");
			//查询学生信息
			StudentInfo req = new StudentInfo();
			req.setId(Long.parseLong(studentId));
			ApiResult tempDto = studentInfoService.getDetail(req, null);
			if(tempDto.getData() == null){
				return ApiResultUtils.ERROR(-1, "学生信息不存在", null);
			}else{
				req = (StudentInfo) tempDto.getData();
			}
			List<Device> deviceList = deviceService.list(req.getSchoolId());
			boolean flag = false;
			StringBuffer errMessage = new StringBuffer();
			for(Device device : deviceList){
				if(StringUtils.isEmpty(device.getDeviceIp())) continue;
				String url = "http://"+device.getDeviceIp()+":8080/eventNotification";
				String data = "{"
							+	"\"Name\" : \"personListRequest\","
							+	"\"UUID\":\""+device.getDeviceUuid()+"\","
							+	"\"Data\" :{"
							+	"\"Action\" : \"addPerson\","
							+	"\"PersonType\" : "+type+","
							+	"\"PersonInfo\" :"
							+	"{"
							+	"\"PersonCover\":1,"
							+	"\"PersonId\" : \""+req.getId()+"\","
							+	"\"PersonName\":\""+req.getName()+"\","
							+	"\"Sex\": "+(req.getSex().equals("女")? 2:1)+","
							+	"\"IDCard\":\""+req.getStudentNumber()+"\","
							+	"\"Nation\":\""+req.getNation()+"\","
							+	"\"Birthday\":\""+req.getBirthday()+"\","
							+	"\"Phone\":\""+req.getTelNumber()+"\","
							+	"\"Address\":\""+req.getAddressNow()+"\","
							+	"\"LimitTime\": 0,"
							+	"\"PersonPhoto\" :\""+Base64.encode(uploadFile.getBytes())+"\","
							+	"\"PersonExtension\":{"
							+	"\"PersonData1\":\""+req.getSchoolId()+"\","
							+	"\"PersonData2\":\""+req.getClassId()+"\"" 
							+	"}"
							+	"}}}";
				Map<String,String> header = new HashMap<String,String>();
				header.put("UUID", device.getDeviceUuid());
				String result = HttpClientUtil.postJson(url, data,header);
				System.out.println(result);
				JSONObject jsonObject = JSON.parseObject(result);

				if(null!=jsonObject.getInteger("Code")){//成功
					int code = jsonObject.getInteger("Code");
					if(code == 1){
						flag = true;
					}

				}else{
				    errMessage.append(device.getName()+",");
					//return ApiResultUtils.ERROR(code, jsonObject.getString("Message"), null);
				}
			}
			if(flag){
                checkStudentService.insertPhoto(req.getId(),uploadFile);


            }
			if(StringUtils.isNotBlank(errMessage.toString())){
			    errMessage.append("导入头像失败");
                return ApiResultUtils.ERROR(-1, errMessage.toString(), null);
            }
            return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(-1, "操作失败", null);
		}
	}

	/**
	 * 新增
	 * @param request
	 * @return
	 */
	@RequestMapping("/addPersonByOneDevice")
	public ApiResult addPersonByOneDevice(MultipartFile uploadFile, HttpServletRequest request){
		try {
			String studentId = request.getParameter("studentId");
			String type = request.getParameter("type");
			String deviceId = request.getParameter("deviceId");
			//查询学生信息
			StudentInfo req = new StudentInfo();
			req.setId(Long.parseLong(studentId));
			ApiResult tempDto = studentInfoService.getDetail(req, null);
			if(tempDto.getData() == null){
				return ApiResultUtils.ERROR(-1, "学生信息不存在", null);
			}else{
				req = (StudentInfo) tempDto.getData();
			}
			Device device = deviceService.queryDetail(deviceId);
			boolean flag = false;
				if(StringUtils.isEmpty(device.getDeviceIp())){
					return  ApiResultUtils.ERROR(-1,"设备ip不存在",null);
				}
				//先删除头像
				String url = "http://"+device.getDeviceIp()+":8080/eventNotification";
				String data = "{"
						+	"\"Name\" : \"personListRequest\","
						+	"\"UUID\":\""+device.getDeviceUuid()+"\","
						+	"\"Data\" :{"
						+	"\"Action\" : \"deletePerson\","
						+	"\"PersonType\" : "+type+","
						+	"\"PersonId\" :\""+studentId+"\""

						+	"}}";
				Map<String,String> header = new HashMap<String,String>();
				header.put("UUID", device.getDeviceUuid());
				String result = HttpClientUtil.postJson(url, data,header);
				log.info(deviceId+"单个设备导入照片"+JSONObject.toJSONString(result));
			 data = "{"
					+	"\"Name\" : \"personListRequest\","
					+	"\"UUID\":\""+device.getDeviceUuid()+"\","
					+	"\"Data\" :{"
					+	"\"Action\" : \"addPerson\","
					+	"\"PersonType\" : "+type+","
					+	"\"PersonInfo\" :"
					+	"{"
					+	"\"PersonCover\":1,"
					+	"\"PersonId\" : \""+req.getId()+"\","
					+	"\"PersonName\":\""+req.getName()+"\","
					+	"\"Sex\": "+(req.getSex().equals("女")? 2:1)+","
					+	"\"IDCard\":\""+req.getStudentNumber()+"\","
					+	"\"Nation\":\""+req.getNation()+"\","
					+	"\"Birthday\":\""+req.getBirthday()+"\","
					+	"\"Phone\":\""+req.getTelNumber()+"\","
					+	"\"Address\":\""+req.getAddressNow()+"\","
					+	"\"LimitTime\": 0,"
					+	"\"PersonPhoto\" :\""+Base64.encode(uploadFile.getBytes())+"\","
					+	"\"PersonExtension\":{"
					+	"\"PersonData1\":\""+req.getSchoolId()+"\","
					+	"\"PersonData2\":\""+req.getClassId()+"\""
					+	"}"
					+	"}}}";
			String result1 = HttpClientUtil.postJson(url, data,header);
			JSONObject jsonObject = JSON.parseObject(result1);
			if(null!=jsonObject.getInteger("Code")){//成功
				int code = jsonObject.getInteger("Code");
				if(code == 1){
					flag = true;
				}

			}else{
				return ApiResultUtils.ERROR(jsonObject.getInteger("ErrorCode"), jsonObject.getString("Result"), null);
			}
			if(flag){
					checkStudentService.insertPhoto(req.getId(),uploadFile);

			}
			return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(-1, "操作失败", null);
		}
	}




	/**
	 * 批量新增
	 * @param request
	 * @return
	 */
	@RequestMapping("/addPersonList")
	public ApiResult addPersonList(@RequestParam("files") MultipartFile[] files, HttpServletRequest request){
		try {
			String classId = request.getParameter("classId");
			if(classId == null) return ApiResultUtils.ERROR(-1, "班级标识不能为空", null);
			List<StudentInfo> stuList = studentInfoService.queryListByClassId(Long.parseLong(classId));
			if(stuList == null || stuList.size() < 1) return ApiResultUtils.ERROR(-1, "班级学生信息为空", null);
			if(files == null || files.length < 1) return ApiResultUtils.ERROR(-2, "图片信息为空", null);
			Map<String,StudentInfo> stuMap = new HashMap<>();
			for(StudentInfo temp : stuList){
				if(!stuMap.containsKey(temp.getName())){
					stuMap.put(temp.getName(), temp);
				}
			}
			List<Device> deviceList = deviceService.list(stuList.get(0).getSchoolId());
			Map<Long,MultipartFile> successFile = new HashMap<>();
			for(Device device : deviceList){
				if(StringUtils.isEmpty(device.getDeviceIp())) continue;
				for(MultipartFile tempFile : files){
					//获取文件名
			        String fileName = tempFile.getOriginalFilename();
			        String name = fileName.substring(0,fileName.lastIndexOf("."));
			        StudentInfo tmpStu = stuMap.get(name);
			        if(tmpStu == null) continue;
			        String url = "http://"+device.getDeviceIp()+":8080/eventNotification";
					String data = "{"
								+	"\"Name\" : \"personListRequest\","
								+	"\"UUID\":\""+device.getDeviceUuid()+"\","
								+	"\"Data\" :{"
								+	"\"Action\" : \"addPerson\","
								+	"\"PersonType\" : 2,"
								+	"\"PersonInfo\" :"
								+	"{"
								+	"\"PersonCover\":1,"
								+	"\"PersonId\" : \""+tmpStu.getId()+"\","
								+	"\"PersonName\":\""+tmpStu.getName()+"\","
								+	"\"Sex\": "+(tmpStu.getSex().equals("女")? 2:1)+","
								+	"\"IDCard\":\""+tmpStu.getStudentNumber()+"\","
								+	"\"Nation\":\""+tmpStu.getNation()+"\","
								+	"\"Birthday\":\""+tmpStu.getBirthday()+"\","
								+	"\"Phone\":\""+tmpStu.getTelNumber()+"\","
								+	"\"Address\":\""+tmpStu.getAddressNow()+"\","
								+	"\"LimitTime\": 0,"
								+	"\"PersonPhoto\" :\""+Base64.encode(tempFile.getBytes())+"\","
								+	"\"PersonExtension\":{"
								+	"\"PersonData1\":\""+tmpStu.getSchoolId()+"\","
								+	"\"PersonData2\":\""+tmpStu.getClassId()+"\"" 
								+	"}"
								+	"}}}";
					Map<String,String> header = new HashMap<String,String>();
					header.put("UUID", device.getDeviceUuid());
					String result = HttpClientUtil.postJson(url, data,header);
					System.out.println(result);
					JSONObject jsonObject = JSON.parseObject(result);
					int code = jsonObject.getInteger("Code");
					if(code == 1){//成功
						checkStudentService.insertPhoto(tmpStu.getId(),tempFile);
					}
				}
			}
			if(successFile.size() > 0){
				checkStudentService.insertBatchPhoto(successFile);
			}
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(-3, "图片导入失败", null);
		}
		return ApiResultUtils.SUCCESS();
	}
	
	
	/**
	 * 获取名单列表
	 * @param request
	 * @return
	 */
	@RequestMapping("/updatePerson")
	public ApiResult updatePerson(MultipartFile uploadFile, HttpServletRequest request){
		try {
			String studentId = request.getParameter("studentId");
			String type = request.getParameter("type");
			//查询学生信息
			StudentInfo req = new StudentInfo();
			req.setId(Long.parseLong(studentId));
			ApiResult tempDto = studentInfoService.getDetail(req, null);
			if(tempDto.getData() == null){
				return ApiResultUtils.ERROR(-1, "学生信息不存在", null);
			}else{
				req = (StudentInfo) tempDto.getData();
			}
			List<Device> deviceList = deviceService.list(req.getSchoolId());
			StringBuffer buffer = new StringBuffer();
			boolean flag =false;
			for(Device device : deviceList){
				log.info("编辑头像设备Ip："+device.getDeviceIp());
				log.info("编辑头像设备信息"+JSONObject.toJSONString(device));
				String url = "http://"+device.getDeviceIp()+":8080/eventNotification";
				String data = "{"
							+	"\"Name\" : \"personListRequest\","
							+	"\"UUID\":\""+device.getDeviceUuid()+"\","
							+	"\"Data\" :{"
							+	"\"Action\" : \"editPerson\","
							+	"\"PersonType\" : 2,"
							+	"\"PersonInfo\" :"
							+	"{"
							+	"\"PersonId\" : \""+req.getId()+"\","
							+	"\"PersonName\":\""+req.getName()+"\","
							+	"\"Sex\": "+(req.getSex().equals("女")? 2:1)+","
							+	"\"IDCard\":\""+req.getStudentNumber()+"\","
							+	"\"Nation\":\""+req.getNation()+"\","
							+	"\"Birthday\":\""+req.getBirthday()+"\","
							+	"\"Phone\":\""+req.getTelNumber()+"\","
							+	"\"Address\":\""+req.getAddressNow()+"\","
							+	"\"LimitTime\": 0,"
							+	"\"PersonPhoto\" :\""+Base64.encode(uploadFile.getBytes())+"\","
							+	"\"PersonExtension\":{"
							+	"\"PersonData1\":\""+req.getSchoolId()+"\","
							+	"\"PersonData2\":\""+req.getClassId()+"\""
							+	"}"
							+	"},\"Result\":-1}}";
				Map<String,String> header = new HashMap<String,String>();
				header.put("UUID", device.getDeviceUuid());
				String result = HttpClientUtil.postJson(url, data,header);
				System.out.println(result);
				JSONObject jsonObject = JSON.parseObject(result);

				if(null!=jsonObject.getInteger("Code")){//成功
					int code = jsonObject.getInteger("Code");
					if(code == 1){
						checkStudentService.updatePhoto(req.getId(),uploadFile);
					}

				}else{
                    buffer.append(device.getName()+",");
                }
			}
            if(StringUtils.isNotBlank(buffer.toString())){
                buffer.append("导入头像失败");
                return ApiResultUtils.ERROR(-1, buffer.toString(), null);
            }
			return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(-1, "操作失败", null);
		}
	}
	
	
	/**
	 * 获取名单列表
	 * @param person
	 * @return
	 */
	@RequestMapping("/deletePerson")
	public ApiResult deletePerson(@RequestBody AddPerson person){
		try {
			//查询学生信息
			StudentInfo req = new StudentInfo();
			req.setId(person.getStudentId());
			ApiResult tempDto = studentInfoService.getDetail(req, null);
			if(tempDto.getData() == null){
				return ApiResultUtils.ERROR(-1, "学生信息不存在", null);
			}else{
				req = (StudentInfo) tempDto.getData();
			}
			List<Device> deviceList = deviceService.list(req.getSchoolId());
			for(Device device : deviceList){
				String url = "http://"+device.getDeviceIp()+":8080/eventNotification";
			  String data = "{"
			  +	"\"Name\" : \"personListRequest\","
			  +	"\"UUID\":\""+device.getDeviceUuid()+"\","
				+"\"Data\" :"
				+"{"
				+"\"Action\" : \"deletePerson\","
				+"\"PersonType\" : 2,"
				+"\"PersonId\": \""+person.getStudentId()+"\""
				+"}"
				+"}";
			  Map<String,String> header = new HashMap<String,String>();
				header.put("UUID", device.getDeviceUuid());
				String result = HttpClientUtil.postJson(url, data,header);
				System.out.println(result);
				JSONObject jsonObject = JSON.parseObject(result);
				int code = jsonObject.getInteger("Code");
				if(code == 1){//成功
					checkStudentService.delete(person.getStudentId());
				}
			}
				return ApiResultUtils.SUCCESS();
		} catch (Exception e) {
			// TODO 自动生成的 catch 块
			e.printStackTrace();
			return ApiResultUtils.ERROR(-1,"操作失败",null);
		}
	}


//	/**
//	 * 获取名单列表
//	 * @param person
//	 * @return
//	 */
//	@RequestMapping("/setHttp")
//	public ApiResult setHttp(@RequestBody AddPerson person){
//		try {
//
//			List<Device> deviceList = deviceService.list(req.getSchoolId());
//				String url = "http://"+device.getDeviceIp()+":8080/eventNotification";
//				String data = "{"
//						+	"\"Name\" : \"personListRequest\","
//						+	"\"UUID\":\""+device.getDeviceUuid()+"\","
//						+"\"Data\" :"
//						+"{"
//						+"\"Action\" : \"deletePerson\","
//						+"\"PersonType\" : 2,"
//						+"\"PersonId\": \""+person.getStudentId()+"\""
//						+"}"
//						+"}";
//				Map<String,String> header = new HashMap<String,String>();
//				header.put("UUID", device.getDeviceUuid());
//				String result = HttpClientUtil.postJson(url, data,header);
//				System.out.println(result);
//				JSONObject jsonObject = JSON.parseObject(result);
//				int code = jsonObject.getInteger("Code");
//				if(code == 1){//成功
//					checkStudentService.delete(person.getStudentId());
//				}
//			return ApiResultUtils.SUCCESS();
//		} catch (Exception e) {
//			// TODO 自动生成的 catch 块
//			e.printStackTrace();
//			return ApiResultUtils.ERROR(-1,"操作失败",null);
//		}
//	}


}
