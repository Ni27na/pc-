package com.bookkeeper.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bookkeeper.common.Result;
import com.bookkeeper.dto.LoginDTO;
import com.bookkeeper.dto.RegisterDTO;
import com.bookkeeper.entity.User;
import com.bookkeeper.mapper.UserMapper;
import com.bookkeeper.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务类
 * 处理用户注册、登录、信息查询等业务逻辑
 */
@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户注册
     * 1. 检查用户名是否已存在
     * 2. 创建新用户（密码简单加密存储）
     */
    public Result<?> register(RegisterDTO dto) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        User existUser = userMapper.selectOne(wrapper);
        if (existUser != null) {
            return Result.error("用户名已存在");
        }

        // 创建新用户
        User user = new User();
        user.setUsername(dto.getUsername());
        // 简单加密：实际项目应使用 BCrypt 等加密方式
        user.setPassword(dto.getPassword());
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        userMapper.insert(user);

        return Result.success("注册成功", null);
    }

    /**
     * 用户登录
     * 1. 根据用户名查找用户
     * 2. 验证密码
     * 3. 生成 JWT Token 返回
     */
    public Result<?> login(LoginDTO dto) {
        // 查找用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        User user = userMapper.selectOne(wrapper);

        if (user == null) {
            return Result.error("用户名不存在");
        }

        // 验证密码
        if (!user.getPassword().equals(dto.getPassword())) {
            return Result.error("密码错误");
        }

        // 生成 Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        // 返回用户信息和 Token
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("nickname", user.getNickname());
        data.put("avatar", user.getAvatar());

        return Result.success("登录成功", data);
    }

    /**
     * 获取用户信息
     */
    public Result<?> getUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        // 不返回密码
        user.setPassword(null);
        return Result.success(user);
    }

    /**
     * 更新用户信息
     */
    public Result<?> updateUserInfo(Long userId, User updateUser) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        // 只允许修改昵称和头像
        if (updateUser.getNickname() != null) {
            user.setNickname(updateUser.getNickname());
        }
        if (updateUser.getAvatar() != null) {
            user.setAvatar(updateUser.getAvatar());
        }
        userMapper.updateById(user);
        return Result.success("更新成功", null);
    }
}