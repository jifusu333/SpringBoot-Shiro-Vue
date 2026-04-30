package com.heeexy.example.controller;

import com.alibaba.fastjson.JSONObject;
import com.heeexy.example.service.DashboardService;
import com.heeexy.example.util.CommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 核心数据Controller
 */
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * 获取核心数据
     */
    @GetMapping("/coreData")
    public JSONObject getCoreData() {
        return dashboardService.getCoreData();
    }

    /**
     * 获取用户数据统计
     */
    @GetMapping("/userStats")
    public JSONObject getUserStats() {
        return dashboardService.getUserStats();
    }

    /**
     * 获取内容数据统计
     */
    @GetMapping("/contentStats")
    public JSONObject getContentStats() {
        return dashboardService.getContentStats();
    }

    /**
     * 获取当前页面的核心数据
     */
    @GetMapping("/pageStats")
    public JSONObject getPageStats(HttpServletRequest request) {
        String pageType = CommonUtil.request2Json(request).getString("pageType");
        return dashboardService.getPageStats(pageType);
    }
}