package com.bjy.study.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;


import com.bjy.study.common.ApiResult;
import com.bjy.study.common.POIUtil;
import com.bjy.study.dao.*;
import com.bjy.study.dto.req.StudentClassDTO;
import com.bjy.study.dto.req.StudentInfoDto;
import com.bjy.study.dto.req.StudentInfoListQueryReq;
import com.bjy.study.dto.rsp.StudentListResp;
import com.bjy.study.model.*;
import com.bjy.study.service.ChangeClassInfoService;
import com.bjy.study.service.StudentInfoService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;
import com.google.common.base.Preconditions;

import lombok.extern.slf4j.Slf4j;


/**
 * 服务实现类
 * @author zm
 *
 */
@Slf4j
@Service
public class StudentInfoServiceImpl implements StudentInfoService {
	
	@Autowired
	private StudentInfoMapper studentInfoMapper;
	@Autowired
	private ChangeClassInfoService changeClassInfoService;


	@Autowired
	private ClassesMapper classesMapper;

	@Autowired
	private GradeMapper gradeMapper;
	@Autowired
	private ProvinceMapper provinceMapper;
	@Autowired
	private CityMapper cityMapper;
	@Autowired
	private CountyMapper countyMapper;
	@Autowired
	private ParentMapper parentMapper;


	

	private static final int maxRowNum = 4000;
    

    
    /**
	 * 添加{学生信息}数据
	 * @param req
	 * {学生信息}对象
	 * @return 结果
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int add(StudentInfoDto req, Long operatorId) {
        log.info("addStudentInfo with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");
		StudentInfo studentInfo = new StudentInfo();
        BeanUtils.copyProperties(req, studentInfo);
        studentInfo.setCreationBy(operatorId);
        studentInfo.setUpdateBy(operatorId);
		int i=0;
		 i=studentInfoMapper.insertSelective(studentInfo);
		if(!CollectionUtils.isEmpty(req.getParents())){
			for(Parent parent :req.getParents()){
				parent.setStudentId(studentInfo.getId());
				parent.setCreationBy(operatorId);
				parent.setUpdateBy(operatorId);
			}

			parentMapper.insertAll(req.getParents());

		}
        return i;
	}

	/**
	 * 更新{学生信息}数据
	 * @param req {学生信息}对象
	 * @return 结果
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int mod(StudentInfoDto req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
		StudentInfo studentInfo = new StudentInfo();
        BeanUtils.copyProperties(req, studentInfo);
		studentInfo.setUpdateBy(operatorId);
		int i =studentInfoMapper.updateByPrimaryKeySelective(studentInfo);
		if(!CollectionUtils.isEmpty(req.getParents())){
			for (Parent parent:req.getParents()){
				parentMapper.updateByPrimaryKeySelective(parent);
			}
		}
        return i;
	}
	/**
	 * 根据{学生信息}id删除数据
	 * @param req {学生信息}id
	 * @return
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public int del(StudentInfo req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
		StudentInfo studentInfo = new StudentInfo();
		//删除字段
		studentInfo.setIsDelete(1);
		studentInfo.setId(req.getId());
		int i =studentInfoMapper.updateByPrimaryKeySelective(studentInfo);
		ParentExample example = new ParentExample();
		ParentExample.Criteria criteria =example.createCriteria();
		criteria.andStudentIdEqualTo(req.getId());
		criteria.andIsDeleteEqualTo(0);
		List<Parent> parentList = parentMapper.selectByExample(example);
		if(!CollectionUtils.isEmpty(parentList)){
			for(Parent parent :parentList){
				Parent parent1 = new Parent();
				parent1.setId(parent.getId());
				parent1.setIsDelete(1);
				parentMapper.updateByPrimaryKey(parent1);
			}
		}
        return i;
         
	}
	/**
	 * 根据{学生信息}id查询数据信息
	 * @param req {学生信息}id
	 * @return
	  */
	@Override
	public ApiResult getDetail(StudentInfo req, Long operatorId) {
        log.info("query studentInfo details with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");

        //查询数据列表
        StudentInfo info = studentInfoMapper.selectByPrimaryKey(req.getId());
		if(null==info){
			return ApiResultUtils.SUCCESS();
		}

		StudentInfoDto infoDto = new StudentInfoDto();
		infoDto.setId(info.getId());
		infoDto.setAddressNow(info.getAddressNow());
		infoDto.setClassId(info.getClassId());
		infoDto.setGradeId(info.getGradeId());
		infoDto.setBirthday(info.getBirthday());
		infoDto.setEducationStationNo(info.getEducationStationNo());
		infoDto.setEducationWay(info.getEducationWay());
		infoDto.setExamNumber(info.getExamNumber());
		infoDto.setHousehold(info.getHousehold());
		infoDto.setName(info.getName());
		infoDto.setPinyin(info.getPinyin());
		infoDto.setNation(info.getNation());
		infoDto.setPolitics(info.getPolitics());
		infoDto.setPostCode(info.getPostCode());
		Classes classes = classesMapper.selectByPrimaryKey(info.getClassId());
		if(null!=classes){
			infoDto.setClassName(classes.getClassName());
		}
		Grade grade = gradeMapper.selectByPrimaryKey(info.getGradeId());
		if(null!=grade){
			infoDto.setGradeName(grade.getGradeName());
		}
		infoDto.setCityName(getCityNames(info.getProvinceId(),info.getCityId(),info.getCountyId()));
		infoDto.setProvinceId(info.getProvinceId());
		infoDto.setCityId(info.getCityId());
		infoDto.setCountyId(info.getCountyId());
		infoDto.setStudentNo(info.getStudentNo());
		infoDto.setStudentNumber(info.getStudentNumber());
		infoDto.setSex(info.getSex());
		infoDto.setLastSchool(info.getLastSchool());
		infoDto.setPic(info.getPic());
		infoDto.setTelNumber(info.getTelNumber());
		infoDto.setSchoolId(info.getSchoolId());
		ParentExample example = new ParentExample();
		ParentExample.Criteria criteria =example.createCriteria();
		criteria.andStudentIdEqualTo(req.getId());
		criteria.andIsDeleteEqualTo(0);
		List<Parent> parentList = parentMapper.selectByExample(example);
		infoDto.setParents(parentList);
		return ApiResultUtils.SUCCESS(infoDto, null);
	}
	private String getCityNames(Long provinceId,Long cityId,Long countyId){
		Province province = provinceMapper.selectByPrimaryKey(provinceId);
		City city =cityMapper.selectByPrimaryKey(cityId);
		County county = countyMapper.selectByPrimaryKey(countyId);

		return province.getName()+"/"+city.getName()+"/"+county.getName();
	}

