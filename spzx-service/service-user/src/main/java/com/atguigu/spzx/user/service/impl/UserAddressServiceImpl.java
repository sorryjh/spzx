package com.atguigu.spzx.user.service.impl;

import com.atguigu.spzx.common.exception.GuiguException;
import com.atguigu.spzx.model.entity.user.UserAddress;
import com.atguigu.spzx.model.vo.common.ResultCodeEnum;
import com.atguigu.spzx.user.mapper.UserAddressMapper;
import com.atguigu.spzx.user.service.UserAddressService;
import com.atguigu.spzx.utils.AuthContextUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@SuppressWarnings({"unchecked", "rawtypes"})
public class UserAddressServiceImpl implements UserAddressService {

    @Autowired
    private UserAddressMapper userAddressMapper;

    @Override
    public List<UserAddress> findUserAddressList() {
        Long userId = AuthContextUtil.getUserInfo().getId();
        return userAddressMapper.findByUserId(userId);
    }

    @Override
    public UserAddress getById(Long id) {
        return userAddressMapper.getById(id);
    }

    @Override
    public void save(UserAddress userAddress) {
        Long userId = AuthContextUtil.getUserInfo().getId();
        userAddress.setUserId(userId);
        if (userAddress.getIsDefault() != null && userAddress.getIsDefault() == 1) {
            userAddressMapper.updateIsDefaultByUserId(userId);
        }
        userAddressMapper.save(userAddress);
    }

    @Override
    public void updateById(UserAddress userAddress) {
        Long userId = AuthContextUtil.getUserInfo().getId();
        UserAddress dbUserAddress = userAddressMapper.getById(userAddress.getId());
        if (dbUserAddress == null || !dbUserAddress.getUserId().equals(userId)) {
            throw new GuiguException(ResultCodeEnum.DATA_ERROR);
        }
        if (userAddress.getIsDefault() != null && userAddress.getIsDefault() == 1) {
            userAddressMapper.updateIsDefaultByUserId(userId);
        }
        userAddressMapper.updateById(userAddress);
    }

    @Override
    public void deleteById(Long id) {
        Long userId = AuthContextUtil.getUserInfo().getId();
        UserAddress userAddress = userAddressMapper.getById(id);
        if (userAddress == null || !userAddress.getUserId().equals(userId)) {
            throw new GuiguException(ResultCodeEnum.DATA_ERROR);
        }
        if (userAddress.getIsDefault() != null && userAddress.getIsDefault() == 1) {
            userAddressMapper.updateIsDefaultByUserId(userId);
        }
        userAddressMapper.deleteById(id);
    }
}
