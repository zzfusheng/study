package com.bjy.study.service;

import java.util.List;

import com.bjy.study.model.Device;

/**
 * {设备表}业务服务接口
 * @author zm
 *
 */
public interface DeviceService {
	
	/**
	 * 根据设备标识查询设备
	 * @param deviceId
	 * @return
	 */
	Device queryDetail(String deviceId);

	/**
	 * 新增设备
	 * @param device
	 */
	void add(Device device);

	/**
	 * 修改设备
	 * @param device
	 */
	void update(Device device);

	List<Device> list(Long schoolId);
	
	
}
