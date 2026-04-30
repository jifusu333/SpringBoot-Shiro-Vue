package com.heeexy.example.controller;

import com.alibaba.fastjson.JSONObject;
import com.heeexy.example.service.ReportService;
import com.heeexy.example.util.CommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 举报相关Controller
 */
@RestController
@RequestMapping("/report")
public class ReportController {

    @Autowired
    private ReportService reportService;

    /**
     * 查询举报列表（仅管理员）
     */
    @GetMapping("/list")
    public JSONObject listReports(HttpServletRequest request) {
        return reportService.listReports(CommonUtil.request2Json(request));
    }

    /**
     * 查询举报详情（仅管理员）
     */
    @GetMapping("/detail")
    public JSONObject getReportDetail(HttpServletRequest request) {
        return reportService.getReportDetail(CommonUtil.request2Json(request));
    }

    /**
     * 提交举报
     */
    @PostMapping("/submit")
    public JSONObject submitReport(@RequestBody JSONObject requestJson) {
        CommonUtil.hasAllRequired(requestJson, "targetType,targetId,reportReason");
        return reportService.submitReport(requestJson);
    }

    /**
     * 处理举报（仅管理员）
     */
    @PostMapping("/handle")
    public JSONObject handleReport(@RequestBody JSONObject requestJson) {
        CommonUtil.hasAllRequired(requestJson, "id,handleResult,handleRemark");
        return reportService.handleReport(requestJson);
    }

    /**
     * 获取待处理举报数量（仅管理员）
     */
    @GetMapping("/pendingCount")
    public JSONObject getPendingReportCount() {
        return reportService.getPendingReportCount();
    }
}