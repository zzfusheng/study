package com.bjy.study.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.bjy.study.dao.WeixinOpenidMapper;
import com.bjy.study.model.WeixinOpenid;
import com.bjy.study.model.WeixinOpenidExample;
import com.bjy.study.service.WeixinOpenidService;

import lombok.extern.slf4j.Slf4j;
@Slf4j
@Service
public class WeixinOpenidServiceImpl implements WeixinOpenidService {

	@Autowired
	private WeixinOpenidMapper weixinOpenidMapper;

	@Override
	public WeixinOpenid queryDetail(WeixinOpenid wxReq) {
		WeixinOpenidExample example = new WeixinOpenidExample();
		WeixinOpenidExample.Criteria cri = example.createCriteria();
		cri.andOpenIdEqualTo(wxReq.getOpenId());
		cri.andTypeEqualTo(wxReq.getType());// 1 家长 2 老师
		List<WeixinOpenid> result = weixinOpenidMapper.selectByExample(example);
		if(result == null || result.size() < 1) return null;
		return result.get(0);
	}

	@Async
	@Override
	public void add(WeixinOpenid wo) {
		WeixinOpenid result = queryDetail(wo);
		if(result == null){
			log.info("add openId:" + wo.getAccount()+"   "+wo.getOpenId());
			weixinOpenidMapper.insert(wo);
		}else{
			log.info("update openId:" + wo.getAccount()+"   "+wo.getOpenId());
			result.setAccount(wo.getAccount());
			weixinOpenidMapper.updateByPrimaryKeySelective(result);
		}
	}
}
