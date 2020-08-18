package com.bjy.study.dto.camera;

import lombok.Data;

@Data
public class PersonListRequest extends CommonRequest {

	/**
	 * {
"Name" : "personListRequest",
"UUID" : "abcdefabcdef",
"Session":"abcdefabcdef_1555559039",
"TimeStamp" : 1555558678,
"Sign" : "c97a112d9cdc6042fc89051aaf0f8748",
"Data" :
{
"Action" : "getPersonList",
"PersonType" : 1,
"PageNo":1,
"PageSize":1000
}
}
	 */
	private String action;
	
	private int personType; // 1 黑名单 2 白名单  3 vip名单
	
	private int pageNo;
	
	private int pageSize;

	private  String beginTime;

	private String endTime;
}
