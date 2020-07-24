package com.bjy.study.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bjy.study.dao.DeviceMapper;
import com.bjy.study.model.Device;
import com.bjy.study.model.DeviceExample;
import com.bjy.study.service.DeviceService;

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
	}

	@Override
	public void update(Device device) {
		deviceMapper.updateByPrimaryKey(device);
	}

	@Override
	public List<Device> list(Long schoolId) {
		DeviceExample example = new DeviceExample();
		DeviceExample.Criteria cri = example.createCriteria();
		cri.andIsUsingEqualTo(1);//再用
		cri.andSchoolIdEqualTo(schoolId);
		return deviceMapper.selectByExample(example);
	}
	

	
    
    
}
