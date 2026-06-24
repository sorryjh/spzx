package com.atguigu.spzx.user.service;

import com.atguigu.spzx.model.entity.user.UserCollect;

import java.util.List;

public interface UserCollectService {

    void addCollect(Long skuId);

    void cancelCollect(Long skuId);

    boolean isCollected(Long skuId);

    List<UserCollect> getCollectList();
}
