package com.heeexy.example.service;

import com.alibaba.fastjson.JSONObject;
import com.heeexy.example.config.exception.CommonJsonException;
import com.heeexy.example.dao.LoginDao;
import com.heeexy.example.dao.UserDao;
import com.heeexy.example.dto.session.SessionUserInfo;
import com.heeexy.example.util.CommonUtil;
import com.heeexy.example.util.constants.ErrorEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * @author: heeexy
 * @description: 登录service实现类
 * @date: 2017/10/24 11:53
 */
@Service
@Slf4j
public class LoginService {

    @Autowired
    private LoginDao loginDao;
    @Autowired
    private UserDao userDao;
    @Autowired
    private TokenService tokenService;

    /**
     * 登录表单提交
     */
    public JSONObject authLogin(JSONObject jsonObject) {
        String username = jsonObject.getString("username");
        String password = jsonObject.getString("password");
        JSONObject info = new JSONObject();
        JSONObject user = loginDao.checkUser(username, password);
        if (user == null) {
            throw new CommonJsonException(ErrorEnum.E_10010);
        }
        String token = tokenService.generateToken(username);
        info.put("token", token);
        return CommonUtil.successJson(info);
    }

    /**
     * 查询当前登录用户的权限等信息
     */
    public JSONObject getInfo() {
        SessionUserInfo userInfo = tokenService.getUserInfo();
        log.info(userInfo.toString());
        return CommonUtil.successJson(userInfo);
    }

    /**
     * 退出登录
     */
    public JSONObject logout() {
        tokenService.invalidateToken();
        return CommonUtil.successJson();
    }

    /**
     * 注册用户
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject register(JSONObject jsonObject) {
        int exist = userDao.queryExistUsername(jsonObject);
        if (exist > 0) {
            throw new CommonJsonException(ErrorEnum.E_10009);
        }
        String roleType = jsonObject.getString("roleType");
        int roleId;
        if ("admin".equals(roleType)) {
            String inviteCode = jsonObject.getString("inviteCode");
            if (inviteCode == null || !"123456".equals(inviteCode)) {
                throw new CommonJsonException(ErrorEnum.E_10006);
            }
            roleId = 1;
        } else {
            roleId = 5;
        }
        List<Integer> roleIds = new ArrayList<>();
        roleIds.add(roleId);
        jsonObject.put("roleIds", roleIds);
        userDao.addUser(jsonObject);
        userDao.batchAddUserRole(jsonObject);
        return CommonUtil.successJson();
    }

    /**
     * 更新个人信息
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject updateInfo(JSONObject jsonObject) {
        SessionUserInfo userInfo = tokenService.getUserInfo();
        jsonObject.put("userId", userInfo.getUserId());
        loginDao.updateUserInfo(jsonObject);
        return CommonUtil.successJson();
    }
}
