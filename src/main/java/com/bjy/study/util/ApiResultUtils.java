package com.bjy.study.util;

import com.bjy.study.common.ApiResult;
import com.bjy.study.common.PageDto;
import com.bjy.study.enums.ApiResultState;

/**
 * 结果工具类
 * @author wanghuan
 *
 */
public class ApiResultUtils {

	public static ApiResult SUCCESS(){
		return new ApiResult(ApiResultState.SUCCESS.getValue(),ApiResultState.SUCCESS.getDesc(),null,null);
	}
	
	public static ApiResult SUCCESS(Object data,PageDto pageDto){
		return new ApiResult(ApiResultState.SUCCESS.getValue(),ApiResultState.SUCCESS.getDesc(),data, pageDto);
	}
	
	public static ApiResult ERROR(int errorCode,String errorMsg,PageDto pageDto){
		return new ApiResult(errorCode,errorMsg,null,pageDto);
	}
	
	public static ApiResult ERROR(int errorCode,String errorMsg,Object errorData,PageDto pageDto){
		return new ApiResult(errorCode,errorMsg,errorData,pageDto);
	}
}
