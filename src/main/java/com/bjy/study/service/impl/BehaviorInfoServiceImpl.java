package com.bjy.study.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.annotation.Resource;

import com.bjy.study.common.ApiResult;
import com.bjy.study.dao.BehaviorInfoMapper;
import com.bjy.study.dao.ClassesMapper;
import com.bjy.study.dao.StudentInfoMapper;
import com.bjy.study.dao.TeacherMapper;
import com.bjy.study.dto.req.BehaviorInfoDto;
import com.bjy.study.dto.req.MessageReceiver;
import com.bjy.study.dto.req.SendMessageReq;
import com.bjy.study.dto.req.StudentInfoDto;
import com.bjy.study.dto.rsp.BehaviorInfoResp;
import com.bjy.study.dto.rsp.MobileBehaviorInfoDto;
import com.bjy.study.model.*;
import com.bjy.study.service.BehaviorInfoService;
import com.bjy.study.service.MessageService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.util.CollectionUtils;
import com.google.common.base.Preconditions;

import lombok.extern.slf4j.Slf4j;

/**
 * 服务实现类
 * @author zm
 *
 */
@Slf4j
@Service
public class BehaviorInfoServiceImpl implements BehaviorInfoService {
	
	@Autowired
	private BehaviorInfoMapper behaviorInfoMapper;
	@Autowired
	private StudentInfoMapper studentInfoMapper;
	@Autowired
	private MessageService messageService;

	@Autowired
	private ClassesMapper classesMapper;


	@Autowired
	private TeacherMapper teacherMapper;








	/**
	 * 添加{操行记录表}数据
	 * @param req {操行记录表}对象
	 * @return 结果
	 */
	@Override
	public ApiResult add(BehaviorInfoDto req, Long operatorId) {
        log.info("addBehaviorInfo with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");
        if(CollectionUtils.isEmpty(req.getInfoDtoList())){
        	return  ApiResultUtils.ERROR(1003001,"学生列表不能为空",null);
		}
        if(null==req.getSchoolId()){
			return  ApiResultUtils.ERROR(1003001,"学校不能为空",null);
		}
        if(null==req.getTypeId()){
			return  ApiResultUtils.ERROR(1003001,"操行类型不能为空",null);
		}
		if(null==req.getDetailId()){
			return  ApiResultUtils.ERROR(1003001,"考核项不能为空",null);
		}
		if(null==req.getBehaviorTime()){
			return  ApiResultUtils.ERROR(1003001,"登记时间不能为空",null);
		}
		if(StringUtils.isBlank(req.getTeacherComment())){
			return  ApiResultUtils.ERROR(1003001,"教师评语不能为空",null);
		}
        List<BehaviorInfo> behaviorInfoList = new ArrayList<>();
		List<SendMessageReq> sendList=new ArrayList<>();
        for(StudentInfoDto dto:req.getInfoDtoList()){
			BehaviorInfo info =new BehaviorInfo();
			info.setStudentId(dto.getId());
			info.setStudentName(dto.getName());
			info.setStudentPinyin(dto.getPinyin());
			info.setStudentNo(dto.getStudentNumber());
			info.setSex(dto.getSex());
			info.setClassId(dto.getClassId());
			info.setClassName(dto.getClassName());
			info.setGradeId(dto.getGradeId());
			info.setGradeName(dto.getGradeName());
			info.setTypeId(req.getTypeId());
			info.setTypeName(req.getTypeName());
			info.setDetailId(req.getDetailId());
			info.setDetailName(req.getDetailName());
			info.setDirection(req.getDirection());
			info.setTeacherComment(req.getTeacherComment());
			info.setIsSend(req.getIsSend());
			info.setCreationBy(operatorId);
			info.setUpdateBy(operatorId);
			info.setSchoolId(req.getSchoolId());
			info.setBehaviorTime(req.getBehaviorTime());
			behaviorInfoList.add(info);
			//发送家长选的是
			if(1==req.getIsSend()){
				StudentInfoExample studentInfoExample = new StudentInfoExample();
				StudentInfoExample.Criteria criteria = studentInfoExample.createCriteria();
				criteria.andIdEqualTo(dto.getId());
				criteria.andSchoolIdEqualTo(req.getSchoolId());
				criteria.andIsDeleteEqualTo(0);
				List<StudentInfo> infoList = studentInfoMapper.selectByExample(studentInfoExample);
				if(!CollectionUtils.isEmpty(infoList)){
					SendMessageReq sendMessageReq =new SendMessageReq();
					sendMessageReq.setType(3);//操行
					String msg = infoList.get(0).getName()+"家长您好，您小孩有一条操行记录请查收:"+req.getDetailName()+","+req.getTeacherComment();
					List<MessageReceiver> receiverList=new ArrayList<>();
					MessageReceiver receiver = new MessageReceiver();
					receiver.setId(dto.getId());//学生id
					receiver.setName(dto.getName());//学生姓名
					receiver.setMobile(infoList.get(0).getTelNumber());
					receiver.setStudentNo(dto.getStudentNumber());
					receiver.setClassesId(dto.getClassId());
					receiver.setClassesName(dto.getClassName());
					receiver.setGreadeId(dto.getGradeId());
					receiver.setGreadeName(dto.getGradeName());
					receiverList.add(receiver);
					sendMessageReq.setMsg(msg);
					sendMessageReq.setReceiver(receiverList);
					sendList.add(sendMessageReq);

				}
			}

		}
        if(!CollectionUtils.isEmpty(behaviorInfoList)){
			behaviorInfoMapper.insertAll(behaviorInfoList);
		}

        if(!CollectionUtils.isEmpty(sendList)){
			messageService.sendList(sendList);
		}

        return ApiResultUtils.SUCCESS();
	}

