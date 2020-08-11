package com.bjy.study.wxpay.dto;

import lombok.Data;

@Data
public class OrderResponse {

	private String appId;
	
	private long timeStamp;
	
	private String nonceStr;
	
	private String packageStr;
	
	private String signType;
	
	private String paySign;
	
	private String signature;
}
