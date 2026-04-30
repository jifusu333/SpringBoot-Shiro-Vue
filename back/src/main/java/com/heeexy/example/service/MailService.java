package com.heeexy.example.service;

import com.alibaba.fastjson.JSONObject;
import com.heeexy.example.dao.MailDao;
import com.heeexy.example.dto.session.SessionUserInfo;
import com.heeexy.example.util.CommonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 邮件服务
 */
@Service
@Slf4j
public class MailService {

    @Autowired
    private MailDao mailDao;

    @Autowired
    private TokenService tokenService;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    /**
     * 获取邮件列表
     */
    public JSONObject listMails(JSONObject jsonObject) {
        SessionUserInfo userInfo = tokenService.getUserInfo();
        jsonObject.put("userId", userInfo.getUserId());
        CommonUtil.fillPageParam(jsonObject);
        int count = mailDao.countMails(jsonObject);
        List<JSONObject> list = mailDao.listMails(jsonObject);
        return CommonUtil.successPage(jsonObject, list, count);
    }

    /**
     * 获取未读邮件数量
     */
    public JSONObject getUnreadCount() {
        SessionUserInfo userInfo = tokenService.getUserInfo();
        int count = mailDao.countUnreadMails(userInfo.getUserId());
        JSONObject result = new JSONObject();
        result.put("unreadCount", count);
        return CommonUtil.successJson(result);
    }

    /**
     * 标记邮件已读
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject markAsRead(int id) {
        mailDao.markAsRead(id);
        return CommonUtil.successJson();
    }

    /**
     * 标记所有邮件已读
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject markAllAsRead() {
        SessionUserInfo userInfo = tokenService.getUserInfo();
        mailDao.markAllAsRead(userInfo.getUserId());
        return CommonUtil.successJson();
    }

    /**
     * 获取邮件详情
     */
    public JSONObject getMailDetail(int id) {
        JSONObject mail = mailDao.getMailById(id);
        if (mail != null && mail.getInteger("isRead") == 0) {
            mailDao.markAsRead(id);
        }
        return CommonUtil.successJson(mail);
    }

    /**
     * 删除邮件
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject deleteMail(int id) {
        mailDao.deleteMail(id);
        return CommonUtil.successJson();
    }

    /**
     * 发送系统邮件（内部方法）
     */
    @Transactional(rollbackFor = Exception.class)
    public void sendSystemMail(int toUserId, String title, String content, int mailType) {
        JSONObject mail = new JSONObject();
        mail.put("fromUserId", null);
        mail.put("toUserId", toUserId);
        mail.put("title", title);
        mail.put("content", content);
        mail.put("mailType", mailType);
        mailDao.addMail(mail);
    }

    /**
     * 批量发送系统邮件给管理员
     */
    @Transactional(rollbackFor = Exception.class)
    public void sendMailToAdmins(List<Integer> adminIds, String title, String content, int mailType) {
        for (int adminId : adminIds) {
            sendSystemMail(adminId, title, content, mailType);
        }
    }
}
