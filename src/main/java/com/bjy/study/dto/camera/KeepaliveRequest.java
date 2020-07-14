package com.bjy.study.dto.camera;

import java.io.Serializable;

import lombok.Data;

@Data
public class KeepaliveRequest implements Serializable {

	private String name; //名称 固定 "heartbeatRequest"
	
	private Long timeStamp;//Unix 时间戳(秒)
	
	private String deviceId;//设备序列号
	
	private String deviceUUID;//设备 UUID
	
	private String deviceMac;//设备 Mac 地址
	
	private String deviceIp;//设备 IP 地址
	
	private int deviceType;//设备类型
	
	private int channelNo;//通道数
	
	private String webVersion;//页面版本
	
	private String coreVersion;//主程序版本
	
	private String versionDate;//版本日期
	
	private String httpVersion;//HTTP 协议版本
	
	private String httpDate;//HTTP 协议版本日期
	
	private String session;
	
	private int heartbeatCount;
	
	private int captureCount;
}
