package com.bjy.study.service.impl;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dao.*;
import com.bjy.study.dto.rsp.ProductResp;
import com.bjy.study.model.*;
import com.bjy.study.service.ProductService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.list.AbstractLinkedList;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {
    @Autowired
    ProductMapper productMapper;
    @Autowired
    SchoolDao schoolDao;

    @Autowired
    ProductDetailMapper productDetailMapper;
    @Autowired
    StudentInfoMapper studentInfoMapper;
    @Autowired
    ClassesMapper classesMapper;
    @Autowired
    GradeMapper gradeMapper;

    @Override
    public void add(Product req) {

        Long schoolId= LoginUtils.getCurrentUser().getSchoolId();
        req.setSchoolId(schoolId);
        req.setState(1);//草稿
        req.setIsDelete(0);
        req.setCreationBy(LoginUtils.getCurrentUser().getId());
        productMapper.insertSelective(req);


    }

    @Override
    public void uupdate(Product req) {
        req.setUpdateBy(LoginUtils.getCurrentUser().getId());

        productMapper.updateByPrimaryKeySelective(req);
    }

    @Override
    public void del(Product req) {
        req.setIsDelete(1);

        productMapper.updateByPrimaryKeySelective(req);


    }

    @Override
    public ApiResult queryList(Product req) {
        ProductExample example = new ProductExample();
        ProductExample.Criteria criteria = example.createCriteria();
        if(StringUtils.isNotBlank(req.getName())){
            criteria.andNameLike("%"+req.getName()+"%");
        }

        criteria.andIsDeleteEqualTo(0);
        Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
        criteria.andSchoolIdEqualTo(schoolId);
        example.setOrderByClause("creation_date desc");
       List<Product> productList =  productMapper.selectByExample(example);
       List<ProductResp> respList = new ArrayList<>();
       if(CollectionUtils.isEmpty(productList)){
           return ApiResultUtils.SUCCESS(respList,null);
       }
        for(Product product:productList){
            ProductResp resp = new ProductResp();
            resp.setSchoolId(product.getSchoolId());
            List<School>  schools=  schoolDao.qryById(product.getSchoolId());
            if(CollectionUtils.isNotEmpty(schools)){

                resp.setSchoolName(schools.get(0).getName());
            }
            resp.setId(product.getId());
            resp.setName(product.getName());
            resp.setPayPeriod(product.getPayPeriod());
            resp.setIsDelete(product.getIsDelete());
            resp.setFee(product.getFee());
            resp.setPayStartTime(product.getStartTime().getTime());
            resp.setPayEndTime(product.getEndTime().getTime());
            resp.setState(product.getState());
            if(product.getState()==1){
                resp.setStateName("草稿");
            }else if(product.getState()==2){//支付中
                ProductDetailExample example1 = new ProductDetailExample();
                ProductDetailExample.Criteria cri = example1.createCriteria();
                cri.andProductIdEqualTo(product.getId());
               List<ProductDetail> detailList =  productDetailMapper.selectByExample(example1);
               if(CollectionUtils.isEmpty(detailList)){
                   resp.setStateName("支付中");
               }else{
                   boolean bool = detailList.stream().anyMatch(a -> a.getState()==0);
                   if(bool){
                       resp.setStateName("支付中");
                   }else{
                       resp.setStateName("已支付");
                   }
               }
            }
            respList.add(resp);


        }
        return ApiResultUtils.SUCCESS(respList,null);
    }

    @Override
    public ApiResult publish(Product req) {

    Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
    Product product = productMapper.selectByPrimaryKey(req.getId());
    if(null==product){
            return ApiResultUtils.ERROR(1005001,"商品不存在",null);
    }
    StudentInfoExample studentInfoExample = new StudentInfoExample();
    StudentInfoExample.Criteria criteria = studentInfoExample.createCriteria();
    criteria.andSchoolIdEqualTo(schoolId);
    criteria.andIsFinishEqualTo(0);
    criteria.andIsDeleteEqualTo(0);
    List<StudentInfo> infoList = studentInfoMapper.selectByExample(studentInfoExample);
    if(CollectionUtils.isEmpty(infoList)){
        return ApiResultUtils.ERROR(1005001,"该学校下没有学生",null);
    }

    List<ProductDetail> detailList =new ArrayList<>();
    for(StudentInfo info:infoList){
        ProductDetail productDetail = new ProductDetail();
        productDetail.setClassId(info.getClassId());
        productDetail.setGradeId(info.getGradeId());
        productDetail.setSchoolId(schoolId);
        productDetail.setStudentId(info.getId());
        productDetail.setPayPeriod(product.getPayPeriod());
        productDetail.setProductName(product.getName());
        productDetail.setStartTime(product.getStartTime());
        productDetail.setEndTime(product.getEndTime());
        productDetail.setFee(product.getFee());
        productDetail.setState(0);//未支付
       Classes classes= classesMapper.selectByPrimaryKey(info.getClassId());
       if(null!=classes){
           productDetail.setClassName(classes.getClassName());
       }
       Grade grade = gradeMapper.selectByPrimaryKey(info.getGradeId());
       if(null!=grade){
           productDetail.setGradeName(grade.getGradeName());
       }
       productDetail.setCreationBy(LoginUtils.getCurrentUser().getId());
       productDetail.setIsDelete(0);

       productDetail.setProductId(product.getId());
        detailList.add(productDetail);

    }
    if(CollectionUtils.isNotEmpty(detailList)){
        productDetailMapper.insertAll(detailList);
    }

    req.setState(2);//商品发布后为支付中
        req.setUpdateBy(LoginUtils.getCurrentUser().getId());
        productMapper.updateByPrimaryKeySelective(req);
    return  ApiResultUtils.SUCCESS();
    }
}