	/**
	 * 根据条件查询数据
	 * @return
	  */
	@Override
	public ApiResult queryList(StudentInfoListQueryReq req, Long operatorId) {
        log.info("queryList with params={},operatorId={}", req, operatorId);
        Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
        if(null==schoolId){
			return ApiResultUtils.ERROR(1003003, "用户学校为空",null);
		}
		req.setSchoolId(schoolId);
		List<StudentListResp> dataList = studentInfoMapper.queryStudentList(req);

		if(CollectionUtils.isEmpty(dataList)){
			return ApiResultUtils.SUCCESS();
		}
		Set<Long> classIds = dataList.stream().map(it->it.getClassId()).collect(Collectors.toSet());
		Set<Long> gradeIds = dataList.stream().map(it->it.getGradeId()).collect(Collectors.toSet());
		List<Long> classIdList = new ArrayList<>(classIds);
		List<Long> gradeIdsList = new ArrayList<>(gradeIds);
		//班级信息
		ClassesExample example = new ClassesExample();
		ClassesExample.Criteria criteria = example.createCriteria();
		criteria.andIdIn(classIdList);
		List<Classes> classes = classesMapper.selectByExample(example);
		Map<Long,String> classMap =  classes.stream().collect(Collectors.toMap(e->e.getId(),e->e.getClassName()));
		//年级信息
		GradeExample gradeExample = new GradeExample();
		GradeExample.Criteria criteriaGrade = gradeExample.createCriteria();
		criteriaGrade.andIdIn(gradeIdsList);
		List<Grade> grades = gradeMapper.selectByExample(gradeExample);

		Map<Long,String> gradeMap =  grades.stream().collect(Collectors.toMap(e->e.getId(),e->e.getGradeName()));
		for(StudentListResp resp:dataList){
			resp.setClassName(classMap.get(resp.getClassId()));
			resp.setGradeName(gradeMap.get(resp.getGradeId()));
		}

		return ApiResultUtils.SUCCESS(dataList, null);
	}

