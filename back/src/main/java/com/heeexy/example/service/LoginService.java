package com.heeexy.example.service;

import com.alibaba.fastjson.JSONObject;
import com.heeexy.example.config.exception.CommonJsonException;
import com.heeexy.example.dao.LoginDao;
import com.heeexy.example.dao.UserDao;
import com.heeexy.example.dto.session.SessionUserInfo;
import com.heeexy.example.util.CommonUtil;
import com.heeexy.example.util.constants.ErrorEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * @author: heeexy
 * @description: 登录service实现类
 * @date: 2017/10/24 11:53
 */
@Service
@Slf4j
public class LoginService {

    @Autowired
    private LoginDao loginDao;
    @Autowired
    private UserDao userDao;
    @Autowired
    private TokenService tokenService;
    @Autowired
    private MailService mailService;

    private static final int MAX_LOGIN_ATTEMPTS = 3;
    private static final int LOCK_DURATION_MINUTES = 5;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * 登录表单提交
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject authLogin(JSONObject jsonObject) {
        String username = jsonObject.getString("username");
        String password = jsonObject.getString("password");

        JSONObject user = loginDao.getUserByUsername(username);
        if (user == null) {
            throw new CommonJsonException(ErrorEnum.E_10010);
        }

        int userId = user.getIntValue("userId");
        Integer loginStatus = user.getInteger("loginStatus");
        Integer passwordErrorCount = user.getInteger("passwordErrorCount");
        Object lockUntilTimeObj = user.get("lockUntilTime");
        Timestamp lockUntilTime = lockUntilTimeObj instanceof Timestamp ? (Timestamp) lockUntilTimeObj : null;
        String lastLoginIp = user.getString("lastLoginIp");
        String lastLoginLocation = user.getString("lastLoginLocation");

        if (loginStatus != null && loginStatus == 0) {
            throw new CommonJsonException(ErrorEnum.E_30001);
        }

        if (lockUntilTime != null && System.currentTimeMillis() < lockUntilTime.getTime()) {
            long remainingMinutes = (lockUntilTime.getTime() - System.currentTimeMillis()) / 60000 + 1;
            JSONObject error = new JSONObject();
            error.put("code", ErrorEnum.E_30002.getErrorCode());
            error.put("msg", "账号已被锁定，请等待" + remainingMinutes + "分钟后重试");
            error.put("info", new JSONObject());
            throw new CommonJsonException(error);
        }

        if (!checkWhitelist(userId)) {
            throw new CommonJsonException(ErrorEnum.E_30003);
        }

        JSONObject checkResult = loginDao.checkUser(username, password);
        if (checkResult == null) {
            int newErrorCount = (passwordErrorCount == null ? 0 : passwordErrorCount) + 1;
            loginDao.updatePasswordErrorCount(userId, newErrorCount);

            JSONObject errorInfo = new JSONObject();
            errorInfo.put("remainingAttempts", MAX_LOGIN_ATTEMPTS - newErrorCount);

            if (newErrorCount >= MAX_LOGIN_ATTEMPTS) {
                Timestamp lockTime = new Timestamp(System.currentTimeMillis() + LOCK_DURATION_MINUTES * 60 * 1000);
                loginDao.updateLockTime(userId, lockTime);
                JSONObject error = new JSONObject();
                error.put("code", ErrorEnum.E_30002.getErrorCode());
                error.put("msg", "密码错误次数过多，账号已被锁定" + LOCK_DURATION_MINUTES + "分钟");
                error.put("info", new JSONObject());
                throw new CommonJsonException(error);
            }

            JSONObject error = new JSONObject();
            error.put("code", ErrorEnum.E_10010.getErrorCode());
            error.put("msg", "账号/密码错误，还剩" + (MAX_LOGIN_ATTEMPTS - newErrorCount) + "次机会");
            error.put("info", errorInfo);
            throw new CommonJsonException(error);
        }

        loginDao.resetPasswordErrorAndLock(userId);

        String currentIp = getClientIp();
        String currentLocation = getLocationFromIp(currentIp);
        String currentDevice = getDeviceInfo();

        boolean isNewLocation = lastLoginIp != null && !lastLoginIp.isEmpty() && !lastLoginIp.equals(currentIp);
        if (isNewLocation) {
            sendLoginAlertMail(user, currentIp, currentLocation, currentDevice);
        }

        JSONObject updateInfo = new JSONObject();
        updateInfo.put("userId", userId);
        updateInfo.put("ipAddress", currentIp);
        updateInfo.put("location", currentLocation);
        updateInfo.put("device", currentDevice);
        loginDao.updateLastLoginInfo(updateInfo);

        String token = tokenService.generateToken(username);
        JSONObject info = new JSONObject();
        info.put("token", token);
        return CommonUtil.successJson(info);
    }

