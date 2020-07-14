package com.bjy.study.dto.camera;

import lombok.Data;

@Data
public class CommonRequest {
	
	private String deviceId;

	private String name;
	
	private String uuid;
	
	private String session;
	
	private Long timeStamp;
	
	private String sign;
}
