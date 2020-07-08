package com.bjy.study.controller;

import javax.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bjy.study.dto.camera.RegisterRequest;


/**
 * 摄像机
 * @author zm
 *
 */
@RestController
@RequestMapping("/camera")
public class CameraController {


	/**
	 * 注册
	 * @param request
	 * @return
	 */
	@RequestMapping("/register")
	public String register(HttpServletRequest request){
		System.out.println(request);
		RegisterRequest req = new RegisterRequest();
		return String.format(
				"{\"Name\":\"%s\",\"TimeStamp\":%s,\"Data\":{\"Session\":\"%s\",\"ServerVersion\":\"%s\"},\"Code\":%s,\"Message\":\"%s\"}", 
				"registerResponse",
				System.currentTimeMillis()/1000L,
				req.getDeviceUUID()+"_"+Long.toString(System.currentTimeMillis()/1000L),
				"1.1.14",
				1,
				"SUCCESS");
	}
	
	/**
	 * 心跳
	 * @param request
	 * @return
	 */
	@RequestMapping("/keepalive")
	public String keepalive(HttpServletRequest request){
		return String.format("","");
	}
	
	/**
	 * 抓拍消息
	 * @param request
	 * @return
	 */
	@RequestMapping("/captureinfo")
	public String captureinfo(HttpServletRequest request){
		return String.format("","");
	}
}
