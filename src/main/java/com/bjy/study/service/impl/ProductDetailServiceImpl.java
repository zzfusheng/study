package com.bjy.study.service.impl;

import com.bjy.study.common.DateUtil;
import com.bjy.study.common.PageDto;
import com.bjy.study.dao.ProductDetailMapper;
import com.bjy.study.dao.SchoolDao;
import com.bjy.study.dao.StudentInfoMapper;
import com.bjy.study.dto.req.ProductDetailReq;
import com.bjy.study.dto.rsp.ProductDetailResp;
import com.bjy.study.dto.rsp.ProductTotalResp;
import com.bjy.study.model.*;
import com.bjy.study.service.ProductDetailService;
import com.bjy.study.util.LoginUtils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;


@Service
public class ProductDetailServiceImpl implements ProductDetailService {
    @Autowired
    ProductDetailMapper productDetailMapper;
    @Autowired
    StudentInfoMapper studentInfoMapper;
    @Autowired
    SchoolDao schoolDao;

    @Override
    public ProductTotalResp queryList(ProductDetailReq req) {
        ProductTotalResp totalResp =new ProductTotalResp();
        Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
        ProductDetailExample example = new ProductDetailExample();
        ProductDetailExample.Criteria criteria = example.createCriteria();

        ProductDetailExample example1 = new ProductDetailExample();
        ProductDetailExample.Criteria criteria1 = example1.createCriteria();

        criteria1.andSchoolIdEqualTo(schoolId);
        criteria1.andIsDeleteEqualTo(0);
        criteria1.andProductIdEqualTo(req.getProductId());
        List<ProductDetail> csList1 =  productDetailMapper.selectByExample(example1);
       int total =  csList1.stream().collect(Collectors.summingInt(ProductDetail::getFee));
       //已支付
        int realityTotal =  csList1.stream().filter(a->a.getState()==1).collect(Collectors.summingInt(ProductDetail::getFee));

        totalResp.setRealityFee(realityTotal);
        totalResp.setTotalFee(total);
        if(null!=req.getClassId()){
            criteria.andClassIdEqualTo(req.getClassId());
        }
        if(null!=req.getGradeId()) {
            criteria.andGradeIdEqualTo(req.getGradeId());
        }
        if(null!=req.getStudentId()){
            criteria.andStudentIdEqualTo(req.getStudentId());
        }
        if(null!=req.getProductId()){
            criteria.andProductIdEqualTo(req.getProductId());
        }
        if(null!=req.getState()){
            criteria.andStateEqualTo(req.getState());
        }
        if(StringUtils.isNotBlank(req.getStudentName())){
            StudentInfoExample studentInfoExample = new StudentInfoExample();
            StudentInfoExample.Criteria cri = studentInfoExample.createCriteria();
            cri.andIsDeleteEqualTo(0);
            cri.andIsFinishEqualTo(0);
            studentInfoExample.or(studentInfoExample.createCriteria().andNameLike("%"+req.getStudentName()+"%"));
            studentInfoExample.or(studentInfoExample.createCriteria().andPinyinLike("%"+req.getStudentName()+"%"));
            studentInfoExample.or(studentInfoExample.createCriteria().andStudentNumberLike("%"+req.getStudentName()+"%"));
            cri.andSchoolIdEqualTo(schoolId);
          List<StudentInfo> infoList=  studentInfoMapper.selectByExample(studentInfoExample);
          if(CollectionUtils.isNotEmpty(infoList)){
           List<Long> ids=   infoList.stream().map(it->it.getId()).collect(Collectors.toList());
           criteria.andStudentIdIn(ids);
          }

        }
        criteria.andIsDeleteEqualTo(0);
        example.setOrderByClause("creation_date desc");
        if(req.getPageDto() ==null){
            req.setPageDto(new PageDto());
            req.getPageDto().setPageNum(1);
            req.getPageDto().setPageSize(10);
        }
        int rows = productDetailMapper.countByExample(example);
        req.getPageDto().setCount(rows);
        example.setLimitStart((req.getPageDto().getPageNum()-1)*req.getPageDto().getPageSize());
        example.setLimitEnd(req.getPageDto().getPageSize());
        List<ProductDetail> csList =  productDetailMapper.selectByExample(example);
        req.getPageDto().setCurPageCount(CollectionUtils.isNotEmpty(csList) ? csList.size():0);
        List<ProductDetailResp> respList = new ArrayList<>();
        if(CollectionUtils.isNotEmpty(csList)){
            for(ProductDetail detail:csList){
                ProductDetailResp resp = new ProductDetailResp();
                resp.setStudentId(detail.getStudentId());
               StudentInfo info= studentInfoMapper.selectByPrimaryKey(detail.getStudentId());
               if(null!=info){
                   resp.setTel(info.getTelNumber());
                   resp.setStudentName(info.getName());
               }
            resp.setSchoolId(detail.getSchoolId());
              List<School> schoolList = schoolDao.qryById(detail.getSchoolId());
              if(CollectionUtils.isNotEmpty(schoolList)){
                  resp.setSchoolName(schoolList.get(0).getName());
              }
              resp.setClassId(detail.getClassId());
              resp.setClassName(detail.getClassName());
              resp.setGradeId(detail.getClassId());
              resp.setGradeName(detail.getGradeName());
              resp.setProductName(detail.getProductName());
              resp.setProductId(detail.getProductId());
              resp.setPayPeriod(detail.getPayPeriod());
              resp.setPayStartTime(detail.getStartTime().getTime());
              resp.setPayEndTime(detail.getEndTime().getTime());
              resp.setFee(detail.getFee());
              resp.setState(detail.getState());
              if(detail.getState()==0){//未支付
               boolean bool =   DateUtil.compareDate(new Date(),detail.getEndTime());

               if(bool){//现在时间大于截止时间
                   resp.setStateName("已逾期");
               }else{
                   resp.setStateName("待支付");

               }

              }else if(detail.getState()==1){
                  resp.setStateName("已支付");
              }
                respList.add(resp);
            }

        }

        totalResp.setRespList(respList);
        return totalResp;
    }


