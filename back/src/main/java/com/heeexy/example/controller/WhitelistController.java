package com.heeexy.example.controller;

import com.alibaba.fastjson.JSONObject;
import com.heeexy.example.config.annotation.RequiresPermissions;
import com.heeexy.example.service.WhitelistService;
import com.heeexy.example.util.CommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 白名单管理Controller
 */
@RestController
@RequestMapping("/whitelist")
public class WhitelistController {

    @Autowired
    private WhitelistService whitelistService;

    /**
     * 获取白名单列表
     */
    @RequiresPermissions("whitelist:list")
    @GetMapping("/list")
    public JSONObject listWhitelists(HttpServletRequest request) {
        return whitelistService.listWhitelists(CommonUtil.request2Json(request));
    }

    /**
     * 新增白名单
     */
    @RequiresPermissions("whitelist:add")
    @PostMapping("/add")
    public JSONObject addWhitelist(@RequestBody JSONObject requestJson) {
        return whitelistService.addWhitelist(requestJson);
    }

    /**
     * 更新白名单
     */
    @RequiresPermissions("whitelist:add")
    @PostMapping("/update")
    public JSONObject updateWhitelist(@RequestBody JSONObject requestJson) {
        return whitelistService.updateWhitelist(requestJson);
    }

    /**
     * 删除白名单
     */
    @RequiresPermissions("whitelist:delete")
    @PostMapping("/delete")
    public JSONObject deleteWhitelist(@RequestBody JSONObject requestJson) {
        CommonUtil.hasAllRequired(requestJson, "id");
        return whitelistService.deleteWhitelist(requestJson);
    }

    /**
     * 获取白名单详情
     */
    @RequiresPermissions("whitelist:list")
    @GetMapping("/detail")
    public JSONObject getWhitelistDetail(HttpServletRequest request) {
        return whitelistService.getWhitelistDetail(CommonUtil.request2Json(request));
    }
}
