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

	@Override
	public void add(WeixinOpenid wo) {
		WeixinOpenidExample example = new WeixinOpenidExample();
		WeixinOpenidExample.Criteria cri = example.createCriteria();
		cri.andAccountEqualTo(wo.getAccount());
		cri.andTypeEqualTo(wo.getType());// 1 家长 2 老师
		List<WeixinOpenid> result = weixinOpenidMapper.selectByExample(example);
		if(result == null || result.size() <1){
			log.info("add openId:" + wo.getAccount()+"   "+wo.getOpenId());
			weixinOpenidMapper.insert(wo);
		}else{
			log.info("update openId:" + wo.getAccount()+"   "+wo.getOpenId());
			if(result.get(0).getOpenId().equals(wo.getOpenId())){
				return;
			}
			WeixinOpenid temp = result.get(0);
			temp.setOpenId(wo.getOpenId());
			weixinOpenidMapper.updateByPrimaryKeySelective(temp);
		}
	}

	@Override
	public List<WeixinOpenid> queryByAccountList(List<String> accountList) {
		WeixinOpenidExample example = new WeixinOpenidExample();
		WeixinOpenidExample.Criteria cri = example.createCriteria();
		cri.andAccountIn(accountList);
		cri.andTypeEqualTo(1);// 1 家长 2 老师
		List<WeixinOpenid> result = weixinOpenidMapper.selectByExample(example);
		if(result == null || result.size() < 1) return null;
		return result;
	}

	@Override
	public WeixinOpenid queryDetailByAccount(String account) {
		WeixinOpenidExample example = new WeixinOpenidExample();
		WeixinOpenidExample.Criteria cri = example.createCriteria();
		cri.andTypeEqualTo(1);// 1 家长 2 老师
		cri.andAccountEqualTo(account);
		List<WeixinOpenid> result = weixinOpenidMapper.selectByExample(example);
		if(result == null || result.size() < 1) return null;
		return result.get(0);
	}
}
