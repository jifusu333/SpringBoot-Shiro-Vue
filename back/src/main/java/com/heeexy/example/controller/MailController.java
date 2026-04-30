package com.heeexy.example.controller;

import com.alibaba.fastjson.JSONObject;
import com.heeexy.example.service.MailService;
import com.heeexy.example.util.CommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 邮件Controller
 */
@RestController
@RequestMapping("/mail")
public class MailController {

    @Autowired
    private MailService mailService;

    /**
     * 获取邮件列表
     */
    @GetMapping("/list")
    public JSONObject listMails(HttpServletRequest request) {
        return mailService.listMails(CommonUtil.request2Json(request));
    }

    /**
     * 获取未读邮件数量
     */
    @GetMapping("/unreadCount")
    public JSONObject getUnreadCount() {
        return mailService.getUnreadCount();
    }

    /**
     * 标记邮件已读
     */
    @PostMapping("/markAsRead")
    public JSONObject markAsRead(@RequestBody JSONObject requestJson) {
        CommonUtil.hasAllRequired(requestJson, "id");
        return mailService.markAsRead(requestJson.getIntValue("id"));
    }

    /**
     * 标记所有邮件已读
     */
    @PostMapping("/markAllAsRead")
    public JSONObject markAllAsRead() {
        return mailService.markAllAsRead();
    }

    /**
     * 获取邮件详情
     */
    @GetMapping("/detail")
    public JSONObject getMailDetail(HttpServletRequest request) {
        JSONObject jsonObject = CommonUtil.request2Json(request);
        CommonUtil.hasAllRequired(jsonObject, "id");
        return mailService.getMailDetail(jsonObject.getIntValue("id"));
    }

    /**
     * 删除邮件
     */
    @PostMapping("/delete")
    public JSONObject deleteMail(@RequestBody JSONObject requestJson) {
        CommonUtil.hasAllRequired(requestJson, "id");
        return mailService.deleteMail(requestJson.getIntValue("id"));
    }
}
