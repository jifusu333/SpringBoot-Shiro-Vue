package com.heeexy.example.service;

import com.alibaba.fastjson.JSONObject;
import com.heeexy.example.dao.UserStatusDao;
import com.heeexy.example.util.CommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * 用户状态管理服务
 */
@Service
public class UserStatusService {

    @Autowired
    private UserStatusDao userStatusDao;

    @Autowired
    private TokenService tokenService;

    /**
     * 获取用户状态列表
     */
    public JSONObject listUserStatus(JSONObject jsonObject) {
        CommonUtil.fillPageParam(jsonObject);
        int count = userStatusDao.countUsers(jsonObject);
        List<JSONObject> list = userStatusDao.listUsers(jsonObject);
        
        Set<Integer> onlineUserIds = tokenService.getOnlineUserIds();
        for (JSONObject user : list) {
            int userId = user.getIntValue("userId");
            user.put("isOnline", onlineUserIds.contains(userId));
        }
        
        return CommonUtil.successPage(jsonObject, list, count);
    }

    /**
     * 更新登录状态
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject updateLoginStatus(JSONObject jsonObject) {
        int userId = jsonObject.getIntValue("userId");
        int loginStatus = jsonObject.getIntValue("loginStatus");
        userStatusDao.updateLoginStatus(userId, loginStatus);
        
        if (loginStatus == 0) {
            tokenService.invalidateUserTokens(userId);
        }
        
        return CommonUtil.successJson();
    }

    /**
     * 解锁用户
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject unlockUser(JSONObject jsonObject) {
        int userId = jsonObject.getIntValue("userId");
        userStatusDao.unlockUser(userId);
        return CommonUtil.successJson();
    }

    /**
     * 获取用户状态详情
     */
    public JSONObject getUserStatusDetail(JSONObject jsonObject) {
        int userId = jsonObject.getIntValue("userId");
        JSONObject userStatus = userStatusDao.getUserStatusById(userId);
        return CommonUtil.successJson(userStatus);
    }
}
