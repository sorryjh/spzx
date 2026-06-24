package com.atguigu.spzx.user.service;

import com.atguigu.spzx.model.entity.user.UserBrowseHistory;

import java.util.List;

public interface UserBrowseHistoryService {

    void addHistory(Long skuId);

    List<UserBrowseHistory> getHistoryList();
}
