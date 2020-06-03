package com.bjy.study.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dao.MenuMapper;
import com.bjy.study.dao.RoleMenuMapper;
import com.bjy.study.model.Menu;
import com.bjy.study.model.MenuExample;
import com.bjy.study.model.RoleMenu;
import com.bjy.study.model.RoleMenuExample;
import com.bjy.study.service.MenuService;
import com.bjy.study.util.ApiResultUtils;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class MenuServiceImpl implements MenuService {

	@Autowired
	private MenuMapper menuMapper;
	
	@Autowired
	private RoleMenuMapper roleMenuMapper;
	
	@Override
	public List<Menu> queryList() {
		MenuExample example = new MenuExample();
		return menuMapper.selectByExample(example);
	}

	@Override
	public List<Menu> queryUserMenu(Long id, Long schoolId) {
		RoleMenuExample example = new RoleMenuExample();
		RoleMenuExample.Criteria cri = example.createCriteria();
		cri.andSchoolIdEqualTo(schoolId);
		cri.andRoleIdEqualTo(id);
		List<RoleMenu> rmList = roleMenuMapper.selectByExample(example);
		
		List<Long> ids = new ArrayList<>();
		for(RoleMenu temp : rmList){
			ids.add(temp.getMenuId());
		}
		if(ids == null || ids.size() < 1){
			return null;
		}
		MenuExample exampleMenu = new MenuExample();
		MenuExample.Criteria menuCri = exampleMenu.createCriteria();
		menuCri.andIdIn(ids);
		return menuMapper.selectByExample(exampleMenu);
	}
	
	

}
