package com.heeexy.example.dao;

import com.alibaba.fastjson.JSONObject;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 邮件Dao层
 */
public interface MailDao {

    /**
     * 统计收件箱邮件总数
     */
    int countMails(JSONObject jsonObject);

    /**
     * 收件箱邮件列表
     */
    List<JSONObject> listMails(JSONObject jsonObject);

    /**
     * 统计发件箱邮件总数
     */
    int countSentMails(JSONObject jsonObject);

    /**
     * 发件箱邮件列表
     */
    List<JSONObject> listSentMails(JSONObject jsonObject);

    /**
     * 新增邮件
     */
    int addMail(JSONObject jsonObject);

    /**
     * 标记已读
     */
    int markAsRead(@Param("id") int id);

    /**
     * 标记所有未读邮件为已读
     */
    int markAllAsRead(@Param("userId") int userId);

    /**
     * 统计未读邮件数量
     */
    int countUnreadMails(@Param("userId") int userId);

    /**
     * 获取邮件详情
     */
    JSONObject getMailById(@Param("id") int id);

    /**
     * 删除邮件（逻辑删除）
     */
    int deleteMail(@Param("id") int id);

    /**
     * 查询用户列表（用于选择收件人）
     */
    List<JSONObject> listUsersForSelect(@Param("excludeUserId") int excludeUserId);

    /**
     * 根据用户名查询用户
     */
    JSONObject getUserByUsername(@Param("username") String username);
}
