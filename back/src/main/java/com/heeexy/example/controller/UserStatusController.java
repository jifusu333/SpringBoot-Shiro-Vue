package com.heeexy.example.controller;

import com.alibaba.fastjson.JSONObject;
import com.heeexy.example.config.annotation.RequiresPermissions;
import com.heeexy.example.service.UserStatusService;
import com.heeexy.example.util.CommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 用户状态管理Controller
 */
@RestController
@RequestMapping("/userStatus")
public class UserStatusController {

    @Autowired
    private UserStatusService userStatusService;

    /**
     * 获取用户状态列表
     */
    @RequiresPermissions("userStatus:list")
    @GetMapping("/list")
    public JSONObject listUserStatus(HttpServletRequest request) {
        return userStatusService.listUserStatus(CommonUtil.request2Json(request));
    }

    /**
     * 更新登录状态
     */
    @RequiresPermissions("userStatus:update")
    @PostMapping("/updateLoginStatus")
    public JSONObject updateLoginStatus(@RequestBody JSONObject requestJson) {
        CommonUtil.hasAllRequired(requestJson, "userId,loginStatus");
        return userStatusService.updateLoginStatus(requestJson);
    }

    /**
     * 解锁用户
     */
    @RequiresPermissions("userStatus:update")
    @PostMapping("/unlock")
    public JSONObject unlockUser(@RequestBody JSONObject requestJson) {
        CommonUtil.hasAllRequired(requestJson, "userId");
        return userStatusService.unlockUser(requestJson);
    }

    /**
     * 获取用户状态详情
     */
    @RequiresPermissions("userStatus:list")
    @GetMapping("/detail")
    public JSONObject getUserStatusDetail(HttpServletRequest request) {
        return userStatusService.getUserStatusDetail(CommonUtil.request2Json(request));
    }
}