    @Override
    public List<ProductDetailResp> queryMobileList(ProductDetailReq req) {
        Long schoolId = LoginUtils.getParentCurrentUser().getCurrentStudent().getSchoolId();
        ProductDetailExample example = new ProductDetailExample();
        ProductDetailExample.Criteria criteria = example.createCriteria();

        if(null!=req.getClassId()){
            criteria.andClassIdEqualTo(req.getClassId());
        }
        if(null!=req.getGradeId()) {
            criteria.andGradeIdEqualTo(req.getGradeId());
        }
        if(null!=req.getStudentId()){
            criteria.andStudentIdEqualTo(req.getStudentId());
        }
        if(null!=req.getProductId()){
            criteria.andProductIdEqualTo(req.getProductId());
        }
        if(null!=req.getState()){
            criteria.andStateEqualTo(req.getState());
        }
        if(StringUtils.isNotBlank(req.getStudentName())){
            StudentInfoExample studentInfoExample = new StudentInfoExample();
            StudentInfoExample.Criteria cri = studentInfoExample.createCriteria();
            cri.andIsDeleteEqualTo(0);
            cri.andIsFinishEqualTo(0);
            cri.andNameLike("%"+req.getStudentName()+"%");
            cri.andSchoolIdEqualTo(schoolId);
            List<StudentInfo> infoList=  studentInfoMapper.selectByExample(studentInfoExample);
            if(CollectionUtils.isNotEmpty(infoList)){
                List<Long> ids=   infoList.stream().map(it->it.getId()).collect(Collectors.toList());
                criteria.andStudentIdIn(ids);
            }

        }
        criteria.andIsDeleteEqualTo(0);
        example.setOrderByClause("creation_date desc");
        if(req.getPageDto() ==null){
            req.setPageDto(new PageDto());
            req.getPageDto().setPageNum(1);
            req.getPageDto().setPageSize(10);
        }
        int rows = productDetailMapper.countByExample(example);
        req.getPageDto().setCount(rows);
        example.setLimitStart((req.getPageDto().getPageNum()-1)*req.getPageDto().getPageSize());
        example.setLimitEnd(req.getPageDto().getPageSize());
        List<ProductDetail> csList =  productDetailMapper.selectByExample(example);
        req.getPageDto().setCurPageCount(CollectionUtils.isNotEmpty(csList) ? csList.size():0);
        List<ProductDetailResp> respList = new ArrayList<>();
        if(CollectionUtils.isNotEmpty(csList)){
            for(ProductDetail detail:csList){
                ProductDetailResp resp = new ProductDetailResp();
                resp.setStudentId(detail.getStudentId());
                StudentInfo info= studentInfoMapper.selectByPrimaryKey(detail.getStudentId());
                if(null!=info){
                    resp.setTel(info.getTelNumber());
                    resp.setStudentName(info.getName());
                }
                resp.setSchoolId(detail.getSchoolId());
                List<School> schoolList = schoolDao.qryById(detail.getSchoolId());
                if(CollectionUtils.isNotEmpty(schoolList)){
                    resp.setSchoolName(schoolList.get(0).getName());
                }
                resp.setClassId(detail.getClassId());
                resp.setClassName(detail.getClassName());
                resp.setGradeId(detail.getClassId());
                resp.setGradeName(detail.getGradeName());
                resp.setProductName(detail.getProductName());
                resp.setProductId(detail.getProductId());
                resp.setPayPeriod(detail.getPayPeriod());
                resp.setPayStartTime(detail.getStartTime().getTime());
                resp.setPayEndTime(detail.getEndTime().getTime());
                resp.setFee(detail.getFee());
                resp.setState(detail.getState());
                if(detail.getState()==0){//未支付
                    boolean bool =   DateUtil.compareDate(new Date(),detail.getEndTime());

                    if(bool){//现在时间大于截止时间
                        resp.setStateName("已逾期");

                    }else{
                        resp.setStateName("待支付");
                    }

                }else if(detail.getState()==1){
                    resp.setStateName("已支付");
                }
                respList.add(resp);
            }

        }
        return respList;
    }

