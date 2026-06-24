package com.atguigu.spzx.user.service.impl;

import com.atguigu.spzx.model.entity.user.UserCollect;
import com.atguigu.spzx.user.mapper.UserCollectMapper;
import com.atguigu.spzx.user.service.UserCollectService;
import com.atguigu.spzx.utils.AuthContextUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserCollectServiceImpl implements UserCollectService {

    @Autowired
    private UserCollectMapper userCollectMapper;

    @Override
    public void addCollect(Long skuId) {
        Long userId = AuthContextUtil.getUserInfo().getId();
        UserCollect exist = userCollectMapper.getByUserIdAndSkuId(userId, skuId);
        if (exist != null) {
            return;
        }
        UserCollect userCollect = new UserCollect();
        userCollect.setUserId(userId);
        userCollect.setSkuId(skuId);
        userCollectMapper.save(userCollect);
    }

    @Override
    public void cancelCollect(Long skuId) {
        Long userId = AuthContextUtil.getUserInfo().getId();
        userCollectMapper.deleteByUserIdAndSkuId(userId, skuId);
    }

    @Override
    public boolean isCollected(Long skuId) {
        Long userId = AuthContextUtil.getUserInfo().getId();
        return userCollectMapper.getByUserIdAndSkuId(userId, skuId) != null;
    }

    @Override
    public List<UserCollect> getCollectList() {
        Long userId = AuthContextUtil.getUserInfo().getId();
        return userCollectMapper.findPageByUserId(userId);
    }
}
