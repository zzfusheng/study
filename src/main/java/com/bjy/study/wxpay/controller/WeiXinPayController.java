package com.bjy.study.wxpay.controller;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bjy.study.common.ApiResult;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.wxpay.dto.ConfirmOrderParam;
import com.bjy.study.wxpay.service.WeiXinPayService;
import com.bjy.study.wxpay.service.impl.WeiXinPayServiceImpl;
import com.bjy.study.wxpay.util.IpUtil;
import com.bjy.study.wxpay.util.WeixinPayUtil;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequestMapping("/wx/wxpay")
public class WeiXinPayController {
	
	@Autowired
	private WeiXinPayService weiXinPayService;
	
	@RequestMapping("/toPay")
    public ApiResult  toPay(@RequestBody ConfirmOrderParam orderParam,HttpServletRequest request ,HttpServletResponse response) {
		if(StringUtils.isEmpty(orderParam.getCode())){
			return ApiResultUtils.ERROR(-1, "用户code获取失败。", null);
		}
		if(orderParam.getProductId() == null){
			return ApiResultUtils.ERROR(-1, "商品标识获取失败。", null);
		}
    	String ipAddr = IpUtil.getIpAddr(request);
    	orderParam.setIp(ipAddr);
    	log.info("toPay ip:" + orderParam.getIp()+"   productId:"+ orderParam.getProductId());
    	ApiResult result = weiXinPayService.payjsapi(orderParam);
        return ApiResultUtils.SUCCESS(result,null);
    }
	
	 @RequestMapping(value ="/notifyUrl")
	    public String weixinReceive(HttpServletRequest request,HttpServletResponse response){
	    	 String xml_review_result =WeixinPayUtil.getXmlRequest(request);
	         log.info("notifyUrl==call back:"+xml_review_result);
	        return weiXinPayService.weixinReceive(xml_review_result);
	    }
}
