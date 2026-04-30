package com.heeexy.example.dao;

import com.alibaba.fastjson.JSONObject;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 邮件Dao层
 */
public interface MailDao {

    /**
     * 统计邮件总数
     */
    int countMails(JSONObject jsonObject);

    /**
     * 邮件列表
     */
    List<JSONObject> listMails(JSONObject jsonObject);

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
}
