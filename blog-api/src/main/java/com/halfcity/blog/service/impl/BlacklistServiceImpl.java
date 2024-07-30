package com.halfcity.blog.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.halfcity.blog.dao.mapper.BlackIpMapper;
import com.halfcity.blog.dao.pojo.BlackIp;
import com.halfcity.blog.service.BlacklistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BlacklistServiceImpl implements BlacklistService {

    private final BlackIpMapper blackIpMapper;

    @Autowired
    public BlacklistServiceImpl(BlackIpMapper blackIpMapper) {
        this.blackIpMapper = blackIpMapper;
    }

    @Override
    public void add(String ip) {
        BlackIp blackIp = new BlackIp();
        blackIp.setIp(ip);
        blackIpMapper.insert(blackIp);
    }

    @Override
    public void add(List<String> ips) {
        for (String ip : ips) {
            BlackIp blackIp = new BlackIp();
            blackIp.setIp(ip);
            blackIpMapper.insert(blackIp);
        }
    }

    @Override
    public boolean isFound(String ip) {
        LambdaQueryWrapper<BlackIp> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(BlackIp::getIp);
        queryWrapper.eq(BlackIp::getIp, ip);
        queryWrapper.last("limit 1");
        return !blackIpMapper.selectList(queryWrapper).isEmpty();
    }

    @Override
    public boolean isFound(List<String> ips) {
        LambdaQueryWrapper<BlackIp> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(BlackIp::getIp);
        queryWrapper.in(BlackIp::getIp, ips);
        queryWrapper.last("limit 1");
        return !blackIpMapper.selectList(queryWrapper).isEmpty();
    }

}
