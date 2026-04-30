package com.heeexy.example.dao;

import com.alibaba.fastjson.JSONObject;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 论坛Dao层
 */
public interface ForumDao {

    /**
     * 统计帖子总数
     */
    int countPosts(JSONObject jsonObject);

    /**
     * 帖子列表
     */
    List<JSONObject> listPosts(JSONObject jsonObject);

    /**
     * 统计回收站帖子总数
     */
    int countTrashPosts(JSONObject jsonObject);

    /**
     * 回收站帖子列表
     */
    List<JSONObject> listTrashPosts(JSONObject jsonObject);

    /**
     * 根据ID获取帖子
     */
    JSONObject getPostById(int id);

    /**
     * 新增帖子
     */
    int addPost(JSONObject jsonObject);

    /**
     * 删除帖子（移入回收站）
     */
    int moveToTrash(@Param("id") int id);

    /**
     * 恢复帖子（从回收站恢复）
     */
    int restoreFromTrash(@Param("id") int id);

    /**
     * 永久删除帖子
     */
    int permanentDeletePost(@Param("id") int id);

    /**
     * 清理过期的回收站帖子（超过7天）
     */
    int cleanExpiredTrashPosts();

    /**
     * 统计回复总数
     */
    int countReplies(JSONObject jsonObject);

    /**
     * 回复列表
     */
    List<JSONObject> listReplies(JSONObject jsonObject);

    /**
     * 根据ID获取回复
     */
    JSONObject getReplyById(int id);

    /**
     * 新增回复
     */
    int addReply(JSONObject jsonObject);

    /**
     * 删除回复（逻辑删除）
     */
    int deleteReply(JSONObject jsonObject);

    /**
     * 根据帖子ID删除所有回复
     */
    int deleteRepliesByPostId(JSONObject jsonObject);
}
