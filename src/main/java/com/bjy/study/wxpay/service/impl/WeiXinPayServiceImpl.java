package com.bjy.study.wxpay.service.impl;


import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.bjy.study.dao.ProductDetailMapper;
import com.bjy.study.model.*;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Service;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dao.OrderMapper;
import com.bjy.study.dao.ProductMapper;
import com.bjy.study.service.WeixinOpenidService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.HttpClientUtil;
import com.bjy.study.util.LoginUtils;
import com.bjy.study.util.WxBusinessUtils;
import com.bjy.study.wxpay.dto.ConfirmOrderParam;
import com.bjy.study.wxpay.dto.OrderResponse;
import com.bjy.study.wxpay.sdk.WXPayUtil;
import com.bjy.study.wxpay.service.WeiXinPayService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@PropertySource(value = {"classpath:application.properties"})
public class WeiXinPayServiceImpl implements WeiXinPayService {
	
	@Value("${wx.appKey}")
    private String appId;

	@Value("${wx.AppSecret}")
    private String secret;
	
	@Value("${wx.key}")
	private String key;
	
	@Value("${wx.MCH_ID}")
    private String mchId;
	
	@Value("${wx.trade_type}")
	private String tradeType;
	
	@Value("${wx.unifiedOrderURL}")
	private String  unifiedOrderURL;
	
	@Value("${wx.notify_url}")
	private String  notifyUrl;
	
	
	private static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
	private static final SimpleDateFormat dateFormatTrade = new SimpleDateFormat("yyyyMMddHHmmssSSS");
	
	
	@Autowired
	private ProductMapper productMapper;
	
	@Autowired
	private OrderMapper orderMapper;
	
	@Autowired
	private WxBusinessUtils wxBusinessUtils;
	
	@Autowired
	private WeixinOpenidService weixinOpenidService;
	@Autowired
	private ProductDetailMapper productDetailMapper;

