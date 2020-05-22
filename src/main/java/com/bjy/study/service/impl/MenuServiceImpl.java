package com.bjy.study.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bjy.study.dao.MenuDao;
import com.bjy.study.dto.BaseLoginUser;
import com.bjy.study.model.Menu;
import com.bjy.study.service.MenuService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MenuServiceImpl implements MenuService {

	@Autowired
	private MenuDao menuDao;
	
	@Override
	public void queryUserMenu(BaseLoginUser baseLoginUser) {
		List<Menu> userMenus = menuDao.queryUserMenu(baseLoginUser.getRoleId(), baseLoginUser.getSchoolId());
		baseLoginUser.setMenuList(userMenus);
	}

}
