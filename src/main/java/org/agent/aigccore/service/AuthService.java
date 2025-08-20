package org.agent.aigccore.service;

import org.agent.aigccore.model.po.UserInfoPO;
import org.agent.aigccore.utils.JwtUtil;
import org.agent.aigccore.utils.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class AuthService {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 用户登录
     *
     * @param username 用户名
     * @param password 密码
     * @return JWT令牌
     * @throws Exception 登录失败异常
     */
    public String login(String username, String password) throws Exception {
        // 根据用户名查找用户
        UserInfoPO userInfoPO = userService.loadByUsername(username);
        
        if (userInfoPO == null) {
            throw new Exception("用户不存在");
        }
        
        // 验证密码
        if (!PasswordUtil.matches(password, userInfoPO.getPassword())) {
            throw new Exception("密码错误");
        }
        
        // 更新最后登录时间
        userService.updateLastLoginTime(userInfoPO.getUserId());
        
        // 生成JWT令牌
        return jwtUtil.generateToken(userInfoPO);
    }
    
    /**
     * 用户注册
     *
     * @param userInfoPO 用户信息
     * @return 是否注册成功
     * @throws Exception 注册失败异常
     */
    public boolean register(UserInfoPO userInfoPO) throws Exception {
        // 检查用户名是否已存在
        if (userService.loadByUsername(userInfoPO.getUsername()) != null) {
            throw new Exception("用户名已存在");
        }
        
        // 检查邮箱是否已存在
        if (userService.loadByEmail(userInfoPO.getEmail()) != null) {
            throw new Exception("邮箱已存在");
        }
        
        // 设置用户ID
        userInfoPO.setUserId(java.util.UUID.randomUUID().toString());
        
        // 设置默认角色为普通用户
        userInfoPO.setRole("USER");
        
        // 设置默认状态为正常
        userInfoPO.setStatus("NORMAL");
        
        // 插入用户信息
        int result = userService.insert(userInfoPO);
        
        return result > 0;
    }
    
    /**
     * 修改密码
     *
     * @param username 用户名
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 是否修改成功
     * @throws Exception 修改失败异常
     */
    public boolean changePassword(String username, String oldPassword, String newPassword) throws Exception {
        // 根据用户名查找用户
        UserInfoPO userInfoPO = userService.loadByUsername(username);
        
        if (userInfoPO == null) {
            throw new Exception("用户不存在");
        }
        
        // 验证旧密码
        if (!PasswordUtil.matches(oldPassword, userInfoPO.getPassword())) {
            throw new Exception("旧密码错误");
        }
        
        // 重置密码
        int result = userService.resetPasswordByUsername(username, newPassword);
        
        return result > 0;
    }
}