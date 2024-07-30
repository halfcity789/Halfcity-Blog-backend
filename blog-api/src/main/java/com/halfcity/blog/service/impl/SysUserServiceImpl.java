package com.halfcity.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.halfcity.blog.dao.mapper.SysUserMapper;
import com.halfcity.blog.dao.pojo.SysUser;
import com.halfcity.blog.service.SysUserService;
import com.halfcity.blog.utils.UserThreadLocal;
import com.halfcity.blog.vo.LoginUserVo;
import com.halfcity.blog.vo.responses.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
@Slf4j
public class SysUserServiceImpl implements SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public SysUser findUserByUsernameAndPasswd(String username, String password) {
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, username);
        queryWrapper.eq(SysUser::getPassword, password);
        queryWrapper.select(SysUser::getId, SysUser::getUsername, SysUser::getStatus, SysUser::getAdmin);
        queryWrapper.last("limit 1");

        return sysUserMapper.selectOne(queryWrapper);
    }

    @Override
    public Response findUserByToken(String token) {
        SysUser sysUser = UserThreadLocal.get();
        log.info("username: {}", sysUser.getUsername());

        LoginUserVo loginUserVo = new LoginUserVo();
        loginUserVo.setId(sysUser.getId());
        loginUserVo.setUsername(sysUser.getUsername());
        loginUserVo.setAdmin(sysUser.getAdmin());

        return Response.success("登录成功", loginUserVo);
    }

    @Override
    public void updateLastLoginDate(Long sysUserId) {
        LambdaUpdateWrapper<SysUser> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(SysUser::getId, sysUserId);
        updateWrapper.set(SysUser::getLastLoginDate, System.currentTimeMillis());
        sysUserMapper.update(updateWrapper);
    }
}