	/**
	 * 更新{操行记录表}数据
	 * @param req {操行记录表}对象
	 * @return 结果
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int mod(BehaviorInfo req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
        return this.behaviorInfoMapper.updateByPrimaryKeySelective(req);
	}
	/**
	 * 根据{操行记录表}id删除数据
	 * @param req {操行记录表}id
	 * @return
	 */
	@Override
	public int del(BehaviorInfo req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
       req.setIsDelete(1);
       req.setUpdateBy(operatorId);
        return this.behaviorInfoMapper.updateByPrimaryKeySelective(req);
         
	}
	/**
	 * 根据{操行记录表}id查询数据信息
	 * @param req {操行记录表}id
	 * @return
	  */
	@Override
	public ApiResult getDetail(BehaviorInfo req, Long operatorId) {
        log.info("query behaviorInfo details with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");
		BehaviorInfoExample exam = new BehaviorInfoExample();
        BehaviorInfoExample.Criteria cri = exam.createCriteria();
        cri.andIdEqualTo(req.getId());
        //查询数据列表
        List<BehaviorInfo> dataList = behaviorInfoMapper.selectByExample(exam);


		if(CollectionUtils.isEmpty(dataList)){
			return ApiResultUtils.SUCCESS();
		}

		return ApiResultUtils.SUCCESS(dataList.get(0), null);
	}
	/**
	 * 根据条件查询数据
	 * @return
	  */
	@Override
	public ApiResult queryList(BehaviorInfoListQueryReq req, Long operatorId) {
        log.info("queryList with params={},operatorId={}", req, operatorId);
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		if(null==schoolId){
			return ApiResultUtils.ERROR(1003003, "学校为空",null);
		}
		if(CollectionUtils.isEmpty(req.getClassList())){
			return ApiResultUtils.ERROR(1003003, "无权限查看",null);
		}
		req.setSchoolId(schoolId);
		int count = behaviorInfoMapper.queryCount(req);
		req.getPageDto().setCount(count);
		int limit= (req.getPageDto().getPageNum()-1)*req.getPageDto().getPageSize();
		req.setBeginLimit(limit);
		int size=req.getPageDto().getPageSize();
		req.setPageSize(size);
        //查询数据列表
        List<BehaviorInfo> dataList = behaviorInfoMapper.queryInfoList(req);
		if(CollectionUtils.isEmpty(dataList)){
			return ApiResultUtils.SUCCESS();
		}
		List<BehaviorInfoResp> respList = new ArrayList<>();
		for(BehaviorInfo info:dataList){
			BehaviorInfoResp resp = new BehaviorInfoResp();
			resp.setStudentId(info.getStudentId());
			resp.setStudentName(info.getStudentName());
			resp.setStudentNo(info.getStudentNo());
			resp.setStudentPinyin(info.getStudentPinyin());
			resp.setClassId(info.getClassId());
			Classes classes = classesMapper.selectByPrimaryKey(info.getClassId());
			if(null!=classes){
				resp.setClassName(classes.getClassName());
			}else {
				resp.setClassName("未知班级");
			}
			resp.setGradeId(info.getGradeId());
			resp.setGradeName(info.getGradeName());
			resp.setTypeId(info.getTypeId());
			resp.setTypeName(info.getTypeName());
			resp.setSex(info.getSex());
			resp.setDetailId(info.getDetailId());
			resp.setDetailName(info.getDetailName());
			resp.setId(info.getId());
			resp.setDirection(info.getDirection());
			resp.setTeacherComment(info.getTeacherComment());
			resp.setSex(info.getSex());
			resp.setIsSend(info.getIsSend());
			resp.setIsDelete(info.getIsDelete());
			resp.setUpdateBy(info.getUpdateBy());
			resp.setUpdateDate(info.getUpdateDate());
			resp.setCreationBy(info.getCreationBy());
			resp.setCreationDate(info.getCreationDate());
			resp.setBehaviorTime(info.getBehaviorTime());
			resp.setLongTime(info.getBehaviorTime().getTime());
			StudentInfo studentInfo= studentInfoMapper.selectByPrimaryKey(info.getStudentId());
			if(null!=studentInfo){
				resp.setPic(studentInfo.getPic());
			}
			Teacher teacher=teacherMapper.selectByPrimaryKey(info.getCreationBy());
			if(null!=teacher){
				resp.setTeacherName(teacher.getName());
			}else {
				resp.setTeacherName("无名");
			}
			resp.setSchoolId(info.getSchoolId());
			respList.add(resp);
		}

		return ApiResultUtils.SUCCESS(respList, req.getPageDto());
	}


