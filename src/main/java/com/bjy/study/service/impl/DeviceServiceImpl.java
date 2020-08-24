package com.bjy.study.service.impl;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.bjy.study.common.ApiResult;
import com.bjy.study.common.PageDto;
import com.bjy.study.dao.DeviceMapper;
import com.bjy.study.dao.StudentInfoMapper;
import com.bjy.study.dto.camera.DeviceRsyncRequest;
import com.bjy.study.dto.req.DeviceAddReq;
import com.bjy.study.dto.req.DeviceListReq;
import com.bjy.study.dto.req.DeviceUpdateReq;
import com.bjy.study.model.Device;
import com.bjy.study.model.DeviceExample;
import com.bjy.study.model.StudentInfo;
import com.bjy.study.service.DeviceService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.HttpClientUtil;
import com.bjy.study.util.LoginUtils;
import com.bjy.study.util.RedisUtil;
import com.sun.org.apache.xerces.internal.impl.dv.util.Base64;

import lombok.extern.slf4j.Slf4j;

/**
 * 服务实现类
 * @author zm
 *
 */
@Slf4j
@Service
public class DeviceServiceImpl implements DeviceService{
	
	@Autowired
	private RedisUtil redisUtil;
	
	
	@Autowired
	private DeviceMapper deviceMapper;
	
	@Autowired
	private StudentInfoMapper studentInfoMapper;

	@Override
	public Device queryDetail(String deviceId) {
		DeviceExample example = new DeviceExample();
		DeviceExample.Criteria cri = example.createCriteria();
		cri.andDeviceIdEqualTo(deviceId);
		List<Device> list = deviceMapper.selectByExample(example);
		return list.isEmpty() ? null: list.get(0);
	}

	@Override
	public void add(Device device) {
		deviceMapper.insert(device);
		redisUtil.remove("DEVICE_LIST_"+device.getSchoolId());
	}

	@Override
	public void update(Device device) {
		deviceMapper.updateByPrimaryKey(device);
		redisUtil.remove("DEVICE_LIST_"+device.getSchoolId());
	}

	@Override
	public List<Device> list(Long schoolId) {
		Object obj = redisUtil.get("DEVICE_LIST_"+schoolId);
		if(obj == null){
			DeviceExample example = new DeviceExample();
			DeviceExample.Criteria cri = example.createCriteria();
			cri.andSchoolIdEqualTo(schoolId);
			List<Device> list = deviceMapper.selectByExample(example);
			redisUtil.set("DEVICE_LIST_"+schoolId,list);
			return list;
		}else{
			return (List<Device>) obj;
		}
		
	}

	@Override
	public List<Device> queryList(DeviceListReq req) {
		if(req.getPageDto() == null) {
			req.setPageDto(new PageDto());
		}
		DeviceExample example = new DeviceExample();
		DeviceExample.Criteria cri = example.createCriteria();
		cri.andSchoolIdEqualTo(LoginUtils.getCurrentUser().getSchoolId());
		cri.andIsDeletedEqualTo(0);
		if(StringUtils.isNotEmpty(req.getName())) cri.andNameLike("%"+req.getName()+"%");
		int rowNum = deviceMapper.countByExample(example);
		//查询数据总数
        int beginNum = (req.getPageDto().getPageNum() - 1) * (req.getPageDto().getPageSize());
        int pageSize = req.getPageDto().getPageSize();
        example.setLimitStart(beginNum);
        example.setLimitEnd(pageSize);
		List<Device> list = deviceMapper.selectByExample(example);
		PageDto pageDto = req.getPageDto();
        pageDto.setCount(rowNum);
        pageDto.setCurPageCount(list == null ? 0 : list.size());
		return list;
	}

	@Override
	public void add(DeviceAddReq req) {
		Device device = new Device();
		BeanUtils.copyProperties(req, device);
		device.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		deviceMapper.insert(device);
		redisUtil.remove("DEVICE_LIST_"+device.getSchoolId());
	}

	@Override
	public void update(DeviceUpdateReq req) {
		Device device = new Device();
		BeanUtils.copyProperties(req, device);
		device.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		deviceMapper.updateByPrimaryKeySelective(device);
		redisUtil.remove("DEVICE_LIST_"+device.getSchoolId());
	}


	@Override
	public void delete(DeviceUpdateReq req) {
		Device device = new Device();
		BeanUtils.copyProperties(req, device);
		device.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		device.setIsDeleted(1);
		deviceMapper.updateByPrimaryKeySelective(device);
		redisUtil.remove("DEVICE_LIST_"+device.getSchoolId());

	}


