package com.bjy.study.service.impl;

import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dao.UserDao;
import com.bjy.study.dto.req.PwdUpdateReq;
import com.bjy.study.dto.rsp.UserRoleClassRsp;
import com.bjy.study.model.GradeClassMap;
import com.bjy.study.model.User;
import com.bjy.study.model.UserClassMap;
import com.bjy.study.service.UserService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.CryptoUtil;
import com.bjy.study.util.LoginUtils;

@Service
public class UserServiceImpl implements UserService {
	
	@Autowired
	private UserDao userDao;

	@Override
	public User queryUserByAccount(String account) throws Exception {
		return userDao.queryByAccount(account);
	}

	@Override
	public ApiResult regist(User user) throws Exception {
		user.validate();
		User qryUser = userDao.queryByAccount(user.getAccount());
		if(qryUser != null){
			return ApiResultUtils.ERROR(1001001, "账号已存在",null);
		}
		user.setCreateTime(new Date());
		user.setSchoolId(1l);
		user.setPassword(CryptoUtil.encode(user.getPassword()));
		userDao.insert(user);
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

}
