package com.bjy.study.service;

import com.bjy.study.model.CheckStudent;
import com.bjy.study.model.Device;

public interface ModelMessageService {

	public void sendStudentCheck(CheckStudent record,Device device);

}
