package com.bjy.study.controller;


import com.bjy.study.common.ApiResult;
import com.bjy.study.model.Product;
import com.bjy.study.service.ProductService;
import com.bjy.study.util.ApiResultUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品 控制层
 * @author zm
 *
 */
@Controller
@RequestMapping("/product")
@Slf4j
public class ProductController {
	@Autowired
	private ProductService productService;

    /**
     * 新增账单信息
     * @param req
     * @return
     */
    @ResponseBody
    @RequestMapping("/add")
    public ApiResult add(@RequestBody Product req){
        productService.add(req);
        return ApiResultUtils.SUCCESS();
    }

    @ResponseBody
    @RequestMapping("mod.json")
	public ApiResult mod(@RequestBody Product req)
	{
        productService.uupdate(req);
        return ApiResultUtils.SUCCESS();
	}
	
    @ResponseBody
    @RequestMapping("del.json")
	public ApiResult del(@RequestBody Product req)
	{
        productService.del(req);
        return ApiResultUtils.SUCCESS();
	}
	
    @ResponseBody
    @RequestMapping("list.json")
	public ApiResult list(@RequestBody Product req)
	{
    	return productService.queryList(req);
	}


    @ResponseBody
    @RequestMapping("publish.json")
    public ApiResult publish(@RequestBody Product req)
    {
        return productService.publish(req);
    }

	
}
