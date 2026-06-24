package com.atguigu.spzx.user.mapper;

import com.atguigu.spzx.model.entity.user.UserAddress;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UserAddressMapper {
    List<UserAddress> findByUserId(Long userId);

    UserAddress getById(Long id);

    void updateIsDefaultByUserId(Long userId);

    void save(UserAddress userAddress);

    void updateById(UserAddress userAddress);

    void deleteById(Long id);
}
