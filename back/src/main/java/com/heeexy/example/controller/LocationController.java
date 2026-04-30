package com.heeexy.example.controller;

import com.alibaba.fastjson.JSONObject;
import com.heeexy.example.config.annotation.RequiresPermissions;
import com.heeexy.example.service.LocationService;
import com.heeexy.example.util.CommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 定位管理Controller
 */
@RestController
@RequestMapping("/location")
public class LocationController {

    @Autowired
    private LocationService locationService;

    /**
     * 查询用户定位列表（仅管理员）
     */
    @RequiresPermissions("location:list")
    @GetMapping("/listLocations")
    public JSONObject listLocations(HttpServletRequest request) {
        return locationService.listLocations(CommonUtil.request2Json(request));
    }

    /**
     * 保存用户定位（所有用户都可以更新自己的定位）
     */
    @PostMapping("/saveLocation")
    public JSONObject saveLocation(@RequestBody JSONObject requestJson) {
        CommonUtil.hasAllRequired(requestJson, "latitude,longitude");
        return locationService.saveLocation(requestJson);
    }

    /**
     * 获取当前用户的定位
     */
    @GetMapping("/getMyLocation")
    public JSONObject getMyLocation() {
        return locationService.getMyLocation();
    }
}