    @Override
    public List<ProductDetailResp> queryExportList(ProductDetailReq req) {
        Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
        ProductDetailExample example = new ProductDetailExample();
        ProductDetailExample.Criteria criteria = example.createCriteria();

        if(null!=req.getClassId()){
            criteria.andClassIdEqualTo(req.getClassId());
        }
        if(null!=req.getGradeId()) {
            criteria.andGradeIdEqualTo(req.getGradeId());
        }
        if(null!=req.getStudentId()){
            criteria.andStudentIdEqualTo(req.getStudentId());
        }
        if(null!=req.getProductId()){
            criteria.andProductIdEqualTo(req.getProductId());
        }
        if(null!=req.getState()){
            criteria.andStateEqualTo(req.getState());
        }
        if(StringUtils.isNotBlank(req.getStudentName())){
            StudentInfoExample studentInfoExample = new StudentInfoExample();
            StudentInfoExample.Criteria cri = studentInfoExample.createCriteria();
            cri.andIsDeleteEqualTo(0);
            cri.andIsFinishEqualTo(0);
            cri.andNameLike("%"+req.getStudentName()+"%");
            cri.andSchoolIdEqualTo(schoolId);
            List<StudentInfo> infoList=  studentInfoMapper.selectByExample(studentInfoExample);
            if(CollectionUtils.isNotEmpty(infoList)){
                List<Long> ids=   infoList.stream().map(it->it.getId()).collect(Collectors.toList());
                criteria.andStudentIdIn(ids);
            }

        }
        criteria.andIsDeleteEqualTo(0);
        example.setOrderByClause("creation_date desc");
        List<ProductDetail> csList =  productDetailMapper.selectByExample(example);
        List<ProductDetailResp> respList = new ArrayList<>();
        if(CollectionUtils.isNotEmpty(csList)){
            for(ProductDetail detail:csList){
                ProductDetailResp resp = new ProductDetailResp();
                resp.setStudentId(detail.getStudentId());
                StudentInfo info= studentInfoMapper.selectByPrimaryKey(detail.getStudentId());
                if(null!=info){
                    resp.setTel(info.getTelNumber());
                    resp.setStudentName(info.getName());
                }
                resp.setSchoolId(detail.getSchoolId());
                List<School> schoolList = schoolDao.qryById(detail.getSchoolId());
                if(CollectionUtils.isNotEmpty(schoolList)){
                    resp.setSchoolName(schoolList.get(0).getName());
                }
                resp.setClassId(detail.getClassId());
                resp.setClassName(detail.getClassName());
                resp.setGradeId(detail.getClassId());
                resp.setGradeName(detail.getGradeName());
                resp.setProductName(detail.getProductName());
                resp.setProductId(detail.getProductId());
                resp.setPayPeriod(detail.getPayPeriod());
                resp.setPayStartTime(detail.getStartTime().getTime());
                resp.setPayEndTime(detail.getEndTime().getTime());
                resp.setStartTime(detail.getStartTime());
                resp.setEndTime(detail.getEndTime());
                resp.setFee(detail.getFee());
                resp.setState(detail.getState());
                if(detail.getState()==0){//未支付
                    boolean bool =   DateUtil.compareDate(new Date(),detail.getEndTime());

                    if(bool){//现在时间大于截止时间
                        resp.setStateName("已逾期");
                    }else{
                        resp.setStateName("待支付");

                    }

                }else if(detail.getState()==1){
                    resp.setStateName("已支付");
                }
                respList.add(resp);
            }

        }
        return respList;
    }
}
