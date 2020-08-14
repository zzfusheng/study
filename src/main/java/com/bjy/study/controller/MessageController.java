package com.bjy.study.controller;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.req.MessageReq;
import com.bjy.study.dto.req.SendMessageReq;
import com.bjy.study.dto.req.UserMessageReq;
import com.bjy.study.service.MessageService;
import com.bjy.study.util.ApiResultUtils;

@RestController
@RequestMapping("/message")
public class MessageController {

	@Autowired
	private MessageService messageService;
	
	
	@RequestMapping("/send")
	public ApiResult send(@RequestBody SendMessageReq req){
		req.validate();
		if(StringUtils.isEmpty(req.getMsg()))
			return ApiResultUtils.ERROR(-1, "信息不能为空", null);
		if(messageService.send(req))
			return ApiResultUtils.SUCCESS();
		else
			return ApiResultUtils.ERROR(-1, "发送失败", null);
	}
	
	@RequestMapping("/list")
	public ApiResult list(@RequestBody MessageReq req){
		try {
			return ApiResultUtils.SUCCESS(messageService.list(req),req.getPageDto());
		} catch (Exception e) {
			e.printStackTrace();
			return ApiResultUtils.ERROR(-1, "数据查询失败", null);
		}
	}
	
	@RequestMapping("/userMessageList")
	public ApiResult userMessageList(@RequestBody UserMessageReq req){
		try {
			return ApiResultUtils.SUCCESS(messageService.userMessageList(req),req.getPageDto());
		} catch (Exception e) {
			e.printStackTrace();
			return ApiResultUtils.ERROR(-1, "数据查询失败", null);
		}
	}
}
