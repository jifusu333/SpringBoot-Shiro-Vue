package com.heeexy.example.dao;

import com.alibaba.fastjson.JSONObject;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户状态管理Dao层
 */
public interface UserStatusDao {

    /**
     * 统计用户总数
     */
    int countUsers(JSONObject jsonObject);

    /**
     * 用户列表（带状态信息）
     */
    List<JSONObject> listUsers(JSONObject jsonObject);

    /**
     * 更新登录状态
     */
    int updateLoginStatus(@Param("userId") int userId, @Param("loginStatus") int loginStatus);

    /**
     * 解锁用户
     */
    int unlockUser(@Param("userId") int userId);

    /**
     * 获取用户状态详情
     */
    JSONObject getUserStatusById(@Param("userId") int userId);
}