	@Override
	public ApiResult proc(MultipartFile file, Long operatorId) {
		String[] headers= {"工号", "所属事业部", "所属师资单元", "教师姓名" };
		POIUtil resovler = new POIUtil(file, headers);

		// 1.校验头部信息
		if (!resovler.validateHeader()) {
			return ApiResultUtils.ERROR(1003003, "头部异常",null);
		}

		// 2.校验导入数据
		List<List<Object>> bodyDatas = resovler.getBodyData();

		if (CollectionUtils.isEmpty(bodyDatas) || bodyDatas.size() > maxRowNum) {
			return ApiResultUtils.ERROR(1003003, "数据不存在或者超出4000限制",null);
		}
		//todo
		List<StudentInfo> list = new ArrayList<>();
		studentInfoMapper.insertAll(list);

		return ApiResultUtils.SUCCESS(null, null);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ApiResult changeStudentClass(StudentClassDTO req) {
		Long operateId = LoginUtils.getCurrentUser().getId();
		Long schoolId =  LoginUtils.getCurrentUser().getSchoolId();
		Long[] studentIds = req.getStudentsId();
		Long fromClassId = req.getFromClassId();
		Long toClassId = req.getToClassId();
		if(null==fromClassId){
			return ApiResultUtils.ERROR(1003003, "没有需要转出的班级",null);
		}
		if(null==toClassId){
			return ApiResultUtils.ERROR(1003003, "没有需要转入的班级",null);
		}
		if(null==studentIds&&studentIds.length==0){
			return ApiResultUtils.ERROR(1003003, "没有需要转入的学生",null);
		}
		if(fromClassId.longValue()==toClassId.longValue()){
			return ApiResultUtils.ERROR(1003003, "转入班级和转出班级相同",null);
		}
		List<StudentInfo> studentInfos = new ArrayList<>();
		List<ChangeClassInfo>  changeClassInfoList = new ArrayList<>();
		for (int i = 0; i < studentIds.length; i++) {
			StudentInfo info = new StudentInfo();
			ChangeClassInfo changeClassInfo = new ChangeClassInfo();
			info.setId(studentIds[i]);
			info.setClassId(toClassId);
			info.setUpdateBy(operateId);
			studentInfos.add(info);

			changeClassInfo.setRemark(req.getRemark());
			changeClassInfo.setFromClass(req.getFromClassId());
			changeClassInfo.setToClass(req.getToClassId());
			changeClassInfo.setCreationBy(operateId);
			changeClassInfo.setUpdateBy(operateId);
			changeClassInfo.setSchoolId(schoolId);
			changeClassInfo.setStudentId(studentIds[i]);
			changeClassInfoList.add(changeClassInfo);
		}
		int i =studentInfoMapper.updateClassBatch(studentInfos);
		if(i<=0){
			return ApiResultUtils.ERROR(1003003, "调班失败",null);
		}

	changeClassInfoService.insertInfo(changeClassInfoList);

		return ApiResultUtils.SUCCESS();
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updatePhotos(Map<String, String> successFiles) {
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		StudentInfoExample example = new StudentInfoExample();
		StudentInfoExample.Criteria cri = example.createCriteria();
		cri.andSchoolIdEqualTo(schoolId);
		StudentInfo studentInfo;
		for(String key : successFiles.keySet()){
			studentInfo = new StudentInfo();
			studentInfo.setPic(successFiles.get(key));
			cri.andStudentNumberEqualTo(key);
			studentInfoMapper.updateByExampleSelective(studentInfo, example);
		}

	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updatePhoto(StudentInfo req) {
		req.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		studentInfoMapper.updateByPrimaryKeySelective(req);

	}


}
