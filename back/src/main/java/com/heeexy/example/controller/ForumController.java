package com.heeexy.example.controller;

import com.alibaba.fastjson.JSONObject;
import com.heeexy.example.service.ForumService;
import com.heeexy.example.util.CommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 论坛相关Controller
 */
@RestController
@RequestMapping("/forum")
public class ForumController {

    @Autowired
    private ForumService forumService;

    /**
     * 查询帖子列表（包括公告）
     */
    @GetMapping("/listPosts")
    public JSONObject listPosts(HttpServletRequest request) {
        return forumService.listPosts(CommonUtil.request2Json(request));
    }

    /**
     * 查询回收站帖子列表（仅管理员）
     */
    @GetMapping("/listTrashPosts")
    public JSONObject listTrashPosts(HttpServletRequest request) {
        return forumService.listTrashPosts(CommonUtil.request2Json(request));
    }

    /**
     * 查询帖子详情
     */
    @GetMapping("/getPost")
    public JSONObject getPost(HttpServletRequest request) {
        return forumService.getPost(CommonUtil.request2Json(request));
    }

    /**
     * 新增帖子（普通留言）
     */
    @PostMapping("/addPost")
    public JSONObject addPost(@RequestBody JSONObject requestJson) {
        CommonUtil.hasAllRequired(requestJson, "title,content");
        return forumService.addPost(requestJson);
    }

    /**
     * 新增公告（仅管理员）
     */
    @PostMapping("/addAnnouncement")
    public JSONObject addAnnouncement(@RequestBody JSONObject requestJson) {
        CommonUtil.hasAllRequired(requestJson, "title,content");
        return forumService.addAnnouncement(requestJson);
    }

    /**
     * 删除帖子（移入回收站，仅管理员）
     */
    @PostMapping("/deletePost")
    public JSONObject deletePost(@RequestBody JSONObject requestJson) {
        CommonUtil.hasAllRequired(requestJson, "id");
        return forumService.deletePost(requestJson);
    }

    /**
     * 恢复帖子（从回收站恢复，仅管理员）
     */
    @PostMapping("/restorePost")
    public JSONObject restorePost(@RequestBody JSONObject requestJson) {
        CommonUtil.hasAllRequired(requestJson, "id");
        return forumService.restorePost(requestJson);
    }

    /**
     * 永久删除帖子（仅管理员）
     */
    @PostMapping("/permanentDeletePost")
    public JSONObject permanentDeletePost(@RequestBody JSONObject requestJson) {
        CommonUtil.hasAllRequired(requestJson, "id");
        return forumService.permanentDeletePost(requestJson);
    }

    /**
     * 查询回复列表
     */
    @GetMapping("/listReplies")
    public JSONObject listReplies(HttpServletRequest request) {
        return forumService.listReplies(CommonUtil.request2Json(request));
    }

    /**
     * 新增回复
     */
    @PostMapping("/addReply")
    public JSONObject addReply(@RequestBody JSONObject requestJson) {
        CommonUtil.hasAllRequired(requestJson, "postId,content");
        return forumService.addReply(requestJson);
    }

    /**
     * 删除回复（仅管理员或作者本人）
     */
    @PostMapping("/deleteReply")
    public JSONObject deleteReply(@RequestBody JSONObject requestJson) {
        CommonUtil.hasAllRequired(requestJson, "id");
        return forumService.deleteReply(requestJson);
    }

    /**
     * 获取当前用户权限信息
     */
    @GetMapping("/getUserPermissions")
    public JSONObject getUserPermissions() {
        return forumService.getUserPermissions();
    }
}