    /**
     * 检查白名单
     */
    private boolean checkWhitelist(int userId) {
        List<JSONObject> whitelists = loginDao.getUserWhitelist(userId);
        if (whitelists == null || whitelists.isEmpty()) {
            return true;
        }

        boolean hasTimeWhitelist = false;
        boolean hasLocationWhitelist = false;
        boolean timeAllowed = false;
        boolean locationAllowed = false;

        for (JSONObject whitelist : whitelists) {
            int type = whitelist.getIntValue("whitelistType");
            if (type == 1) {
                hasLocationWhitelist = true;
                String allowedIp = whitelist.getString("ipAddress");
                String allowedLocation = whitelist.getString("location");
                String currentIp = getClientIp();
                String currentLocation = getLocationFromIp(currentIp);

                if (isIpAllowed(currentIp, allowedIp) || isLocationAllowed(currentLocation, allowedLocation)) {
                    locationAllowed = true;
                }
            } else if (type == 2) {
                hasTimeWhitelist = true;
                String startTime = whitelist.getString("startTime");
                String endTime = whitelist.getString("endTime");
                if (isTimeAllowed(startTime, endTime)) {
                    timeAllowed = true;
                }
            }
        }

        if (hasTimeWhitelist && !timeAllowed) {
            return false;
        }
        if (hasLocationWhitelist && !locationAllowed) {
            return false;
        }
        return true;
    }

    /**
     * 检查时间是否在允许范围内
     */
    private boolean isTimeAllowed(String startTime, String endTime) {
        if (startTime == null || endTime == null) {
            return true;
        }
        try {
            LocalTime now = LocalTime.now();
            LocalTime start = LocalTime.parse(startTime, TIME_FORMATTER);
            LocalTime end = LocalTime.parse(endTime, TIME_FORMATTER);

            if (start.isBefore(end)) {
                return !now.isBefore(start) && !now.isAfter(end);
            } else {
                return !now.isBefore(start) || !now.isAfter(end);
            }
        } catch (Exception e) {
            log.error("时间解析错误", e);
            return true;
        }
    }

    /**
     * 检查IP是否允许
     */
    private boolean isIpAllowed(String currentIp, String allowedIp) {
        if (allowedIp == null || allowedIp.isEmpty()) {
            return false;
        }
        if (allowedIp.equals(currentIp)) {
            return true;
        }
        if (allowedIp.endsWith(".*") && currentIp != null) {
            String allowedPrefix = allowedIp.substring(0, allowedIp.length() - 2);
            return currentIp.startsWith(allowedPrefix);
        }
        return false;
    }

    /**
     * 检查地区是否允许
     */
    private boolean isLocationAllowed(String currentLocation, String allowedLocation) {
        if (allowedLocation == null || allowedLocation.isEmpty()) {
            return false;
        }
        if (currentLocation == null) {
            return false;
        }
        return currentLocation.contains(allowedLocation);
    }

