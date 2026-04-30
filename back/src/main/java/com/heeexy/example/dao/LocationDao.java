package com.heeexy.example.dao;

import com.alibaba.fastjson.JSONObject;

import java.util.List;

/**
 * 定位管理Dao层
 */
public interface LocationDao {

    /**
     * 统计定位记录总数
     */
    int countLocations(JSONObject jsonObject);

    /**
     * 定位记录列表
     */
    List<JSONObject> listLocations(JSONObject jsonObject);

    /**
     * 根据用户ID获取定位
     */
    JSONObject getLocationByUserId(int userId);

    /**
     * 新增定位记录
     */
    int addLocation(JSONObject jsonObject);

    /**
     * 更新定位记录
     */
    int updateLocation(JSONObject jsonObject);
}
