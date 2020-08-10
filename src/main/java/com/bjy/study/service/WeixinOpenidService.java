package com.bjy.study.service;

import java.util.List;

import com.bjy.study.model.WeixinOpenid;

public interface WeixinOpenidService {

	WeixinOpenid queryDetail(WeixinOpenid wxReq);
	
	WeixinOpenid queryDetailByAccount(String account);

	void add(WeixinOpenid wo);

	List<WeixinOpenid> queryByAccountList(List<String> accountList);

}
