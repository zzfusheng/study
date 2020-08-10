package com.bjy.study.wxpay.service;

import com.bjy.study.common.ApiResult;
import com.bjy.study.wxpay.dto.ConfirmOrderParam;

public interface WeiXinPayService {

	/**
	 * 订单支付
	 * @param orderParam
	 * @return
	 */
	ApiResult payjsapi(ConfirmOrderParam orderParam);

	/**
	 * 回调函数
	 * @param xml_review_result
	 * @return
	 */
	String weixinReceive(String xml_review_result);

	
	
}
