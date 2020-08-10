package com.bjy.study.wxpay.dto;

import lombok.Data;

@Data
public class ConfirmOrderParam {

	private String ip;//用户ip
	
	private Long productId;//商品编号
	
	private String code;//用户code
	
	
}
