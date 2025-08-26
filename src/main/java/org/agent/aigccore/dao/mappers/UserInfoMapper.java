package org.agent.aigccore.dao.mappers;

import org.agent.aigccore.model.po.UserInfoPO;
import org.apache.ibatis.annotations.Mapper;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 用户信息Mapper接口
 */
@Mapper
public interface UserInfoMapper {
    
    /**
     * 根据用户ID查询用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    UserInfoPO load(String userId);
    
    /**
     * 根据用户名查询用户信息
     *
     * @param username 用户名
     * @return 用户信息
     */
    UserInfoPO loadByUsername(String username);
    
    /**
     * 根据邮箱查询用户信息
     *
     * @param email 邮箱
     * @return 用户信息
     */
    UserInfoPO loadByEmail(String email);
    
    /**
     * 新增用户信息
     *
     * @param userInfoPO 用户信息
     * @return 影响行数
     */
    int insert(UserInfoPO userInfoPO);
    
    /**
     * 更新用户信息
     *
     * @param userInfoPO 用户信息
     * @return 影响行数
     */
    int update(UserInfoPO userInfoPO);
    
    /**
     * 更新最后登录时间
     *
     * @param userId 用户ID
     * @param lastLoginTime 最后登录时间
     * @return 影响行数
     */
    int updateLastLoginTime(String userId, Date lastLoginTime);
    
    /**
     * 根据用户ID删除用户信息
     *
     * @param userId 用户ID
     * @return 影响行数
     */
    int delete(String userId);
    
    /**
     * 查询所有管理员用户
     *
     * @return 管理员用户列表
     */
    List<UserInfoPO> loadAdminUsers();
    
    /**
     * 重置用户密码
     *
     * @param userId 用户ID
     * @param newPassword 新密码
     * @return 影响行数
     */
    int resetPassword(String userId, String newPassword);

    /**
     * 分页查询用户
     */
    List<UserInfoPO> searchUsers(Map<String, Object> params);

    /**
     * 统计查询总数
     */
    long countSearchUsers(Map<String, Object> params);
}