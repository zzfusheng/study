package com.bjy.study.dto.req;

import com.google.common.base.Preconditions;

import lombok.Data;

@Data
public class DeviceUpdateReq {
	private Long id;//标识
	
	private String name;//设备名称
	
	private String deviceId;//设备编号
	
	private Integer inOrOut;// 1 进校设备  2 出校设备;
	
	public void submit(){
		Preconditions.checkArgument(null != id, "设备标识不能为空");
	}
}
