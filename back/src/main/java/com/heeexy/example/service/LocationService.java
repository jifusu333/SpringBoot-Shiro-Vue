package com.heeexy.example.service;

import com.alibaba.fastjson.JSONObject;
import com.heeexy.example.dao.LocationDao;
import com.heeexy.example.dto.session.SessionUserInfo;
import com.heeexy.example.util.CommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 定位管理Service
 */
@Service
public class LocationService {

    @Autowired
    private LocationDao locationDao;

    @Autowired
    private TokenService tokenService;

    /**
     * 查询用户定位列表
     */
    public JSONObject listLocations(JSONObject jsonObject) {
        CommonUtil.fillPageParam(jsonObject);
        int count = locationDao.countLocations(jsonObject);
        List<JSONObject> list = locationDao.listLocations(jsonObject);
        return CommonUtil.successPage(jsonObject, list, count);
    }

    /**
     * 保存用户定位
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject saveLocation(JSONObject jsonObject) {
        SessionUserInfo userInfo = tokenService.getUserInfo();
        int userId = userInfo.getUserId();
        jsonObject.put("userId", userId);
        jsonObject.put("nickname", userInfo.getNickname());

        // 检查是否已存在定位记录
        JSONObject existingLocation = locationDao.getLocationByUserId(userId);
        if (existingLocation != null) {
            // 更新现有记录
            jsonObject.put("id", existingLocation.getIntValue("id"));
            locationDao.updateLocation(jsonObject);
        } else {
            // 新增记录
            locationDao.addLocation(jsonObject);
        }
        return CommonUtil.successJson();
    }

    /**
     * 获取当前用户的定位
     */
    public JSONObject getMyLocation() {
        SessionUserInfo userInfo = tokenService.getUserInfo();
        int userId = userInfo.getUserId();
        JSONObject location = locationDao.getLocationByUserId(userId);
        if (location == null) {
            location = new JSONObject();
        }
        return CommonUtil.successJson(location);
    }
}
