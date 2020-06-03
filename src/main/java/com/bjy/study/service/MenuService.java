package com.bjy.study.service;


import java.util.List;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dto.BaseLoginUser;
import com.bjy.study.model.Menu;

public interface MenuService {

	List<Menu> queryList();

	List<Menu> queryUserMenu(Long id, Long schoolId);

}