	@Override
	public ApiResult payjsapi(ConfirmOrderParam orderParam) {
		//验证商品是否存在
		ProductExample productExample = new ProductExample();
		ProductExample.Criteria productCri = productExample.createCriteria();
		productCri.andIdEqualTo(orderParam.getProductId());
		List<Product> productList = productMapper.selectByExample(productExample);
		if(productList == null || productList.size() < 1){
			return ApiResultUtils.ERROR(-1, "商品信息不存在", null);
		}
		Product product = productList.get(0);
		
		//获取用户openId
//		String openId = wxBusinessUtils.getOpenIdByCode(orderParam.getCode());
		
		WeixinOpenid openidRsp = weixinOpenidService.queryDetailByAccount(LoginUtils.getParentCurrentUser().getParent().getTel());
		String openId = openidRsp.getOpenId();
		if(openidRsp != null && openId == null){
			return ApiResultUtils.ERROR(-1, "用户openId获取失败！", null);
		}
		Long studentId = LoginUtils.getParentCurrentUser().getCurrentStudent().getId();
		ProductDetailExample example = new ProductDetailExample();
		ProductDetailExample.Criteria criteria = example.createCriteria();
		criteria.andStudentIdEqualTo(studentId);
		criteria.andProductIdEqualTo(orderParam.getProductId());
		List<ProductDetail> detailList = productDetailMapper.selectByExample(example);
		if(CollectionUtils.isEmpty(detailList)){
			return ApiResultUtils.ERROR(-1, "学生不存在该账单", null);
		}
		boolean bool = detailList.stream().allMatch(a->a.getState()==1);
		if(bool){
			return ApiResultUtils.ERROR(-1, "学生该账单已支付，请勿重复支付", null);
		}

		//订单
		Order order = new Order();
		order.setProductId(product.getId());
		order.setProductName(product.getName());
		order.setFee(product.getFee());
		order.setOpenId(openId);
		order.setCreateTime(new Date());
		order.setStudentId(studentId);
		try {
			Date startTime = new Date();
			String startTimeStr = dateFormat.format(startTime);
			//+ 30分钟
			String endTimeStr = dateFormat.format(new Date((startTime.getTime()+(60*30*1000))));
			String outTradeNo = "BJYXQ"+dateFormatTrade.format(startTime);
			
			order.setStartTime(startTimeStr);
			order.setEndTime(endTimeStr);
			order.setTradeNo(outTradeNo);
			
			Map<String,String> requestMap = new HashMap<>();
			requestMap.put("appid", appId);
			requestMap.put("mch_id", mchId);
			requestMap.put("device_info", "WEB");
			requestMap.put("nonce_str", WXPayUtil.generateNonceStr());
			requestMap.put("sign_type", "MD5");
			requestMap.put("body", "百家云学勤系统-");
			requestMap.put("detail", "商品明细");
			requestMap.put("openid", openId);
			requestMap.put("out_trade_no", outTradeNo);
			requestMap.put("total_fee", product.getFee().intValue()+"");
			requestMap.put("spbill_create_ip", orderParam.getIp());
			requestMap.put("time_start", startTimeStr);
			requestMap.put("time_expire", endTimeStr);
			requestMap.put("notify_url", notifyUrl);
			requestMap.put("trade_type", tradeType);
			requestMap.put("sign", WXPayUtil.generateSignature(requestMap, key));
			String xml = WXPayUtil.mapToXml(requestMap);
			log.info("xml=======================:" + xml);
			String result = HttpClientUtil.post(unifiedOrderURL, xml);
			//接口调用就结果
			log.info("result ======================:"+result);
			Map<String,String> resultMap = WXPayUtil.xmlToMap(result);
			String return_code= String.valueOf(resultMap.get("return_code"));
			
            if("SUCCESS".equals(return_code)){//通信标识成功
            	order.setReturnCode(return_code);
            	order.setReturnMsg(resultMap.get("return_msg"));
            	String result_code= String.valueOf(resultMap.get("result_code"));
            	
            	order.setAppid(resultMap.get("appid"));
            	order.setMchId(resultMap.get("mch_id"));
            	order.setDeviceInfo(resultMap.get("device_info"));
            	order.setNonceStr(resultMap.get("nonce_str"));
            	order.setSign(resultMap.get("sign"));
            	order.setResultCode(resultMap.get("result_code"));
            	order.setErrCode(resultMap.get("err_code"));
            	order.setErrCodeDes(resultMap.get("err_code_des"));
            	if("SUCCESS".equals(result_code)){//业务结果 成功
            		order.setTradeType(resultMap.get("trade_type"));
            		order.setPrepayId(resultMap.get("prepay_id"));
            		order.setCodeUrl(resultMap.get("code_url"));
            		order.setOrderStatus(4);
            		orderMapper.insert(order);
            		
            		OrderResponse  res = new OrderResponse();
            		res.setAppId(order.getAppid());
            		res.setNonceStr(resultMap.get("nonce_str"));
            		res.setPackageStr("prepay_id="+resultMap.get("prepay_id"));
            		res.setSignType("MD5");
            		res.setTimeStamp(System.currentTimeMillis()/1000);
            		Map<String,String> data = new HashMap<>();
            		data.put("appId", order.getAppid());
            		data.put("timeStamp", res.getTimeStamp()+"");
            		data.put("nonceStr", resultMap.get("nonce_str"));
            		data.put("package", "prepay_id="+resultMap.get("prepay_id"));
            		data.put("signType", "MD5");
            		res.setPaySign(WXPayUtil.generateSignature(data, key));
            		
            		String signature = getSignature(resultMap.get("nonce_str"),res.getTimeStamp());
            		if(StringUtils.isEmpty(signature)) return ApiResultUtils.ERROR(-1, "signature获取失败", null);
            		res.setSignature(signature);


            		return ApiResultUtils.SUCCESS(res, null);
            	}else{//失败
            		order.setOrderStatus(3);
            		orderMapper.insert(order);
            		return ApiResultUtils.ERROR(-1, "微信接口调用业务失败。", null);
            	}
            }else{//通信标识失败
            	order.setReturnCode(return_code);
            	order.setReturnMsg(resultMap.get("return_msg"));
            	order.setOrderStatus(2);
            	orderMapper.insert(order);
            	return ApiResultUtils.ERROR(-1, "微信接口调用失败。", null);
            }
		} catch (Exception e) {
			e.printStackTrace();
			log.info(orderParam.getProductId()+"发起支付失败...");
			order.setOrderStatus(1);
			orderMapper.insert(order);
			return ApiResultUtils.ERROR(-1, "拉起支付失败。", null);
		}
		
		
	}
	

