package com.heeexy.example.dao;

import com.alibaba.fastjson.JSONObject;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 举报Dao层
 */
public interface ReportDao {

    /**
     * 统计举报总数
     */
    int countReports(JSONObject jsonObject);

    /**
     * 举报列表
     */
    List<JSONObject> listReports(JSONObject jsonObject);

    /**
     * 根据ID获取举报
     */
    JSONObject getReportById(@Param("id") int id);

    /**
     * 新增举报
     */
    int addReport(JSONObject jsonObject);

    /**
     * 更新举报状态（处理举报）
     */
    int updateReport(JSONObject jsonObject);

    /**
     * 获取所有管理员用户ID
     */
    List<Integer> listAdminUserIds();
}