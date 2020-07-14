package com.bjy.study.dto.camera;

import lombok.Data;

@Data
public class AddPerson extends CommonRequest {

	private int personType; // 1 黑名单 2 白名单  3 vip名单
	
	private Long studentId;
}
