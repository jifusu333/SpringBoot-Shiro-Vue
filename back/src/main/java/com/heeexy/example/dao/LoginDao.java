package com.heeexy.example.dao;

import com.alibaba.fastjson.JSONObject;
import com.heeexy.example.dto.session.SessionUserInfo;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

/**
 * @author: heeexy
 * @description: 登录相关dao
 * @date: 2017/10/24 11:02
 */
public interface LoginDao {
    /**
     * 根据用户名和密码查询对应的用户
     */
    JSONObject checkUser(@Param("username") String username, @Param("password") String password);

    /**
     * 根据用户名查询用户（用于登录检查）
     */
    JSONObject getUserByUsername(@Param("username") String username);

    /**
     * 更新密码错误次数
     */
    int updatePasswordErrorCount(@Param("userId") int userId, @Param("count") int count);

    /**
     * 更新锁定时间
     */
    int updateLockTime(@Param("userId") int userId, @Param("lockUntilTime") java.sql.Timestamp lockUntilTime);

    /**
     * 重置密码错误次数和锁定时间
     */
    int resetPasswordErrorAndLock(@Param("userId") int userId);

    /**
     * 更新最后登录信息
     */
    int updateLastLoginInfo(JSONObject jsonObject);

    /**
     * 检查用户是否是管理员
     */
    boolean isAdmin(@Param("userId") int userId);

    /**
     * 获取所有管理员用户
     */
    Set<Integer> getAllAdminUserIds();

    /**
     * 获取用户的白名单规则
     */
    List<JSONObject> getUserWhitelist(@Param("userId") int userId);

    SessionUserInfo getUserInfo(String username);

    Set<String> getAllMenu();

    Set<String> getAllPermissionCode();

    /**
     * 更新用户个人信息
     */
    int updateUserInfo(JSONObject jsonObject);
}
