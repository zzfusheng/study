package com.bjy.study.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.camera.DeviceRsyncRequest;
import com.bjy.study.dto.req.DeviceAddReq;
import com.bjy.study.dto.req.DeviceListReq;
import com.bjy.study.dto.req.DeviceUpdateReq;
import com.bjy.study.model.Device;
import com.bjy.study.service.DeviceService;
import com.bjy.study.util.ApiResultUtils;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/device")
public class DeviceController {

	@Autowired
	DeviceService deviceService;
	
	/**
	 * 设备列表查询
	 * @param request
	 * @return
	 */
	@RequestMapping("/list")
	public ApiResult list(@RequestBody DeviceListReq req){
		List<Device> deviceList = deviceService.queryList(req);
		return ApiResultUtils.SUCCESS(deviceList, req.getPageDto());
	}
	
	
	/**
	 * 设备列表查询
	 * @param request
	 * @return
	 */
	@RequestMapping("/add")
	public ApiResult add(@RequestBody DeviceAddReq req){
		deviceService.add(req);
		return ApiResultUtils.SUCCESS();
	}
	
	/**
	 * 设备列表查询
	 * @param request
	 * @return
	 */
	@RequestMapping("/update")
	public ApiResult update(@RequestBody DeviceUpdateReq req){
		deviceService.update(req);
		return ApiResultUtils.SUCCESS();
	}



	/**
	 * 设备删除
	 * @param req
	 * @return
	 */
	@RequestMapping("/delete")
	public ApiResult delete(@RequestBody DeviceUpdateReq req){
		deviceService.delete(req);
		return ApiResultUtils.SUCCESS();
	}
	
	
	/**
	 * 设备人脸信息同步
	 * @param request
	 * @return
	 */
	@RequestMapping("/rsync")
	public ApiResult rsync(@RequestBody DeviceRsyncRequest req){
		return deviceService.rsync(req);
	}



	/**
	 * 设备心跳信息查询报警
	 * @param request
	 * @return
	 */
	@RequestMapping("/deviceHeart.task")
	public ApiResult heart(HttpServletRequest request){
		deviceService.queryDeviceHeart();
		return ApiResultUtils.SUCCESS();
	}


	/**
	 * 设备心跳信息查询报警
	 *
	 * @return
	 */
	@RequestMapping("/deviceHeartList.json")
	public ApiResult deviceHeartList(){
		return  deviceService.queryDeviceHeartList();
	}
}
