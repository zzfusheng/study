package com.bjy.study.util;

import com.bjy.study.common.ApiResult;
import com.bjy.study.enums.ApiResultState;

/**
 * 结果工具类
 * @author wanghuan
 *
 */
public class ApiResultUtils {

	public static ApiResult SUCCESS(){
		return new ApiResult(ApiResultState.SUCCESS.getValue(),ApiResultState.SUCCESS.getDesc(),null);
	}
	
	public static ApiResult SUCCESS(Object data){
		return new ApiResult(ApiResultState.SUCCESS.getValue(),ApiResultState.SUCCESS.getDesc(),data);
	}
	
	public static ApiResult ERROR(int errorCode,String errorMsg){
		return new ApiResult(errorCode,errorMsg,null);
	}
	
	public static ApiResult ERROR(int errorCode,String errorMsg,Object errorData){
		return new ApiResult(errorCode,errorMsg,errorData);
	}
}
