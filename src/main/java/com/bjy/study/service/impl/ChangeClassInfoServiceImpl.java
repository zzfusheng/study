package com.bjy.study.service.impl;

import com.bjy.study.dao.ChangeClassInfoMapper;
import com.bjy.study.model.ChangeClassInfo;
import com.bjy.study.service.ChangeClassInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class ChangeClassInfoServiceImpl implements ChangeClassInfoService {
    @Autowired
    ChangeClassInfoMapper changeClassInfoMapper;

    @Override
    @Async
    public void insertInfo(List<ChangeClassInfo> changeClassInfoList) {

        changeClassInfoMapper.insertAll(changeClassInfoList);
    }
}
