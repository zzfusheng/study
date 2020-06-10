package com.bjy.study.model;

import java.io.Serializable;

import lombok.Data;

@Data
public class School implements Serializable{

	private Long id;//学校标识',
	private String code;//学校代码',
	private String name;//学校名称',
	private String address;//地址',
	private String areaCode;//区划码',
	private String schoolMaster;//校长',
	private String phone;//联系方式
	private String separation;//学校班别',
	private String type;//学校类型',
	private String areaType;//地区类别',
	private String ecType;//所属地经济',
	private String nationType;//所在地民族',
	private String regionType;//地域',
	private String language;//主教语言',
	private String examAreaCode;//会考区域代码',
	
}
