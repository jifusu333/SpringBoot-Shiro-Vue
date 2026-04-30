package com.heeexy.example.service;

import com.alibaba.fastjson.JSONObject;
import com.heeexy.example.dao.ForumDao;
import com.heeexy.example.dto.session.SessionUserInfo;
import com.heeexy.example.util.CommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 论坛相关Service
 */
@Service
public class ForumService {

    @Autowired
    private ForumDao forumDao;

    @Autowired
    private TokenService tokenService;

    /**
     * 判断当前用户是否是管理员
     */
    private boolean isAdmin() {
        SessionUserInfo userInfo = tokenService.getUserInfo();
        return userInfo.getRoleIds().contains(1);
    }

    /**
     * 获取当前用户ID
     */
    private int getCurrentUserId() {
        SessionUserInfo userInfo = tokenService.getUserInfo();
        return userInfo.getUserId();
    }

    /**
     * 查询帖子列表
     */
    public JSONObject listPosts(JSONObject jsonObject) {
        CommonUtil.fillPageParam(jsonObject);
        int count = forumDao.countPosts(jsonObject);
        List<JSONObject> list = forumDao.listPosts(jsonObject);
        return CommonUtil.successPage(jsonObject, list, count);
    }

    /**
     * 查询回收站帖子列表
     */
    public JSONObject listTrashPosts(JSONObject jsonObject) {
        if (!isAdmin()) {
            return CommonUtil.errorJson(com.heeexy.example.util.constants.ErrorEnum.E_502);
        }
        CommonUtil.fillPageParam(jsonObject);
        int count = forumDao.countTrashPosts(jsonObject);
        List<JSONObject> list = forumDao.listTrashPosts(jsonObject);
        return CommonUtil.successPage(jsonObject, list, count);
    }

    /**
     * 查询帖子详情
     */
    public JSONObject getPost(JSONObject jsonObject) {
        CommonUtil.hasAllRequired(jsonObject, "id");
        JSONObject post = forumDao.getPostById(jsonObject.getIntValue("id"));
        if (post == null) {
            return CommonUtil.successJson(new JSONObject());
        }
        return CommonUtil.successJson(post);
    }

    /**
     * 新增帖子（普通留言）
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject addPost(JSONObject jsonObject) {
        SessionUserInfo userInfo = tokenService.getUserInfo();
        jsonObject.put("userId", userInfo.getUserId());
        jsonObject.put("nickname", userInfo.getNickname());
        jsonObject.put("type", 1);
        forumDao.addPost(jsonObject);
        return CommonUtil.successJson();
    }

    /**
     * 新增公告（仅管理员）
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject addAnnouncement(JSONObject jsonObject) {
        if (!isAdmin()) {
            return CommonUtil.errorJson(com.heeexy.example.util.constants.ErrorEnum.E_502);
        }
        SessionUserInfo userInfo = tokenService.getUserInfo();
        jsonObject.put("userId", userInfo.getUserId());
        jsonObject.put("nickname", userInfo.getNickname());
        jsonObject.put("type", 2);
        forumDao.addPost(jsonObject);
        return CommonUtil.successJson();
    }

    /**
     * 删除帖子（移入回收站，仅管理员）
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject deletePost(JSONObject jsonObject) {
        if (!isAdmin()) {
            return CommonUtil.errorJson(com.heeexy.example.util.constants.ErrorEnum.E_502);
        }
        int postId = jsonObject.getIntValue("id");
        forumDao.moveToTrash(postId);
        forumDao.deleteRepliesByPostId(jsonObject);
        return CommonUtil.successJson();
    }

    /**
     * 恢复帖子（从回收站恢复，仅管理员）
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject restorePost(JSONObject jsonObject) {
        if (!isAdmin()) {
            return CommonUtil.errorJson(com.heeexy.example.util.constants.ErrorEnum.E_502);
        }
        int postId = jsonObject.getIntValue("id");
        forumDao.restoreFromTrash(postId);
        return CommonUtil.successJson();
    }

    /**
     * 永久删除帖子（仅管理员）
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject permanentDeletePost(JSONObject jsonObject) {
        if (!isAdmin()) {
            return CommonUtil.errorJson(com.heeexy.example.util.constants.ErrorEnum.E_502);
        }
        int postId = jsonObject.getIntValue("id");
        forumDao.permanentDeletePost(postId);
        return CommonUtil.successJson();
    }

    /**
     * 定时任务：每天凌晨清理过期的回收站帖子（超过7天）
     */
    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void cleanExpiredTrashPosts() {
        int deletedCount = forumDao.cleanExpiredTrashPosts();
        if (deletedCount > 0) {
            System.out.println("已清理 " + deletedCount + " 个过期的回收站帖子");
        }
    }

    /**
     * 查询回复列表
     */
    public JSONObject listReplies(JSONObject jsonObject) {
        CommonUtil.fillPageParam(jsonObject);
        int count = forumDao.countReplies(jsonObject);
        List<JSONObject> list = forumDao.listReplies(jsonObject);
        return CommonUtil.successPage(jsonObject, list, count);
    }

    /**
     * 新增回复
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject addReply(JSONObject jsonObject) {
        SessionUserInfo userInfo = tokenService.getUserInfo();
        jsonObject.put("userId", userInfo.getUserId());
        jsonObject.put("nickname", userInfo.getNickname());
        forumDao.addReply(jsonObject);
        return CommonUtil.successJson();
    }

    /**
     * 删除回复（仅管理员或作者本人）
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject deleteReply(JSONObject jsonObject) {
        int replyId = jsonObject.getIntValue("id");
        JSONObject reply = forumDao.getReplyById(replyId);
        if (reply == null) {
            return CommonUtil.errorJson(com.heeexy.example.util.constants.ErrorEnum.E_90003);
        }
        int replyUserId = reply.getIntValue("userId");
        if (!isAdmin() && getCurrentUserId() != replyUserId) {
            return CommonUtil.errorJson(com.heeexy.example.util.constants.ErrorEnum.E_502);
        }
        forumDao.deleteReply(jsonObject);
        return CommonUtil.successJson();
    }

    /**
     * 获取当前用户权限信息
     */
    public JSONObject getUserPermissions() {
        JSONObject result = new JSONObject();
        result.put("isAdmin", isAdmin());
        result.put("userId", getCurrentUserId());
        return CommonUtil.successJson(result);
    }
}