	@Override
	public ApiResult rsync(DeviceRsyncRequest req) {
		Device device = deviceMapper.selectByPrimaryKey(req.getDeviceId());
		if(device == null) return ApiResultUtils.ERROR(-1, "设备不存在", null);
		if(cleanPersonList(device,2)){
			log.info(device.getName()+"名单库清空成功");
		}else{
			log.info(device.getName()+"名单库清空失败");
			return ApiResultUtils.ERROR(-1, "名单库清空失败", null);
		}
		//查询需要同的数据
		List<StudentInfo> studentInfoList = studentInfoMapper.deviceRsync(device.getSchoolId());
		if(studentInfoList == null || studentInfoList.size() <1){
			return ApiResultUtils.ERROR(-1, "无需要同步的数据", null);
		}
		String url = "http://"+device.getDeviceIp()+":8080/eventNotification";
		String reqJson ="{\"Name\" : \"personListRequest\",\"UUID\":\""+device.getDeviceUuid()+"\",\"Data\" :{\"Action\" : \"addPerson\",\"PersonType\" : 2,\"PersonInfo\" :";
		List<String> personInfoJson = new ArrayList<>();
		for(StudentInfo temp : studentInfoList){
			byte[] pcByte = null;
			try {
				pcByte = HttpClientUtil.download(temp.getPic());
				if(pcByte == null || pcByte.length < 1){
					log.info("图片读取为空："+temp.getPic());
					continue;
				}else{
					log.info("图片读取成功："+temp.getPic());
				}
			} catch (Exception e1) {
				e1.printStackTrace();
			}
			String data = "{"
						+	"\"Name\" : \"personListRequest\","
						+	"\"UUID\":\""+device.getDeviceUuid()+"\","
						+	"\"Data\" :{"
						+	"\"Action\" : \"addPerson\","
						+	"\"PersonType\" : "+2+","
						+	"\"PersonInfo\" :"
						+	"{"
						+	"\"PersonCover\":1,"
						+	"\"PersonId\" : \""+temp.getId()+"\","
						+	"\"PersonName\":\""+temp.getName()+"\","
						+	"\"Sex\": "+(temp.getSex().equals("女")? 2:1)+","
						+	"\"IDCard\":\""+temp.getStudentNumber()+"\","
						+	"\"Nation\":\""+temp.getNation()+"\","
						+	"\"Birthday\":\""+temp.getBirthday()+"\","
						+	"\"Phone\":\""+temp.getTelNumber()+"\","
						+	"\"Address\":\""+temp.getAddressNow()+"\","
						+	"\"LimitTime\": 0,"
						+	"\"PersonPhoto\" :\""+Base64.encode(pcByte)+"\","
						+	"\"PersonExtension\":{"
						+	"\"PersonData1\":\""+temp.getSchoolId()+"\","
						+	"\"PersonData2\":\""+temp.getClassId()+"\"" 
						+	"}"
						+	"}}}";
			Map<String,String> header = new HashMap<String,String>();
			header.put("UUID", device.getDeviceUuid());
			String result;
			try {
				result = HttpClientUtil.postJson(url, data,header);
				JSONObject jsonObject = JSON.parseObject(result);
				int code = jsonObject.getInteger("Code");
				if(code == 1){//成功
					log.info(temp.getName()+"人脸添加成功");
				}else{
					log.info(temp.getName()+"人脸添加失败");
				}
			} catch (Exception e) {
				log.info(temp.getName()+"人脸添加失败");
				continue;
			}
			try {
				Thread.sleep(1000);
				log.info("停顿一秒");
			} catch (Exception e) {
				log.info("停顿一秒报错");
				continue;
			}
		}
		return ApiResultUtils.SUCCESS();
	}



	private boolean cleanPersonList(Device device, int type){
		String url = "http://"+device.getDeviceIp()+":8080/eventNotification";
		Map<String,String> header = new HashMap<String,String>();
		header.put("UUID", device.getDeviceUuid());
		String data = "{\"Name\" : \"personListRequest\",\"UUID\" : \""+device.getDeviceUuid()+"\",\"Data\" :{\"Action\" : \"deletePersonList\",\"PersonType\" : "+type+"}}";
		String result;
		try {
			result = HttpClientUtil.postJson(url, data,header);
			System.out.println(result);
			JSONObject jsonObject = JSON.parseObject(result);
			int code = jsonObject.getInteger("Code");
			if(code == 1){//成功
				log.info(device.getName()+"人脸列表清空成功");
				return true;
			}else{
				log.info(device.getName()+"人脸列表清空失败");
				return false;
			}
		} catch (Exception e) {
			log.info(device.getName()+"人脸列表清空报错");
			return false;
		}
	}
	

	private byte[] readPic(String url){
		FileInputStream inputStream = null;
		OutputStream out = null;
		log.info("根据图片url获取图片base64:"+url);
        try {
			//读取本地图片输入流  
			inputStream = new FileInputStream(url);  
			int i = inputStream.available();  
			byte[] buff = new byte[i];  //byte数组用于存放图片字节数据  
			return buff;
		} catch (Exception e) {
			e.printStackTrace();
			log.info("图片读取失败");
			return null;
		}
	        
	}
	
    
    
}