    /**
     * 发送登录提醒邮件
     */
    private void sendLoginAlertMail(JSONObject user, String ip, String location, String device) {
        String nickname = user.getString("nickname");
        String username = user.getString("username");
        int userId = user.getIntValue("userId");

        String title = "账号异地登录提醒";
        String content = "尊敬的" + nickname + "：\n\n" +
                "您的账号（" + username + "）在新设备/新地区登录，请确认是否是您本人操作。\n\n" +
                "登录信息：\n" +
                "- IP地址：" + ip + "\n" +
                "- 登录地区：" + (location != null ? location : "未知") + "\n" +
                "- 设备信息：" + (device != null ? device : "未知") + "\n\n" +
                "如果不是您本人操作，请立即修改密码并联系管理员。";

        mailService.sendSystemMail(userId, title, content, 2);

        Set<Integer> adminIds = loginDao.getAllAdminUserIds();
        if (adminIds != null && !adminIds.isEmpty()) {
            String adminTitle = "用户异地登录提醒";
            String adminContent = "用户" + nickname + "（" + username + "）在新设备/新地区登录。\n\n" +
                    "登录信息：\n" +
                    "- IP地址：" + ip + "\n" +
                    "- 登录地区：" + (location != null ? location : "未知") + "\n" +
                    "- 设备信息：" + (device != null ? device : "未知");

            List<Integer> adminIdList = new ArrayList<>(adminIds);
            mailService.sendMailToAdmins(adminIdList, adminTitle, adminContent, 2);
        }
    }

    /**
     * 获取客户端IP
     */
    private String getClientIp() {
        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            String ip = request.getHeader("X-Forwarded-For");
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("Proxy-Client-IP");
            }
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("WL-Proxy-Client-IP");
            }
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("HTTP_CLIENT_IP");
            }
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("HTTP_X_FORWARDED_FOR");
            }
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getRemoteAddr();
            }
            if (ip != null && ip.contains(",")) {
                ip = ip.split(",")[0].trim();
            }
            return ip;
        } catch (Exception e) {
            log.error("获取客户端IP失败", e);
            return "127.0.0.1";
        }
    }

    /**
     * 根据IP获取地理位置
     */
    private String getLocationFromIp(String ip) {
        if ("127.0.0.1".equals(ip) || "0:0:0:0:0:0:0:1".equals(ip) || ip.startsWith("192.168.") || ip.startsWith("10.")) {
            return "本地网络";
        }
        return "未知地区";
    }

    /**
     * 获取设备信息
     */
    private String getDeviceInfo() {
        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            return request.getHeader("User-Agent");
        } catch (Exception e) {
            log.error("获取设备信息失败", e);
            return "未知设备";
        }
    }

    /**
     * 查询当前登录用户的权限等信息
     */
    public JSONObject getInfo() {
        SessionUserInfo userInfo = tokenService.getUserInfo();
        log.info(userInfo.toString());
        return CommonUtil.successJson(userInfo);
    }

    /**
     * 退出登录
     */
    public JSONObject logout() {
        tokenService.invalidateToken();
        return CommonUtil.successJson();
    }

    /**
     * 注册用户
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject register(JSONObject jsonObject) {
        int exist = userDao.queryExistUsername(jsonObject);
        if (exist > 0) {
            throw new CommonJsonException(ErrorEnum.E_10009);
        }
        String roleType = jsonObject.getString("roleType");
        int roleId;
        if ("admin".equals(roleType)) {
            String inviteCode = jsonObject.getString("inviteCode");
            if (inviteCode == null || !"123456".equals(inviteCode)) {
                throw new CommonJsonException(ErrorEnum.E_10006);
            }
            roleId = 1;
        } else {
            roleId = 5;
        }
        List<Integer> roleIds = new ArrayList<>();
        roleIds.add(roleId);
        jsonObject.put("roleIds", roleIds);
        userDao.addUser(jsonObject);
        userDao.batchAddUserRole(jsonObject);
        return CommonUtil.successJson();
    }

    /**
     * 更新个人信息
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject updateInfo(JSONObject jsonObject) {
        SessionUserInfo userInfo = tokenService.getUserInfo();
        jsonObject.put("userId", userInfo.getUserId());
        loginDao.updateUserInfo(jsonObject);
        return CommonUtil.successJson();
    }
}