	@Override
	public String weixinReceive(String xml_review_result) {
		String resultStr="";
		try {
			Map<String,String> resultMap = WXPayUtil.xmlToMap(xml_review_result);
			if(resultMap != null){
				String returnCode = resultMap.get("return_code");
				if("SUCCESS".equals(returnCode)){//成功
					String outTradeNo = resultMap.get("out_trade_no");
					OrderExample example = new OrderExample();
					OrderExample.Criteria cri = example.createCriteria();
					cri.andTradeNoEqualTo(outTradeNo);
					List<Order> orderList = orderMapper.selectByExample(example);
					if(orderList == null || orderList.size() != 1){
					    log.info("订单信息不存在，订单号"+outTradeNo);
						return "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
					}
					Order order = new Order();
					order.setId(orderList.get(0).getId());
					order.setReceReturnCode(returnCode);
					order.setReceReturnMsg(resultMap.get("return_msg"));
					order.setReceErrCode(resultMap.get("err_code"));
					order.setReceErrCodeDes(resultMap.get("err_code_des"));
					order.setTransactionId(resultMap.get("transaction_id"));
					order.setBankType(resultMap.get("bank_type"));
					order.setSettlementTotalFee(resultMap.get("settlement_total_fee") != null? Integer.parseInt(resultMap.get("settlement_total_fee")):0);
					order.setCashFee(resultMap.get("cash_fee") != null? Integer.parseInt(resultMap.get("cash_fee")):0);
					order.setCashFeeType(resultMap.get("cash_fee_type"));
					order.setTimeEnd(resultMap.get("time_end"));
					
					String resultCode = resultMap.get("result_code");
					order.setReceResultCode(resultCode);
					if("SUCCESS".equals(resultCode)){
						order.setOrderStatus(5);
					}else{
						order.setOrderStatus(6);
					}
					orderMapper.updateByPrimaryKeySelective(order);

					ProductDetailExample detailExample = new ProductDetailExample();
					ProductDetailExample.Criteria criteria1 = detailExample.createCriteria();
					criteria1.andStudentIdEqualTo(orderList.get(0).getStudentId());
					criteria1.andProductIdEqualTo(orderList.get(0).getProductId());
					//学生该账单修改成已支付
					ProductDetail detail =new ProductDetail();
					detail.setState(1);
					productDetailMapper.updateByExampleSelective(detail,detailExample);
				}
			}
		} catch (Exception e) {
			log.error(e.toString(),e);
		}
		return "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
	}
	
	
	private String getSignature(String noncestr,long timestamp){
		String ticket = wxBusinessUtils.getJsapiTicket();
		if(StringUtils.isEmpty(ticket)) return null;
		String str="jsapi_ticket="+ticket+"&noncestr="+noncestr+"&timestamp="+timestamp+"&url=http://mp.weixin.qq.com?params=value";
		return SHA1(str);
	}
	
	private String SHA1(String str) {
	    try {
	        MessageDigest digest = java.security.MessageDigest
	                .getInstance("SHA-1"); //如果是SHA加密只需要将"SHA-1"改成"SHA"即可
	        digest.update(str.getBytes());
	        byte messageDigest[] = digest.digest();
	        // Create Hex String
	        StringBuffer hexStr = new StringBuffer();
	        // 字节数组转换为 十六进制 数
	        for (int i = 0; i < messageDigest.length; i++) {
	            String shaHex = Integer.toHexString(messageDigest[i] & 0xFF);
	            if (shaHex.length() < 2) {
	                hexStr.append(0);
	            }
	            hexStr.append(shaHex);
	        }
	        return hexStr.toString();
	    } catch (NoSuchAlgorithmException e) {
	        e.printStackTrace();
	    }
	    return null;
	}
	
}
