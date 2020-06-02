package com.bjy.study.service.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bjy.study.common.ApiResult;
import com.bjy.study.common.Conf;
import com.bjy.study.dao.UserDao;
import com.bjy.study.dto.req.OpenAccountReq;
import com.bjy.study.dto.req.PwdUpdateReq;
import com.bjy.study.dto.req.UserRegistReq;
import com.bjy.study.dto.req.UserRegistRoleDto;
import com.bjy.study.dto.rsp.UserRoleClassRsp;
import com.bjy.study.model.GradeClassMap;
import com.bjy.study.model.User;
import com.bjy.study.model.UserClassMap;
import com.bjy.study.model.UserClasses;
import com.bjy.study.service.MessageService;
import com.bjy.study.service.UserClassesService;
import com.bjy.study.service.UserService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.CryptoUtil;
import com.bjy.study.util.LoginUtils;
import com.bjy.study.util.PasswordGenerator;

@Service
public class UserServiceImpl implements UserService {
	
	@Autowired
	private UserDao userDao;
	
	@Autowired
	private MessageService messageService;
	
	@Autowired
	private UserClassesService userClassessService;

	@Override
	public User queryUserByAccount(String account) throws Exception {
		return userDao.queryByAccount(account);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ApiResult regist(UserRegistReq req) throws Exception {
		req.validate();
		if(!isMobile(req.getPhone())){
			return ApiResultUtils.ERROR(1001004, "手机号码不规范。",null);
		}
		User qryUser = userDao.queryByAccount(req.getPhone());
		if(qryUser != null){
			return ApiResultUtils.ERROR(1001001, "账号已存在",null);
		}
		//用户增加
		User user = new User();
		user.setAccount(req.getPhone());
		user.setName(req.getName());
		user.setCreateTime(new Date());
		user.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		//生成 随机密码
		PasswordGenerator pg = new PasswordGenerator(8,1);
		String randomPwd = pg.generateRandomPassword();
		user.setPassword(CryptoUtil.encode(randomPwd));
		userDao.insert(user);
		// 设置用户与角色班级关系 
		List<UserClasses> list = new ArrayList<>();
		for(UserRegistRoleDto temp : req.getUserRoleList()){
			UserClasses dto = new UserClasses();
			dto.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
			dto.setUserId(user.getId());
			dto.setRoleId(temp.getRoleId());
			dto.setClassId(temp.getClassesId());
			list.add(dto);
		}
		userClassessService.insertBatch(list);
		
		//发送注册成功短信
		messageService.sendCode(req.getPhone(), String.format(Conf.REGIST_MSG, randomPwd));
		
		return ApiResultUtils.SUCCESS();
	}

	@Override
	public Collection<UserRoleClassRsp> queryUsers() {
		Map<Long,UserRoleClassRsp> result = new HashMap<>();
		List<UserClassMap> qryList = userDao.queryUsers(LoginUtils.getCurrentUser().getSchoolId());
		for(UserClassMap temp : qryList){
			if(result.containsKey(temp.getId())){
				result.get(temp.getId()).setClassName(result.get(temp.getId()).getClassName()+","+temp.getClassName());
			}else{
				UserRoleClassRsp rsp = new UserRoleClassRsp();
				BeanUtils.copyProperties(temp, rsp);
				result.put(rsp.getId(), rsp);
			}
		}
		return result.values();
	}

	@Override
	public List<GradeClassMap> queryClassIds(Long userId) {
		return userDao.queryClassIdsByUserId(userId);
	}

	@Override
	public boolean updatePwd(PwdUpdateReq req) {
		User user = userDao.queryByAccount(req.getAccount());
		if(user == null) 
			return false;
		int flag = userDao.updatePwd(req.getAccount(),CryptoUtil.encode(req.getNewPwd()));
		if(flag ==1) 
			return true;
		else 
			return false;
	}
	
	
	/** 
     * 手机号验证 
     *  
     * @param  str 
     * @return 验证通过返回true 
     */  
    private boolean isMobile(String str) {   
        Pattern p = null;  
        Matcher m = null;  
        boolean b = false;   
        p = Pattern.compile("^[1][3,4,5,6,7,8,9][0-9]{9}$"); // 验证手机号  
        m = p.matcher(str);  
        b = m.matches();   
        return b;  
    }

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void remove(Long id) {
		Long schoolId= LoginUtils.getCurrentUser().getSchoolId();
		//删除用户表 
		userDao.delete(id,schoolId);
		//删除用户关联表
		userClassessService.delete(id, schoolId);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ApiResult openAccount(OpenAccountReq req) {
		// 1   初始化用户
		
		// 2  初始化菜单
		
		// 3 初始化系统管理员角色
		
		// 4 初始化年级信息
		
		// 5 
		return null;
	} 

}
