package com.bjy.study.service;

import com.bjy.study.model.WeixinOpenid;

public interface WeixinOpenidService {

	WeixinOpenid queryDetail(WeixinOpenid wxReq);

	void add(WeixinOpenid wo);

}
