package com.bjy.study.service.impl;

import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bjy.study.common.PageDto;
import com.bjy.study.dao.DeviceMapper;
import com.bjy.study.dto.req.DeviceAddReq;
import com.bjy.study.dto.req.DeviceListReq;
import com.bjy.study.dto.req.DeviceUpdateReq;
import com.bjy.study.model.Device;
import com.bjy.study.model.DeviceExample;
import com.bjy.study.service.DeviceService;
import com.bjy.study.util.LoginUtils;
import com.bjy.study.util.RedisUtil;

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
	

	
    
    
}
