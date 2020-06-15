package com.bjy.study.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bjy.study.common.ApiResult;
import com.bjy.study.common.PageDto;
import com.bjy.study.dao.MenuMapper;
import com.bjy.study.dao.RoleDao;
import com.bjy.study.dao.RoleMenuMapper;
import com.bjy.study.dao.UserClassesMapper;
import com.bjy.study.dto.req.RoleReq;
import com.bjy.study.dto.req.UpdateRoleMenuReq;
import com.bjy.study.model.Menu;
import com.bjy.study.model.Role;
import com.bjy.study.model.RoleMenu;
import com.bjy.study.model.RoleMenuExample;
import com.bjy.study.model.UserClassesExample;
import com.bjy.study.service.MenuService;
import com.bjy.study.service.RoleService;
import com.bjy.study.service.UserClassesService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;

@Service
public class RoleServiceImpl implements RoleService {

	@Autowired
	private RoleDao roleDao;
	
	@Autowired
	private MenuService menuService;
	
	@Autowired
	private UserClassesMapper userClassesMapper;
	
	@Autowired
	private RoleMenuMapper roleMenuMapper;
	
	@Override
	public ApiResult queryList(RoleReq req) {
		if(req.getPageDto() == null){
			req.setPageDto( new PageDto());
		}
		int count = roleDao.queryListCount(req, LoginUtils.getCurrentUser().getSchoolId());
		if(count == 0){
			return ApiResultUtils.SUCCESS(null, req.getPageDto());
		}
		List<Role> dataList =  roleDao.queryList(req,LoginUtils.getCurrentUser().getSchoolId(),(req.getPageDto().getPageNum()-1)*req.getPageDto().getPageSize(),req.getPageDto().getPageSize());
		req.getPageDto().setCount(count);
		req.getPageDto().setCurPageCount(dataList == null ? 0 : dataList.size());
		return ApiResultUtils.SUCCESS(dataList, req.getPageDto());
	}

	@Override
	public void add(Role role) throws Exception{
		role.validate();
		roleDao.add(role);
	}

	@Override
	public void update(Role role) {
		role.validateUpdate();
		roleDao.update(role);
	}

	@Override
	public ApiResult queryRoleMenu(RoleReq req) {
		RoleMenuExample example = new RoleMenuExample();
		RoleMenuExample.Criteria cri = example.createCriteria();
		cri.andSchoolIdEqualTo(LoginUtils.getCurrentUser().getSchoolId());
		cri.andRoleIdEqualTo(req.getRoleId());
		List<RoleMenu> roleMenu =  roleMenuMapper.selectByExample(example);
//		List<RoleMenu> roleMenu = roleDao.qryRoleMenu(req.getRoleId(),LoginUtils.getCurrentUser().getSchoolId());
		List<Menu> menuList = menuService.queryList();
		Map<String,Object> data = new HashMap<>();
		data.put("menuList", menuList);
		data.put("roleMenu", roleMenu);
		return ApiResultUtils.SUCCESS(data, null);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ApiResult updateRoleMenu(UpdateRoleMenuReq req) {
		//删除之前配置
		roleDao.deleteRoleMenu(LoginUtils.getCurrentUser().getSchoolId(), req.getRoleId());
		//新增配置
		if(req.getList() != null && req.getList().size() > 0){
			for(RoleMenu temp : req.getList()){
				temp.setRoleId(req.getRoleId());
				temp.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
			}
		}
		roleMenuMapper.insertBatch(req.getList());
		return ApiResultUtils.SUCCESS();
	}

	@Override
	public int roleUserCount(Long roleId) {
		return roleDao.roleUserCount(LoginUtils.getCurrentUser().getSchoolId(),roleId);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void delete(Long roleId) {
		//删除 角色关系
		UserClassesExample example = new UserClassesExample();
		UserClassesExample.Criteria cri =  example.createCriteria();
		cri.andSchoolIdEqualTo(LoginUtils.getCurrentUser().getSchoolId());
		cri.andRoleIdEqualTo(roleId);
		userClassesMapper.deleteByExample(example);
		//删除角色
		roleDao.deleteRoleMenu(LoginUtils.getCurrentUser().getSchoolId(), roleId);
		//删除角色
		roleDao.deleteRole(LoginUtils.getCurrentUser().getSchoolId(), roleId);
	}

	@Override
	public List<Role> queryList(List<Long> roleIdList,Long schoolId) {
		return roleDao.queryListByIds(roleIdList,schoolId);
	}

}
