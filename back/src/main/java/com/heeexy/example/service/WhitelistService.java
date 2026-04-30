package com.heeexy.example.service;

import com.alibaba.fastjson.JSONObject;
import com.heeexy.example.dao.WhitelistDao;
import com.heeexy.example.util.CommonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 白名单管理服务
 */
@Service
public class WhitelistService {

    @Autowired
    private WhitelistDao whitelistDao;

    /**
     * 获取白名单列表
     */
    public JSONObject listWhitelists(JSONObject jsonObject) {
        CommonUtil.fillPageParam(jsonObject);
        int count = whitelistDao.countWhitelists(jsonObject);
        List<JSONObject> list = whitelistDao.listWhitelists(jsonObject);
        return CommonUtil.successPage(jsonObject, list, count);
    }

    /**
     * 新增白名单
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject addWhitelist(JSONObject jsonObject) {
        CommonUtil.hasAllRequired(jsonObject, "userId,nickname,whitelistType");
        whitelistDao.addWhitelist(jsonObject);
        return CommonUtil.successJson();
    }

    /**
     * 更新白名单
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject updateWhitelist(JSONObject jsonObject) {
        CommonUtil.hasAllRequired(jsonObject, "id");
        whitelistDao.updateWhitelist(jsonObject);
        return CommonUtil.successJson();
    }

    /**
     * 删除白名单
     */
    @Transactional(rollbackFor = Exception.class)
    public JSONObject deleteWhitelist(JSONObject jsonObject) {
        int id = jsonObject.getIntValue("id");
        whitelistDao.deleteWhitelist(id);
        return CommonUtil.successJson();
    }

    /**
     * 获取白名单详情
     */
    public JSONObject getWhitelistDetail(JSONObject jsonObject) {
        int id = jsonObject.getIntValue("id");
        JSONObject whitelist = whitelistDao.getWhitelistById(id);
        return CommonUtil.successJson(whitelist);
    }
}
