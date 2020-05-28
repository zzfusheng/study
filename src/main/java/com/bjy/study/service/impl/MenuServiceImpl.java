package com.bjy.study.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dao.MenuDao;
import com.bjy.study.dto.BaseLoginUser;
import com.bjy.study.model.Menu;
import com.bjy.study.service.MenuService;
import com.bjy.study.util.ApiResultUtils;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MenuServiceImpl implements MenuService {

	@Autowired
	private MenuDao menuDao;
	
	@Override
	public List<Menu> queryUserMenu(Long roleId,Long schoolId) {
		List<Menu> userMenus = menuDao.queryUserMenu(roleId, schoolId);
		return userMenus;
	}

	@Override
	public ApiResult queryList(Long schoolId) {
		 List<Menu> list = menuDao.qryList(schoolId);
		 return ApiResultUtils.SUCCESS(list, null);
	}

}
