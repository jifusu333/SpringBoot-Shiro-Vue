package com.heeexy.example.service;

import com.alibaba.fastjson.JSONObject;
import com.heeexy.example.dao.ForumDao;
import com.heeexy.example.dao.MailDao;
import com.heeexy.example.dao.UserDao;
import com.heeexy.example.util.CommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 核心数据服务
 */
@Service
public class DashboardService {

    @Autowired
    private UserDao userDao;

    @Autowired
    private ForumDao forumDao;

    @Autowired
    private MailDao mailDao;

    /**
     * 获取核心数据
     */
    public JSONObject getCoreData() {
        JSONObject result = new JSONObject();

        JSONObject query = new JSONObject();
        query.put("userId", 0);

        int totalUsers = userDao.countUser(new JSONObject());
        int totalPosts = forumDao.countPosts(new JSONObject());
        int totalTrashPosts = forumDao.countTrashPosts(new JSONObject());

        result.put("totalUsers", totalUsers);
        result.put("totalPosts", totalPosts);
        result.put("totalTrashPosts", totalTrashPosts);

        return CommonUtil.successJson(result);
    }

    /**
     * 获取用户数据统计
     */
    public JSONObject getUserStats() {
        JSONObject result = new JSONObject();

        JSONObject query = new JSONObject();
        int totalUsers = userDao.countUser(query);
        List<JSONObject> allRoles = userDao.getAllRoles();

        result.put("totalUsers", totalUsers);
        result.put("roles", allRoles);

        return CommonUtil.successJson(result);
    }

    /**
     * 获取内容数据统计
     */
    public JSONObject getContentStats() {
        JSONObject result = new JSONObject();

        JSONObject postQuery = new JSONObject();
        int totalPosts = forumDao.countPosts(postQuery);
        int totalTrashPosts = forumDao.countTrashPosts(postQuery);

        postQuery.put("type", 1);
        int normalPosts = forumDao.countPosts(postQuery);

        postQuery.put("type", 2);
        int announcementPosts = forumDao.countPosts(postQuery);

        result.put("totalPosts", totalPosts);
        result.put("normalPosts", normalPosts);
        result.put("announcementPosts", announcementPosts);
        result.put("trashPosts", totalTrashPosts);

        return CommonUtil.successJson(result);
    }

    /**
     * 获取当前页面的核心数据
     */
    public JSONObject getPageStats(String pageType) {
        JSONObject result = new JSONObject();

        switch (pageType) {
            case "forum":
                result.put("type", "论坛");
                result.put("totalPosts", forumDao.countPosts(new JSONObject()));
                result.put("totalTrashPosts", forumDao.countTrashPosts(new JSONObject()));
                break;
            case "mail":
                result.put("type", "邮件");
                JSONObject mailQuery = new JSONObject();
                mailQuery.put("userId", 0);
                result.put("totalUsers", userDao.countUser(new JSONObject()));
                break;
            case "user":
                result.put("type", "用户管理");
                result.put("totalUsers", userDao.countUser(new JSONObject()));
                break;
            default:
                result.put("type", "系统");
                result.put("totalUsers", userDao.countUser(new JSONObject()));
                result.put("totalPosts", forumDao.countPosts(new JSONObject()));
        }

        return CommonUtil.successJson(result);
    }
}