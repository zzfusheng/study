package com.bjy.study.service;

import java.util.List;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.camera.DeviceRsyncRequest;
import com.bjy.study.dto.req.DeviceAddReq;
import com.bjy.study.dto.req.DeviceListReq;
import com.bjy.study.dto.req.DeviceUpdateReq;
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

	/**
	 * 设备列表信息
	 * @param req
	 * @return
	 */
	List<Device> queryList(DeviceListReq req);

	/**
	 * 新增设备
	 * @param req
	 */
	void add(DeviceAddReq req);

	void update(DeviceUpdateReq req);

	ApiResult rsync(DeviceRsyncRequest req);


	void delete(DeviceUpdateReq req);

	void queryDeviceHeart();

	ApiResult queryDeviceHeartList();
}
