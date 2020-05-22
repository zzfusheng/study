package com.bjy.study.enums;

public enum ApiResultState {

	SUCCESS(0,"SUCCESS");
	private Integer value;
    private String desc;
    ApiResultState(int value,String desc){
		this.value = value;
		this.desc = desc;
	}
	
    public int getValue() {
        return value;

    }
    public String getDesc() {

        return desc;

    }
	
}
