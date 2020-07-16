package com.bjy.study.dto.req;

import com.bjy.study.common.PageDto;

import lombok.Data;

@Data
public class ParentMessageReq {

	private String message;
	
	private PageDto pageDto;
}
