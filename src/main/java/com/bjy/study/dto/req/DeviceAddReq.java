package com.bjy.study.dto.req;

import com.google.common.base.Preconditions;

import lombok.Data;

@Data
public class DeviceAddReq {

	private String name;//设备名称
	
	private String deviceId;//设备编号
	
	private Integer inOrOut;// 1 进校  2 出校 
	
	public void submit(){
		Preconditions.checkArgument(null != name, "设备名称不能为空");
		Preconditions.checkArgument(null != deviceId, "设备编号不能为空");
	}
}

