package com.bjy.study.dto.req;

import com.bjy.study.common.PageDto;

import lombok.Data;

@Data
public class DeviceListReq {

	private String name;
	private PageDto pageDto;
}
