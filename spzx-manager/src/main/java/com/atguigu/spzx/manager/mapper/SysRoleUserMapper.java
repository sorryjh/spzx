package com.atguigu.spzx.manager.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysRoleUserMapper {

    void doAssign(@Param("userId") Long userId,
                                @Param("roleId") Long roleId); // 添加关联

    void deleteByUserId(Long userId);

    List<Long> findSysUserRoleByUserId(Long userId);
}
