package com.bjy.study.service;

import com.bjy.study.common.ApiResult;
import com.bjy.study.model.Product;

public interface ProductService {
    void add(Product req);

    void uupdate(Product req);

    void del(Product req);

    ApiResult queryList(Product req);

    ApiResult publish(Product req);
}
