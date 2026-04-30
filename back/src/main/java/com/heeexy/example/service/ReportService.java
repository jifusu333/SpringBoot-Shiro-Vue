package com.heeexy.example.service;

import com.alibaba.fastjson.JSONObject;
import com.heeexy.example.dao.ForumDao;
import com.heeexy.example.dao.ReportDao;
import com.heeexy.example.dto.session.SessionUserInfo;
import com.heeexy.example.util.CommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 举报相关Service
 */
@Service
public class ReportService {

    @Autowired
    private ReportDao reportDao;

    @Autowired
    private ForumDao forumDao;

    @Autowired
    private TokenService tokenService;

    @Autowired
    private MailService mailService;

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
     * 获取当前用户昵称
     */
    private String getCurrentUserNickname() {
        SessionUserInfo userInfo = tokenService.getUserInfo();
        return userInfo.getNickname();
    }

    /**
     * 查询举报列表
     */
    public JSONObject listReports(JSONObject jsonObject) {
        if (!isAdmin()) {
            return CommonUtil.errorJson(com.heeexy.example.util.constants.ErrorEnum.E_502);
        }
        CommonUtil.fillPageParam(jsonObject);
        int count = reportDao.countReports(jsonObject);
        List<JSONObject> list = reportDao.listReports(jsonObject);
        return CommonUtil.successPage(jsonObject, list, count);
    }

    /**
     * 查询举报详情
     */
    public JSONObject getReportDetail(JSONObject jsonObject) {
        if (!isAdmin()) {
            return CommonUtil.errorJson(com.heeexy.example.util.constants.ErrorEnum.E_502);
        }
        int reportId = jsonObject.getIntValue("id");
        JSONObject report = reportDao.getReportById(reportId);
        if (report == null) {
            return CommonUtil.errorJson(com.heeexy.example.util.constants.ErrorEnum.E_90003);
        }
        return CommonUtil.successJson(report);
    }

    /**
     * 提交举报（举报回复）
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject submitReport(JSONObject jsonObject) {
        CommonUtil.hasAllRequired(jsonObject, "targetType,targetId,reportReason");

        int targetType = jsonObject.getIntValue("targetType");
        int targetId = jsonObject.getIntValue("targetId");

        if (targetType != 2) {
            return CommonUtil.errorJson(com.heeexy.example.util.constants.ErrorEnum.E_90003, "目前只支持举报回复");
        }

        JSONObject reply = forumDao.getReplyById(targetId);
        if (reply == null) {
            return CommonUtil.errorJson(com.heeexy.example.util.constants.ErrorEnum.E_90003, "被举报的回复不存在");
        }

        JSONObject report = new JSONObject();
        report.put("reporterId", getCurrentUserId());
        report.put("reporterNickname", getCurrentUserNickname());
        report.put("targetType", targetType);
        report.put("targetId", targetId);
        report.put("targetUserId", reply.getIntValue("userId"));
        report.put("targetNickname", reply.getString("nickname"));
        report.put("reportReason", jsonObject.getString("reportReason"));
        report.put("reportContent", reply.getString("content"));
        report.put("status", 0);

        reportDao.addReport(report);

        List<Integer> adminIds = reportDao.listAdminUserIds();
        if (adminIds != null && !adminIds.isEmpty()) {
            String mailTitle = "新举报通知";
            String mailContent = "用户 @" + getCurrentUserNickname() + " 举报了一条回复。\n\n" +
                    "被举报用户：@" + reply.getString("nickname") + "\n" +
                    "举报原因：" + jsonObject.getString("reportReason") + "\n" +
                    "被举报内容：" + reply.getString("content") + "\n\n" +
                    "请及时处理。";

            mailService.sendMailToAdmins(adminIds, mailTitle, mailContent, 2);
        }

        return CommonUtil.successJson();
    }

    /**
     * 处理举报
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject handleReport(JSONObject jsonObject) {
        if (!isAdmin()) {
            return CommonUtil.errorJson(com.heeexy.example.util.constants.ErrorEnum.E_502);
        }

        CommonUtil.hasAllRequired(jsonObject, "id,handleResult,handleRemark");

        int reportId = jsonObject.getIntValue("id");
        JSONObject report = reportDao.getReportById(reportId);

        if (report == null) {
            return CommonUtil.errorJson(com.heeexy.example.util.constants.ErrorEnum.E_90003);
        }

        if (report.getIntValue("status") == 1) {
            return CommonUtil.errorJson(com.heeexy.example.util.constants.ErrorEnum.E_90003, "该举报已处理");
        }

        int handleResult = jsonObject.getIntValue("handleResult");

        JSONObject updateData = new JSONObject();
        updateData.put("id", reportId);
        updateData.put("status", 1);
        updateData.put("handleResult", handleResult);
        updateData.put("handleRemark", jsonObject.getString("handleRemark"));
        updateData.put("handlerId", getCurrentUserId());

        if (handleResult == 1) {
            Integer banDays = jsonObject.getInteger("banDays");
            if (banDays == null || banDays <= 0) {
                return CommonUtil.errorJson(com.heeexy.example.util.constants.ErrorEnum.E_90003, "请指定禁言天数");
            }
            updateData.put("banDays", banDays);
        }

        reportDao.updateReport(updateData);

        if (handleResult == 1) {
            int targetUserId = report.getIntValue("targetUserId");
            String userMailTitle = "发言禁言通知";
            String banDays = jsonObject.getString("banDays");
            String userMailContent = "您因为违规发言被管理员禁言。\n\n" +
                    "禁言天数：" + banDays + " 天\n" +
                    "处理备注：" + jsonObject.getString("handleRemark") + "\n\n" +
                    "如有疑问，请联系管理员。";
            mailService.sendSystemMail(targetUserId, userMailTitle, userMailContent, 2);
        }

        return CommonUtil.successJson();
    }

    /**
     * 获取待处理举报数量
     */
    public JSONObject getPendingReportCount() {
        if (!isAdmin()) {
            return CommonUtil.errorJson(com.heeexy.example.util.constants.ErrorEnum.E_502);
        }
        JSONObject query = new JSONObject();
        query.put("status", 0);
        int count = reportDao.countReports(query);
        JSONObject result = new JSONObject();
        result.put("pendingCount", count);
        return CommonUtil.successJson(result);
    }
}