	/**
	 * 家长端操行记录
	 * @param req
	 * @param operatorId
	 * @return
	 */
	@Override
	public ApiResult behaviorInfolist(BehaviorInfoListQueryReq req, Long operatorId) {
		log.info("queryList with params={},operatorId={}", req, operatorId);
		Long schoolId = LoginUtils.getParentCurrentUser().getCurrentStudent().getSchoolId();
		if(null==schoolId){
			return ApiResultUtils.ERROR(1003003, "学校为空",null);
		}
		if(null==req.getStudentId()){
			return ApiResultUtils.ERROR(1003003, "学生为空",null);
		}
		req.setSchoolId(schoolId);
		int count = behaviorInfoMapper.queryMobileCount(req);
		req.getPageDto().setCount(count);
		int limit= (req.getPageDto().getPageNum()-1)*req.getPageDto().getPageSize();
		req.setBeginLimit(limit);
		int size=req.getPageDto().getPageSize();
		req.setPageSize(size);
		//查询数据列表
		List<BehaviorInfo> dataList = behaviorInfoMapper.queryMobileInfoList(req);
		List<MobileBehaviorInfoDto> infoDtoList = new ArrayList<>();
		if(!CollectionUtils.isEmpty(dataList)){
			for(BehaviorInfo info:dataList){
				MobileBehaviorInfoDto infoDto=new MobileBehaviorInfoDto();
				infoDto.setBehaviotTime(info.getBehaviorTime());
				infoDto.setTypeName(info.getTypeName());
				infoDto.setDetailName(info.getDetailName());
				infoDto.setTeahcerComment(info.getTeacherComment());
				Teacher teacher=teacherMapper.selectByPrimaryKey(info.getCreationBy());
				if(null!=teacher){
					infoDto.setTeahcerName(teacher.getName());
				}else {
					infoDto.setTeahcerName("无名");
				}

				infoDto.setLongTime(info.getBehaviorTime().getTime());
				infoDtoList.add(infoDto);
			}
		}
		return ApiResultUtils.SUCCESS(infoDtoList,req.getPageDto());
	}


}
