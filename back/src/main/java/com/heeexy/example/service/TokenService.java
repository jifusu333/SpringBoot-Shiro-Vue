package com.heeexy.example.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.heeexy.example.config.exception.CommonJsonException;
import com.heeexy.example.dao.LoginDao;
import com.heeexy.example.dto.session.SessionUserInfo;
import com.heeexy.example.util.StringTools;
import com.heeexy.example.util.constants.ErrorEnum;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TokenService {

    @Autowired
    Cache<String, SessionUserInfo> cacheMap;

    @Autowired
    LoginDao loginDao;

    /**
     * 用户登录验证通过后(sso/帐密),生成token,记录用户已登录的状态
     */
    public String generateToken(String username) {
        MDC.put("username", username);
        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 20);
        //设置用户信息缓存
        setCache(token, username);
        return token;
    }

    /**
     * 检查用户是否在线
     * 通过检查缓存中是否存在该用户的有效token
     */
    public boolean isUserOnline(int userId) {
        if (cacheMap == null) {
            return false;
        }
        return cacheMap.asMap().values().stream()
                .anyMatch(userInfo -> userInfo.getUserId() == userId);
    }

    /**
     * 获取所有在线用户的ID
     */
    public Set<Integer> getOnlineUserIds() {
        if (cacheMap == null) {
            return new HashSet<>();
        }
        return cacheMap.asMap().values().stream()
                .map(SessionUserInfo::getUserId)
                .collect(Collectors.toSet());
    }

    /**
     * 清除指定用户的所有有效token
     * 用于管理员禁用用户时强制用户下线
     */
    public void invalidateUserTokens(int userId) {
        if (cacheMap == null) {
            return;
        }
        Set<String> tokensToInvalidate = cacheMap.asMap().entrySet().stream()
                .filter(entry -> entry.getValue().getUserId() == userId)
                .map(entry -> entry.getKey())
                .collect(Collectors.toSet());
        
        for (String token : tokensToInvalidate) {
            cacheMap.invalidate(token);
        }
        log.info("已清除用户ID {} 的 {} 个有效token", userId, tokensToInvalidate.size());
    }

    public SessionUserInfo getUserInfo() {
        String token = MDC.get("token");
        return getUserInfoFromCache(token);
    }

    /**
     * 根据token查询用户信息
     * 如果token无效,会抛未登录的异常
     */
    private SessionUserInfo getUserInfoFromCache(String token) {
        if (StringTools.isNullOrEmpty(token)) {
            throw new CommonJsonException(ErrorEnum.E_20011);
        }
        log.debug("根据token从缓存中查询用户信息,{}", token);
        SessionUserInfo info = cacheMap.getIfPresent(token);
        if (info == null) {
            log.info("没拿到缓存 token={}", token);
            throw new CommonJsonException(ErrorEnum.E_20011);
        }
        return info;
    }

    private void setCache(String token, String username) {
        SessionUserInfo info = getUserInfoByUsername(username);
        log.info("设置用户信息缓存:token={} , username={}, info={}", token, username, info);
        cacheMap.put(token, info);
    }

    /**
     * 退出登录时,将token置为无效
     */
    public void invalidateToken() {
        String token = MDC.get("token");
        if (!StringTools.isNullOrEmpty(token)) {
            cacheMap.invalidate(token);
        }
        log.debug("退出登录,清除缓存:token={}", token);
    }

    private SessionUserInfo getUserInfoByUsername(String username) {
        SessionUserInfo userInfo = loginDao.getUserInfo(username);
        if (userInfo.getRoleIds().contains(1)) {
            //管理员,查出全部按钮和权限码
            userInfo.setMenuList(loginDao.getAllMenu());
            userInfo.setPermissionList(loginDao.getAllPermissionCode());
        }
        return userInfo;
    }
}
