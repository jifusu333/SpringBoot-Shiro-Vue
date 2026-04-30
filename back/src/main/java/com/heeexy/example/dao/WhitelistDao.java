package com.heeexy.example.dao;

import com.alibaba.fastjson.JSONObject;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 白名单管理Dao层
 */
public interface WhitelistDao {

    /**
     * 统计白名单总数
     */
    int countWhitelists(JSONObject jsonObject);

    /**
     * 白名单列表
     */
    List<JSONObject> listWhitelists(JSONObject jsonObject);

    /**
     * 新增白名单
     */
    int addWhitelist(JSONObject jsonObject);

    /**
     * 更新白名单
     */
    int updateWhitelist(JSONObject jsonObject);

    /**
     * 删除白名单（逻辑删除）
     */
    int deleteWhitelist(@Param("id") int id);

    /**
     * 获取白名单详情
     */
    JSONObject getWhitelistById(@Param("id") int id);

    /**
     * 获取用户的所有白名单
     */
    List<JSONObject> getWhitelistsByUserId(@Param("userId") int userId);
}
