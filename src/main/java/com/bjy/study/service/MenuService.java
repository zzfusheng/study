package com.bjy.study.service;


import java.util.List;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.BaseLoginUser;
import com.bjy.study.model.Menu;

public interface MenuService {

	
	public List<Menu> queryUserMenu(Long roleId,Long schoolId);

	/**
	 * 根据登录人查询所在学校所有菜单信息
	 * @param schoolId
	 * @return
	 */
	public ApiResult queryList(Long schoolId);
}
