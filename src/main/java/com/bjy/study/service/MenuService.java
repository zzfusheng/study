package com.bjy.study.service;


import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.BaseLoginUser;

public interface MenuService {

	
	public void queryUserMenu(BaseLoginUser baseLoginUser);

	/**
	 * 根据登录人查询所在学校所有菜单信息
	 * @param schoolId
	 * @return
	 */
	public ApiResult queryList(Long schoolId);
}
