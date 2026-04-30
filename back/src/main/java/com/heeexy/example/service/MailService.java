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
     * 获取当前用户ID
     */
    private int getCurrentUserId() {
        SessionUserInfo userInfo = tokenService.getUserInfo();
        return userInfo.getUserId();
    }

    /**
     * 获取当前用户昵称
     */
    private String getCurrentUserNickname() {
        SessionUserInfo userInfo = tokenService.getUserInfo();
        return userInfo.getNickname();
    }

    /**
     * 获取收件箱邮件列表
     */
    public JSONObject listInboxMails(JSONObject jsonObject) {
        jsonObject.put("userId", getCurrentUserId());
        CommonUtil.fillPageParam(jsonObject);
        int count = mailDao.countMails(jsonObject);
        List<JSONObject> list = mailDao.listMails(jsonObject);
        return CommonUtil.successPage(jsonObject, list, count);
    }

    /**
     * 获取发件箱邮件列表
     */
    public JSONObject listSentMails(JSONObject jsonObject) {
        jsonObject.put("userId", getCurrentUserId());
        CommonUtil.fillPageParam(jsonObject);
        int count = mailDao.countSentMails(jsonObject);
        List<JSONObject> list = mailDao.listSentMails(jsonObject);
        return CommonUtil.successPage(jsonObject, list, count);
    }

    /**
     * 获取未读邮件数量
     */
    public JSONObject getUnreadCount() {
        int count = mailDao.countUnreadMails(getCurrentUserId());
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
        mailDao.markAllAsRead(getCurrentUserId());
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
     * 获取用户列表（用于选择收件人）
     */
    public JSONObject listUsersForSelect() {
        List<JSONObject> users = mailDao.listUsersForSelect(getCurrentUserId());
        return CommonUtil.successJson(users);
    }

    /**
     * 发送邮件给其他用户
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject sendMail(JSONObject jsonObject) {
        CommonUtil.hasAllRequired(jsonObject, "toUserId,title,content");

        int toUserId = jsonObject.getIntValue("toUserId");
        String title = jsonObject.getString("title");
        String content = jsonObject.getString("content");

        if (toUserId == getCurrentUserId()) {
            return CommonUtil.errorJson(com.heeexy.example.util.constants.ErrorEnum.E_90003, "不能给自己发送邮件");
        }

        JSONObject mail = new JSONObject();
        mail.put("fromUserId", getCurrentUserId());
        mail.put("toUserId", toUserId);
        mail.put("title", title);
        mail.put("content", content);
        mail.put("mailType", 3);
        mailDao.addMail(mail);

        return CommonUtil.successJson();
    }

    /**
     * 回复邮件
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject replyMail(JSONObject jsonObject) {
        CommonUtil.hasAllRequired(jsonObject, "originalMailId,content");

        int originalMailId = jsonObject.getIntValue("originalMailId");
        String content = jsonObject.getString("content");

        JSONObject originalMail = mailDao.getMailById(originalMailId);
        if (originalMail == null) {
            return CommonUtil.errorJson(com.heeexy.example.util.constants.ErrorEnum.E_90003, "原邮件不存在");
        }

        Integer fromUserId = originalMail.getInteger("fromUserId");
        if (fromUserId == null) {
            return CommonUtil.errorJson(com.heeexy.example.util.constants.ErrorEnum.E_90003, "该邮件是系统邮件，无法回复");
        }

        JSONObject mail = new JSONObject();
        mail.put("fromUserId", getCurrentUserId());
        mail.put("toUserId", fromUserId);
        mail.put("title", "回复: " + originalMail.getString("title"));
        mail.put("content", content);
        mail.put("mailType", 3);
        mailDao.addMail(mail);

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
