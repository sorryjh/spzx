package com.atguigu.spzx.user.service.impl;

import com.atguigu.spzx.model.entity.user.UserBrowseHistory;
import com.atguigu.spzx.user.mapper.UserBrowseHistoryMapper;
import com.atguigu.spzx.user.service.UserBrowseHistoryService;
import com.atguigu.spzx.utils.AuthContextUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserBrowseHistoryServiceImpl implements UserBrowseHistoryService {

    @Autowired
    private UserBrowseHistoryMapper userBrowseHistoryMapper;

    @Override
    public void addHistory(Long skuId) {
        Long userId = AuthContextUtil.getUserInfo().getId();
        userBrowseHistoryMapper.deleteByUserIdAndSkuId(userId, skuId);
        UserBrowseHistory history = new UserBrowseHistory();
        history.setUserId(userId);
        history.setSkuId(skuId);
        userBrowseHistoryMapper.save(history);
    }

    @Override
    public List<UserBrowseHistory> getHistoryList() {
        Long userId = AuthContextUtil.getUserInfo().getId();
        return userBrowseHistoryMapper.findPageByUserId(userId);
    }
}
