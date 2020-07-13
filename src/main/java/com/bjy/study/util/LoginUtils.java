
package com.bjy.study.util;

import java.util.concurrent.TimeUnit;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.web.method.HandlerMethod;

import com.bjy.study.common.Conf;
import com.bjy.study.dto.BaseLoginUser;
import com.bjy.study.dto.ParentLoginUser;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class LoginUtils {

    public static final ThreadLocal<BaseLoginUser> currentUser = new InheritableThreadLocal<BaseLoginUser>();
    
    public static final ThreadLocal<ParentLoginUser> currentParentUser = new InheritableThreadLocal<ParentLoginUser>();
    
    public static void setCurrentUser(BaseLoginUser user) {
        currentUser.set(user);
    }
    
    public static void setParentCurrentUser(ParentLoginUser user) {
    	currentParentUser.set(user);
    }

    public static BaseLoginUser getCurrentUser() {
        BaseLoginUser loginUser = currentUser.get();
        return loginUser;
    }
    
    public static ParentLoginUser getParentCurrentUser() {
    	ParentLoginUser loginUser = currentParentUser.get();
        return loginUser;
    }

    private static Object getRedisValue(RedisTemplate<String, Object> redisTemplate, String key) {
        ValueOperations<String, Object> valueops = redisTemplate.opsForValue();
        Object value = valueops.get(key);
        return value;
    }

    public static void setRedisValue(RedisTemplate<String, Object> redisTemplate, String key, Object value,
        long timeout) {
        if (StringUtils.isBlank(key)) {
            return;
        }
        ValueOperations<String, Object> valueops = redisTemplate.opsForValue();
        valueops.set(key, value, timeout, TimeUnit.SECONDS);
    }

    public static void deleteRedisKey(RedisTemplate<String, Object> redisTemplate, String key) {
            if (StringUtils.isBlank(key)) {
                return;
            }
            redisTemplate.delete(key);//根据key删除缓存  
    }
    


    public static void initCurrentUser(RedisTemplate<String, Object> redisTemplate,
        String sysRedisPrefix) throws Exception {
        if (StringUtils.isNotBlank(sysRedisPrefix)) {
            Object user = getRedisValue(redisTemplate, sysRedisPrefix);
            if (user != null) {
                if (user instanceof BaseLoginUser) {
                    BaseLoginUser baseUser = (BaseLoginUser) user;
                    setCurrentUser(baseUser);
                    setRedisValue(redisTemplate, sysRedisPrefix, user, Conf.FRONT_SESSION_TIMEOUT);
                } else {
                    log.error("The user is not front system.");
                }
            }
        }
    }
    
    public static void initParentCurrentUser(RedisTemplate<String, Object> redisTemplate,
            String sysRedisPrefix) throws Exception {
            if (StringUtils.isNotBlank(sysRedisPrefix)) {
                Object user = getRedisValue(redisTemplate, sysRedisPrefix);
                if (user != null) {
                    if (user instanceof ParentLoginUser) {
                    	ParentLoginUser baseUser = (ParentLoginUser) user;
                    	setParentCurrentUser(baseUser);
                        setRedisValue(redisTemplate, sysRedisPrefix, user, Conf.FRONT_SESSION_TIMEOUT);
                    } else {
                        log.error("The user is not front system.");
                    }
                }
            }
        }

	public static void initWxCurrentUser(RedisTemplate<String, Object> redisTemplate, String sysRedisPrefix) {
		if (StringUtils.isNotBlank(sysRedisPrefix)) {
            Object user = getRedisValue(redisTemplate, sysRedisPrefix);
            if (user != null) {
                if (user instanceof BaseLoginUser) {
                    BaseLoginUser baseUser = (BaseLoginUser) user;
                    setCurrentUser(baseUser);
                } else {
                    log.error("The user is not front system.");
                }
            }
        }
		
	}
}
