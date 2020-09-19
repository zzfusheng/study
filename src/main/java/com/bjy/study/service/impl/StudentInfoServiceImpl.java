package com.bjy.study.service.impl;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.bjy.study.dao.*;
import com.bjy.study.dto.rsp.*;
import com.bjy.study.model.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import com.bjy.study.common.ApiResult;
import com.bjy.study.common.POIUtil;
import com.bjy.study.dto.req.ChangeStudentDto;
import com.bjy.study.dto.req.StudentClassDTO;
import com.bjy.study.dto.req.StudentInfoDto;
import com.bjy.study.dto.req.StudentInfoListQueryReq;
import com.bjy.study.service.ChangeClassInfoService;
import com.bjy.study.service.StudentInfoService;
import com.bjy.study.util.ApiResultUtils;
import com.bjy.study.util.LoginUtils;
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

	@Autowired
	SchoolDao schoolDao;

	

	private static final int maxRowNum = 4000;
    

    
    /**
	 * 添加{学生信息}数据
	 * @param req
	 * {学生信息}对象
	 * @return 结果
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public ApiResult add(StudentInfoDto req, Long operatorId) {
        log.info("addStudentInfo with req={},operatorId={}", req, operatorId);
        Preconditions.checkArgument(null != req, "请求参数不能为空");
		StudentInfo studentInfo = new StudentInfo();
        BeanUtils.copyProperties(req, studentInfo);
        studentInfo.setCreationBy(operatorId);
        studentInfo.setUpdateBy(operatorId);

      int j =   studentInfoMapper.selectByNumber(studentInfo.getStudentNumber(),studentInfo.getSchoolId());
      if(j!=0){
		 return  ApiResultUtils.ERROR(1003003, "内部学号已存在",null);
	  }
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
        return ApiResultUtils.SUCCESS();
	}

	/**
	 * 更新{学生信息}数据
	 * @param req {学生信息}对象
	 * @return 结果
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public ApiResult mod(StudentInfoDto req, Long operatorId) {
		Preconditions.checkArgument(req != null, "req is null");
		StudentInfo studentInfo = new StudentInfo();
        BeanUtils.copyProperties(req, studentInfo);
		studentInfo.setUpdateBy(operatorId);
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		if(StringUtils.isNotBlank(req.getStudentNumber())){

			StudentInfoExample example = new StudentInfoExample();
			StudentInfoExample.Criteria criteria = example.createCriteria();
			criteria.andIsDeleteEqualTo(0);
			criteria.andIdNotEqualTo(req.getId());
			criteria.andSchoolIdEqualTo(schoolId);
			criteria.andStudentNumberEqualTo(req.getStudentNumber());
			List<StudentInfo> infoList = studentInfoMapper.selectByExample(example);
			if(!CollectionUtils.isEmpty(infoList)){
			return  ApiResultUtils.ERROR(1003003, "内部学号已存在",null);
			}
		}
		int i =studentInfoMapper.updateByPrimaryKeySelective(studentInfo);
		if(!CollectionUtils.isEmpty(req.getParents())){
			ParentExample parentExample = new ParentExample();
			ParentExample.Criteria criteria = parentExample.createCriteria();
			criteria.andStudentIdEqualTo(req.getId());
			Parent parent =new Parent();
			parent.setIsDelete(1);
			parent.setUpdateBy(operatorId);
			parentMapper.updateByExampleSelective(parent,parentExample);
			for(Parent parent1:req.getParents()){
				parent1.setStudentId(req.getId());
				parent1.setUpdateBy(operatorId);
				parent1.setCreationBy(operatorId);
			}
				parentMapper.insertAll(req.getParents());
		}
        return ApiResultUtils.SUCCESS();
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
				parentMapper.updateByPrimaryKeySelective(parent1);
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
		Long[] citys = new Long[3];
		citys[0]=info.getProvinceId();
		citys[1]=info.getCityId();
		citys[2]=info.getCountyId();
		infoDto.setCitys(citys);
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
		if(CollectionUtils.isEmpty(req.getClassList())){
			return ApiResultUtils.ERROR(1003003, "无权限查看",null);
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

	private boolean validateNumber(String str) {

		if(StringUtils.isBlank(str)) {

			return false;

		}

		// 说明一下的是该正则只能识别4位小数；如果不限制小数位数的话，写成[+-]?[0-9]+(\\.[0-9]+)?就可以了

		// Pattern pattern = Pattern.compile("^\\d+$|-\\d+$"); //整数
	//	Pattern pattern = 	Pattern.compile("\\d+\\.\\d+$|-\\d+\\.\\d+$"); //小数
		// 说明一下的是该正则只能识别4位小数；如果不限制小数位数的话，写成[+-]?[0-9]+(\\.[0-9]+)?就可以了
		// String reg = "^[0-9]+(.[0-9]+)?$";
		// return  str.matches("[+-]?[0-9]+(\\.[0-9]{1,4})?");
		String regx = "[+-]*\\d+\\.?\\d*[Ee]*[+-]*\\d+";
		Pattern pattern = Pattern.compile(regx);
		boolean isNumber = pattern.matcher(str).matches();
		if (isNumber) {
			return isNumber;
		}
		regx = "^[-\\+]?[.\\d]*$";
		pattern = Pattern.compile(regx);
		return pattern.matcher(str).matches();


		//return pattern.matcher(str).matches();
		//return str.matches(reg);

	}

	private String setString(String one){
        BigDecimal db = new BigDecimal( one );
        String i=db.stripTrailingZeros().toPlainString();
        return i;
    }

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ApiResult procParent(MultipartFile file, Long operatorId) {
		String[] headers= {"学生姓名","年级","班级","父亲姓名","父亲联系方式","母亲姓名",
				"母亲联系方式"};
		POIUtil resovler = new POIUtil(file, headers);
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		if (null==schoolId) {
			return ApiResultUtils.ERROR(1003003, "用户学校不存在",null);
		}

		// 1.校验头部信息
		if (!resovler.validateHeader()) {
			return ApiResultUtils.ERROR(1003003, "导入文件头部与模版头部不同",null);
		}

		// 2.校验导入数据
		List<List<Object>> bodyDatas = resovler.getBodyData();

		if (CollectionUtils.isEmpty(bodyDatas) || bodyDatas.size() > maxRowNum) {
			return ApiResultUtils.ERROR(1003003, "数据不存在或者超出4000限制",null);
		}
		List<Parent> sucessList = new ArrayList<>();
		List<Object> failList = new ArrayList<>();
		for (List<Object> objects : bodyDatas) {
			if(StringUtils.isBlank(objects.get(0).toString())){
				objects.add("学生姓名为空");
				failList.add(objects);
				continue;
			}
			if(StringUtils.isBlank(objects.get(1).toString())){
				objects.add("年级为空");
				failList.add(objects);
				continue;
			}
			if(StringUtils.isBlank(objects.get(2).toString())){
				objects.add("班级为空");
				failList.add(objects);
				continue;
			}
			String name = objects.get(0).toString();
			String gradeName = objects.get(1).toString();
			String className = objects.get(2).toString();
			GradeExample gradeExample = new GradeExample();

			GradeExample.Criteria criteria1 = gradeExample.createCriteria();
			criteria1.andGradeNameEqualTo(gradeName);
			criteria1.andSchoolIdEqualTo(schoolId);
			List<Grade> gradeList = gradeMapper.selectByExample(gradeExample);

			if(CollectionUtils.isEmpty(gradeList)){
				objects.add("该年级不存在");
				failList.add(objects);
				continue;
			}

			ClassesExample classesExample = new ClassesExample();

			ClassesExample.Criteria criteria = classesExample.createCriteria();
			criteria.andClassNameEqualTo(className);
			criteria.andSchoolIdEqualTo(schoolId);
			criteria.andIsGraduEqualTo(0);
			criteria.andGradeIdEqualTo(gradeList.get(0).getId());
			List<Classes> classesList=classesMapper.selectByExample(classesExample);
			if(CollectionUtils.isEmpty(classesList)){
				objects.add("该班级不存在");
				failList.add(objects);
				continue;
			}

			StudentInfoExample infoExample = new StudentInfoExample();
			StudentInfoExample.Criteria criteria2 = infoExample.createCriteria();
			criteria2.andSchoolIdEqualTo(schoolId);
			criteria2.andIsFinishEqualTo(0);
			criteria2.andIsDeleteEqualTo(0);
			criteria2.andGradeIdEqualTo(gradeList.get(0).getId());
			criteria2.andClassIdEqualTo(classesList.get(0).getId());
			criteria2.andNameEqualTo(name);
			List<StudentInfo> infoList = studentInfoMapper.selectByExample(infoExample);
			if(CollectionUtils.isEmpty(infoList)){
				objects.add("该学生不存在");
				failList.add(objects);
				continue;
			}
			ParentExample parentExample = new ParentExample();
			ParentExample.Criteria criteria3 = parentExample.createCriteria();
			criteria3.andStudentIdEqualTo(infoList.get(0).getId());

			Parent parent = new Parent();
			parent.setIsDelete(1);
			parentMapper.updateByExampleSelective(parent,parentExample);


			Parent parent1 = new Parent();
			parent1.setCreationBy(operatorId);
			parent1.setStudentId(infoList.get(0).getId());
			parent1.setReleation("父亲");
			parent1.setName(objects.get(3).toString());
			if(StringUtils.isNotBlank(objects.get(4).toString())){
				String i = objects.get(4).toString();
				if(i.contains("E")){

					BigDecimal bd = new BigDecimal(i);
					String str =  bd.toPlainString();

					parent1.setTel(str);

				}else {
					parent1.setTel(i);
				}

			}else{
				parent1.setTel(objects.get(4).toString());
			}


			Parent parent2 = new Parent();
			parent2.setCreationBy(operatorId);
			parent2.setStudentId(infoList.get(0).getId());
			parent2.setReleation("母亲");
			parent2.setName(objects.get(5).toString());
			if(StringUtils.isNotBlank(objects.get(6).toString())){
				String i = objects.get(6).toString();
				if(i.contains("E")){

					BigDecimal bd = new BigDecimal(i);
					String str =  bd.toPlainString();

					parent2.setTel(str);

				}else {
					parent2.setTel(i);
				}

			}else{
				parent2.setTel(objects.get(6).toString());
			}




			sucessList.add(parent1);
			sucessList.add(parent2);
		}
		if(!CollectionUtils.isEmpty(sucessList)){
			parentMapper.insertAll(sucessList);
		}

		ProcDto dto = new ProcDto();
		dto.setFailNumber(failList.size());
		dto.setFailList(failList);
		dto.setSuccessNumber(sucessList.size());

		return ApiResultUtils.SUCCESS(dto, null);
	}

	@Override
	public List<StudentInfoDto> queryExportList(StudentInfoListQueryReq req) {

		List<StudentInfoDto> infoDtos = new ArrayList<>();
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		req.setSchoolId(schoolId);
		List<StudentInfo> dataList = studentInfoMapper.queryStudentInfoList(req);
		if(!CollectionUtils.isEmpty(dataList)){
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

			Set<Long> proviceIds = dataList.stream().map(it->it.getProvinceId()).collect(Collectors.toSet());
			List<Long> proviceIdsList = new ArrayList<>(proviceIds);
			ProvinceExample provinceExample = new ProvinceExample();
			ProvinceExample.Criteria criteria1 = provinceExample.createCriteria();
			criteria1.andIdIn(proviceIdsList);
			List<Province> provinceList = provinceMapper.selectByExample(provinceExample);
			Map<Long,String> provinceMap = provinceList.stream().collect(Collectors.toMap(e->e.getId(),e->e.getName()));


			Set<Long> countyIds = dataList.stream().map(it->it.getCountyId()).collect(Collectors.toSet());
			List<Long> countyIdsList = new ArrayList<>(countyIds);
			CountyExample countyExample = new CountyExample();
			CountyExample.Criteria criteria2 = countyExample.createCriteria();
			criteria2.andIdIn(countyIdsList);
			List<County> countyList = countyMapper.selectByExample(countyExample);
			Map<Long,String> cpuntyMap = countyList.stream().collect(Collectors.toMap(e->e.getId(),e->e.getName()));

			Set<Long> cityIds = dataList.stream().map(it->it.getCityId()).collect(Collectors.toSet());
			List<Long> cityIdsList = new ArrayList<>(cityIds);
			CityExample cityExample = new CityExample();
			CityExample.Criteria criteria3 = cityExample.createCriteria();
			criteria3.andIdIn(cityIdsList);
			List<City> citylist = cityMapper.selectByExample(cityExample);
			Map<Long,String> cityMap = citylist.stream().collect(Collectors.toMap(e->e.getId(),e->e.getName()));


			SimpleDateFormat ft = new SimpleDateFormat("yyyy-MM-dd");
			for(StudentInfo resp:dataList){
				StudentInfoDto dto = new StudentInfoDto();
				dto.setId(resp.getId());
				dto.setName(resp.getName());
				dto.setSex(resp.getSex());
				dto.setStudentNo(resp.getStudentNo());
				dto.setStudentNumber(resp.getStudentNumber());
				dto.setEducationStationNo(resp.getEducationStationNo());
				if(null!=resp.getBirthday()){
                    dto.setBirthday(resp.getBirthday());
                    dto.setBirth(ft.format(resp.getBirthday()));
                }

				dto.setNation(resp.getNation());
				dto.setGradeName(gradeMap.get(resp.getGradeId()));
				dto.setClassName(classMap.get(resp.getClassId()));
				dto.setLastSchool(resp.getLastSchool());
				dto.setPolitics(resp.getPolitics());
				dto.setEducationWay(resp.getEducationWay());
				dto.setProvinceName(provinceMap.get(resp.getProvinceId()));
				dto.setCountyName(cpuntyMap.get(resp.getCountyId()));
				dto.setCityName(cityMap.get(resp.getCityId()));
				dto.setPostCode(resp.getPostCode());
				dto.setTelNumber(resp.getTelNumber());
				dto.setExamNumber(resp.getExamNumber());
				dto.setPinyin(resp.getPinyin());

				ParentExample parentExample = new ParentExample();
				ParentExample.Criteria criteria4 = parentExample.createCriteria();
				criteria4.andStudentIdEqualTo(resp.getId());
				criteria4.andIsDeleteEqualTo(0);
				List<Parent> parentList = parentMapper.selectByExample(parentExample);
				dto.setParents(parentList);
				infoDtos.add(dto);
			}
		}
		return infoDtos;
	}

	@Override
	public ApiResult queryStudentAnalyList(StudentInfoListQueryReq req, Long operateId) {
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		StudentInfoExample example = new StudentInfoExample();
		StudentInfoExample.Criteria criteria = example.createCriteria();
		criteria.andIsDeleteEqualTo(0);
		criteria.andIsFinishEqualTo(0);
		criteria.andSchoolIdEqualTo(schoolId);
		example.setOrderByClause("grade_id asc,class_id asc");
		List<StudentInfo> infoList = studentInfoMapper.selectByExample(example);
		if(CollectionUtils.isEmpty(infoList)){
			return  ApiResultUtils.SUCCESS();
		}
		Set<Long> classIds = infoList.stream().map(it->it.getClassId()).collect(Collectors.toSet());
		Set<Long> gradeIds = infoList.stream().map(it->it.getGradeId()).collect(Collectors.toSet());
		List<Long> classIdList = new ArrayList<>(classIds);
		List<Long> gradeIdsList = new ArrayList<>(gradeIds);
		//班级信息
		ClassesExample classesExample = new ClassesExample();
		ClassesExample.Criteria criteria1 = classesExample.createCriteria();
		criteria1.andIdIn(classIdList);
		List<Classes> classes = classesMapper.selectByExample(classesExample);
		Map<Long,String> classMap =  classes.stream().collect(Collectors.toMap(e->e.getId(),e->e.getClassName()));
		//年级信息
		GradeExample gradeExample = new GradeExample();
		GradeExample.Criteria criteriaGrade = gradeExample.createCriteria();
		criteriaGrade.andIdIn(gradeIdsList);
		List<Grade> grades = gradeMapper.selectByExample(gradeExample);

		Map<Long,String> gradeMap =  grades.stream().collect(Collectors.toMap(e->e.getId(),e->e.getGradeName()));
		long manCount=0l;
		long womanCount=0l;
		long totalCount=0l;
		String schoolName="";
		String className="";
		String gradeName="";

		List<StudentAnalyDto> analyDtoList = new ArrayList<>();
		List<School> schools = schoolDao.qryById(infoList.get(0).getSchoolId());
		if(req.getAnalyType()==1){//学校
			manCount =	infoList.stream().filter(s->s.getSex().equals("男")).count();
			womanCount =	infoList.stream().filter(s->s.getSex().equals("女")).count();
			totalCount = infoList.size();

			if(!CollectionUtils.isEmpty(schools)){
				schoolName =schools.get(0).getName();
			}
			className = "全部班级";
			gradeName = "全部年级";

			StudentAnalyDto dto = new StudentAnalyDto();
			dto.setManCount(manCount);
			dto.setWomanCount(womanCount);
			dto.setTotalCount(totalCount);
			dto.setSchoolName(schoolName);
			dto.setClassName(className);
			dto.setGradeName(gradeName);
			analyDtoList.add(dto);
		}else if(req.getAnalyType()==2){ //年级

			Map<Long,List<StudentInfo>> gradeAnalyMap = infoList.stream().collect(Collectors.groupingBy(it->it.getGradeId()));
			for (Map.Entry<Long, List<StudentInfo>> m : gradeAnalyMap.entrySet()) {
				List<StudentInfo> infoList1 = m.getValue();
				manCount =	infoList1.stream().filter(s->s.getSex().equals("男")).count();
				womanCount =	infoList1.stream().filter(s->s.getSex().equals("女")).count();
				totalCount = infoList1.size();
				gradeName = gradeMap.get(m.getKey());
				className="全部班级";
				if(!CollectionUtils.isEmpty(schools)){
					schoolName =schools.get(0).getName();
				}
				StudentAnalyDto dto = new StudentAnalyDto();
				dto.setManCount(manCount);
				dto.setWomanCount(womanCount);
				dto.setTotalCount(totalCount);
				dto.setSchoolName(schoolName);
				dto.setClassName(className);
				dto.setGradeName(gradeName);
				analyDtoList.add(dto);
			}

		}else if(req.getAnalyType()==3){//班级
			Map<Long,List<StudentInfo>> classAnalyMap = infoList.stream().collect(Collectors.groupingBy(it->it.getClassId()));
			for (Map.Entry<Long, List<StudentInfo>> m : classAnalyMap.entrySet()) {
				List<StudentInfo> infoList2 = m.getValue();
				manCount =	infoList2.stream().filter(s->s.getSex().equals("男")).count();
				womanCount =	infoList2.stream().filter(s->s.getSex().equals("女")).count();
				totalCount = infoList2.size();
				gradeName = gradeMap.get(infoList2.get(0).getGradeId());
				className= classMap.get(m.getKey());
				if(!CollectionUtils.isEmpty(schools)){
					schoolName =schools.get(0).getName();
				}
				StudentAnalyDto dto = new StudentAnalyDto();
				dto.setManCount(manCount);
				dto.setWomanCount(womanCount);
				dto.setTotalCount(totalCount);
				dto.setSchoolName(schoolName);
				dto.setClassName(className);
				dto.setGradeName(gradeName);
				analyDtoList.add(dto);
			}
		}
		return ApiResultUtils.SUCCESS(analyDtoList,null);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ApiResult proc(MultipartFile file, Long operatorId,Integer procType) {
		String[] headers= {"姓名", "性别", "学籍号", "内部学号" ,"教育局序号","出生日期","民族","年级","班级","前学校","政治面貌","就读方式",
		"籍贯(省)","籍贯(市)","籍贯(县(区))","现住址","户口地址","邮政编码","联系方式","会考证号","学生拼音"};
		POIUtil resovler = new POIUtil(file, headers);
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		if (null==schoolId) {
			return ApiResultUtils.ERROR(1003003, "用户学校不存在",null);
		}

		// 1.校验头部信息
		if (!resovler.validateHeader()) {
			return ApiResultUtils.ERROR(1003003, "导入文件头部与模版头部不同",null);
		}

		// 2.校验导入数据
		List<List<Object>> bodyDatas = resovler.getBodyData();

		if (CollectionUtils.isEmpty(bodyDatas) || bodyDatas.size() > maxRowNum) {
			return ApiResultUtils.ERROR(1003003, "数据不存在或者超出4000限制",null);
		}
		List<StudentInfo> sucessList = new ArrayList<>();
		List<Object> failList = new ArrayList<>();
		if(1==procType) {//全量
			StudentInfoExample studentInfoExample = new StudentInfoExample();
			StudentInfoExample.Criteria criteria = studentInfoExample.createCriteria();
			criteria.andSchoolIdEqualTo(schoolId);
			criteria.andIsDeleteEqualTo(0);
			criteria.andIsFinishEqualTo(0);
			StudentInfo studentInfo = new StudentInfo();
			studentInfo.setIsDelete(1);
			studentInfo.setUpdateBy(operatorId);
			studentInfoMapper.updateByExampleSelective(studentInfo,studentInfoExample);
		}
		for (List<Object> objects : bodyDatas) {


			if(StringUtils.isBlank(objects.get(0).toString())||StringUtils.isBlank(objects.get(1).toString())
					||StringUtils.isBlank(objects.get(3).toString())||
					StringUtils.isBlank(objects.get(7).toString())||StringUtils.isBlank(objects.get(8).toString())||StringUtils.isBlank(objects.get(12).toString())||
					StringUtils.isBlank(objects.get(13).toString())||StringUtils.isBlank(objects.get(14).toString())||

					StringUtils.isBlank(objects.get(18).toString())){
				objects.add("必填字段为空");
				failList.add(objects);
				continue;

			}
			if(objects.get(0).toString().length()>10){
				objects.add("名字长度大于10");
				failList.add(objects);
				continue;

			}
			//处理数字有小数点
			String studentNumer=validateNumber(objects.get(3).toString())?setString(objects.get(3).toString()):objects.get(3).toString();
           String studentNo= validateNumber(objects.get(2).toString())?setString(objects.get(2).toString()):objects.get(2).toString();
          String educationNo=  validateNumber(objects.get(4).toString())?setString(objects.get(4).toString()):objects.get(4).toString();
          String postCode=  validateNumber(objects.get(17).toString())?setString(objects.get(17).toString()):objects.get(17).toString();
         String telNum=   validateNumber(objects.get(18).toString())?setString(objects.get(18).toString()):objects.get(18).toString();
          String examNumber=  validateNumber(objects.get(19).toString())?setString(objects.get(19).toString()):objects.get(19).toString();
          // String o=setString(studentNumer);
			int i =studentInfoMapper.selectByNumber(studentNumer,schoolId);
			if(i!=0){
				//增量
				if(0==procType){
					objects.add("该内部学号已被使用");
					failList.add(objects);
					continue;
				}else if(1==procType){//全量
					StudentInfoExample studentInfoExample = new StudentInfoExample();
					StudentInfoExample.Criteria criteria = studentInfoExample.createCriteria();
					criteria.andStudentNumberEqualTo(studentNumer);
					criteria.andSchoolIdEqualTo(schoolId);
					StudentInfo studentInfo = new StudentInfo();
					studentInfo.setIsDelete(1);
					studentInfo.setUpdateBy(operatorId);
					studentInfoMapper.updateByExampleSelective(studentInfo,studentInfoExample);
				}

			}
			GradeExample gradeExample = new GradeExample();

			GradeExample.Criteria criteria1 = gradeExample.createCriteria();
			criteria1.andGradeNameEqualTo(objects.get(7).toString());
			criteria1.andSchoolIdEqualTo(schoolId);
			List<Grade> gradeList = gradeMapper.selectByExample(gradeExample);

			if(CollectionUtils.isEmpty(gradeList)){
				objects.add("该年级不存在");
				failList.add(objects);
				continue;
			}

			ClassesExample classesExample = new ClassesExample();

			ClassesExample.Criteria criteria = classesExample.createCriteria();
			criteria.andClassNameEqualTo(objects.get(8).toString());
			criteria.andSchoolIdEqualTo(schoolId);
			criteria.andIsGraduEqualTo(0);
			criteria.andIsDelEqualTo(0);
			criteria.andGradeIdEqualTo(gradeList.get(0).getId());
			List<Classes> classesList=classesMapper.selectByExample(classesExample);
			if(CollectionUtils.isEmpty(classesList)){
				objects.add("该班级不存在");
				failList.add(objects);
				continue;
			}



			ProvinceExample provinceExample = new ProvinceExample();

			ProvinceExample.Criteria criteria2 = provinceExample.createCriteria();
			criteria2.andNameEqualTo(objects.get(12).toString());
			criteria2.andIsDeletedEqualTo(0);
			List<Province> provinceList =provinceMapper.selectByExample(provinceExample);

			if(CollectionUtils.isEmpty(provinceList)){
				objects.add("该省份不存在");
				failList.add(objects);
				continue;
			}
			CityExample cityExample = new CityExample();

			CityExample.Criteria criteria3 = cityExample.createCriteria();
			criteria3.andNameEqualTo(objects.get(13).toString());
			criteria3.andIsDeletedEqualTo(0);
			List<City> cityList =cityMapper.selectByExample(cityExample);

			if(CollectionUtils.isEmpty(cityList)){
				objects.add("该城市不存在");
				failList.add(objects);
				continue;
			}

			CountyExample countyExample = new CountyExample();

			CountyExample.Criteria criteria4 = countyExample.createCriteria();
			criteria4.andNameEqualTo(objects.get(14).toString());
			criteria4.andIsDeletedEqualTo(0);
			List<County> countyList =countyMapper.selectByExample(countyExample);

			if(CollectionUtils.isEmpty(countyList)){
				objects.add("该区不存在");
				failList.add(objects);
				continue;
			}

			StudentInfo studentInfo = new StudentInfo();
			studentInfo.setName(objects.get(0).toString());
			studentInfo.setSex(objects.get(1).toString());
//			if(StringUtils.isNotBlank(studentNo)){
//                studentInfo.setStudentNo(setString(studentNo));
//            }else {
//                studentInfo.setStudentNo("");
//            }
			studentInfo.setStudentNo(studentNo);
			studentInfo.setStudentNumber(studentNumer);
//			if(StringUtils.isNotBlank(educationNo)){
//                studentInfo.setEducationStationNo(setString(educationNo));
//            }else{
//                studentInfo.setEducationStationNo("");
//            }
			studentInfo.setEducationStationNo(educationNo);
			String date = objects.get(5).toString();
			if(StringUtils.isNotBlank(date)){
				if(!("/").equals(date.substring(4,5))||!("/").equals(date.substring(7,8))){
					objects.add("日期格式错误");
					failList.add(objects);
					continue;
				}else{
					//Date birth=DateUtil.getStrToDate("yyyy-MM-dd", date);
					Date birth=new Date(date);
					studentInfo.setBirthday(birth);
				}

			}

			studentInfo.setNation(objects.get(6).toString());
			studentInfo.setGradeId(gradeList.get(0).getId());
			studentInfo.setClassId(classesList.get(0).getId());
			studentInfo.setLastSchool(objects.get(9).toString());
			studentInfo.setPolitics(objects.get(10).toString());
			studentInfo.setEducationWay(objects.get(11).toString());
			studentInfo.setProvinceId(provinceList.get(0).getId());
			studentInfo.setCityId(cityList.get(0).getId());
			studentInfo.setCountyId(countyList.get(0).getId());
			studentInfo.setAddressNow(objects.get(15).toString());
			studentInfo.setHousehold(objects.get(16).toString());
//			if(StringUtils.isNotBlank(postCode)){
//                studentInfo.setPostCode(setString(postCode));
//            }else{
//                studentInfo.setPostCode("");
//            }
			studentInfo.setPostCode(postCode);

//			if(StringUtils.isNotBlank(telNum)){
//                studentInfo.setTelNumber(setString(telNum));
//            }else {
//                studentInfo.setTelNumber("");
//            }
//			if(StringUtils.isNotBlank(examNumber)){
//				studentInfo.setExamNumber(setString(examNumber));
//			}else{
//				studentInfo.setExamNumber("");
//			}
			studentInfo.setTelNumber(telNum);
			studentInfo.setExamNumber(examNumber);
			studentInfo.setPinyin(objects.get(20).toString());
			studentInfo.setSchoolId(schoolId);
			studentInfo.setCreationBy(operatorId);
			studentInfo.setUpdateBy(operatorId);


			sucessList.add(studentInfo);
		}
		if(!CollectionUtils.isEmpty(sucessList)){
			studentInfoMapper.insertAll(sucessList);
		}

		ProcDto dto = new ProcDto();
		dto.setFailNumber(failList.size());
		dto.setFailList(failList);
		dto.setSuccessNumber(sucessList.size());

		return ApiResultUtils.SUCCESS(dto, null);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ApiResult changeStudentClass(StudentClassDTO req) {
		Long operateId = LoginUtils.getCurrentUser().getId();
		Long schoolId =  LoginUtils.getCurrentUser().getSchoolId();
		List<ChangeStudentDto> studentDtoList = req.getChangeList();
		if(CollectionUtils.isEmpty(studentDtoList)){
			return ApiResultUtils.ERROR(1003003, "没有需要转入的学生",null);
		}
		List<ChangeClassInfo>  changeClassInfoList = new ArrayList<>();
		for(ChangeStudentDto dto:req.getChangeList()){
			Long studentId = dto.getStudentId();
			Long fromClassId = dto.getFromClassId();
			Long toClassId = req.getToClassId();
			Long toGradeId= req.getToGradeId();
			Long fromGradeId = dto.getFromGradeId();
			if(null==fromClassId){
				return ApiResultUtils.ERROR(1003003, "没有需要转出的班级",null);
			}
			if(null==toClassId){
				return ApiResultUtils.ERROR(1003003, "没有需要转入的班级",null);
			}
			if(null==toGradeId){
				return ApiResultUtils.ERROR(1003003, "没有需要转入的年级",null);
			}
			if(null==fromGradeId){
				return ApiResultUtils.ERROR(1003003, "没有需要转处的年级",null);
			}
			if(null==studentId){
				return ApiResultUtils.ERROR(1003003, "没有需要转入的学生",null);
			}
			if(fromClassId.longValue()==toClassId.longValue()){
				return ApiResultUtils.ERROR(1003003, "转入班级和转出班级相同",null);
			}
			StudentInfo info = new StudentInfo();
			ChangeClassInfo changeClassInfo = new ChangeClassInfo();
			info.setId(studentId);
			info.setClassId(toClassId);
			info.setGradeId(toGradeId);
			info.setUpdateBy(operateId);
			studentInfoMapper.updateByPrimaryKeySelective(info);

			changeClassInfo.setRemark(req.getRemark());
			changeClassInfo.setFromClass(dto.getFromClassId());
			changeClassInfo.setToClass(req.getToClassId());
			changeClassInfo.setToGrade(toGradeId);
			changeClassInfo.setFromGrade(fromGradeId);
			changeClassInfo.setCreationBy(operateId);
			changeClassInfo.setUpdateBy(operateId);
			changeClassInfo.setSchoolId(schoolId);
			changeClassInfo.setStudentId(studentId);
			changeClassInfoList.add(changeClassInfo);
		}



	changeClassInfoService.insertInfo(changeClassInfoList);

		return ApiResultUtils.SUCCESS();
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updatePhotos(Map<String, String> successFiles,Long classId,Long gradeId) {
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();

		StudentInfo studentInfo;
		for(String key : successFiles.keySet()){
			StudentInfoExample example = new StudentInfoExample();
			StudentInfoExample.Criteria cri = example.createCriteria();
			cri.andSchoolIdEqualTo(schoolId);
			studentInfo = new StudentInfo();
			System.out.println("key："+key);
			System.out.println("图片路径："+successFiles.get(key));
			studentInfo.setPic(successFiles.get(key));
			cri.andNameEqualTo(key);
			cri.andClassIdEqualTo(classId);
			cri.andGradeIdEqualTo(gradeId);
			studentInfoMapper.updateByExampleSelective(studentInfo, example);
		}

	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void updatePhoto(StudentInfo req) {
		req.setSchoolId(LoginUtils.getCurrentUser().getSchoolId());
		studentInfoMapper.updateByPrimaryKeySelective(req);

	}

    @Override
    public List<StudentInfo> queryStudentByName(StudentInfoListQueryReq req) {
        Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
	    StudentInfoExample example =new StudentInfoExample();
	    StudentInfoExample.Criteria criteria = example.createCriteria();
	    criteria.andNameEqualTo(req.getStudentQuery());
	    criteria.andClassIdEqualTo(req.getClassId());
	    criteria.andGradeIdEqualTo(req.getGradeId());
	    criteria.andIsDeleteEqualTo(0);
	    criteria.andSchoolIdEqualTo(schoolId);
	   List<StudentInfo> list =  studentInfoMapper.selectByExample(example);
        return list;
    }

	@Override
	public StudentInfo queryStudentById(Long studentId) {
		StudentInfoExample example =new StudentInfoExample();
		StudentInfoExample.Criteria criteria = example.createCriteria();
		criteria.andIdEqualTo(studentId);
		List<StudentInfo> list =  studentInfoMapper.selectByExample(example);
		if(CollectionUtils.isEmpty(list)){
			return  null;
		}
		return list.get(0);
	}

	@Override
	public List<StudentInfo> queryListByClassId(long classId) {
		StudentInfoExample example = new StudentInfoExample();
		StudentInfoExample.Criteria cri = example.createCriteria();
		cri.andClassIdEqualTo(classId);
		return studentInfoMapper.selectByExample(example);
	}

	@Override
	public ApiResult studentList(StudentInfoListQueryReq req, Long id) {
		List<StudentGradeResp> gradeRespList =new ArrayList<>();
		if(!CollectionUtils.isEmpty(req.getClassList())){

			StudentInfoExample example = new StudentInfoExample();
			StudentInfoExample.Criteria criteria = example.createCriteria();
			criteria.andClassIdIn(req.getClassList());
			criteria.andIsDeleteEqualTo(0);
			criteria.andIsFinishEqualTo(0);
			criteria.andSchoolIdEqualTo(LoginUtils.getCurrentUser().getSchoolId());
			example.setOrderByClause("grade_id ASC,class_id ASC");
			List<StudentInfo> infoList = studentInfoMapper.selectByExample(example);


			if(!CollectionUtils.isEmpty(infoList)){

				Map<Long,List<StudentInfo>>  gradeMap = infoList.stream().collect(Collectors.groupingBy(StudentInfo::getGradeId));
				for(Map.Entry<Long, List<StudentInfo>> entry : gradeMap.entrySet()){
					List<StudentClassResp> classRespList = new ArrayList<>();
					StudentGradeResp gradeResp = new StudentGradeResp();
					Long gradeId = entry.getKey();
					List<StudentInfo> infoList1 = entry.getValue();
					Grade grade = gradeMapper.selectByPrimaryKey(gradeId);
					if(null!=grade){
						gradeResp.setGradeId(gradeId);
						gradeResp.setGradeName(grade.getGradeName());
						TreeMap<Long,List<StudentInfo>>  classMap= infoList1.stream().collect(Collectors.groupingBy(StudentInfo::getClassId,TreeMap::new,Collectors.toList()));
						for(Map.Entry<Long, List<StudentInfo>> info : classMap.entrySet()){
							StudentClassResp classResp = new StudentClassResp();
							Long classId = info.getKey();
							List<StudentInfo> infoList2 = info.getValue();
							Classes classes = classesMapper.selectByPrimaryKey(classId);
							if(null!=classes){
								classResp.setClassId(classId);
								classResp.setClassName(classes.getClassName());
								classResp.setChildren(infoList2);
								classRespList.add(classResp);
							}
						}
						gradeResp.setChildren(classRespList);
						gradeRespList.add(gradeResp);
					}
				}
			}
		}
		return ApiResultUtils.SUCCESS(gradeRespList,null);
	}

	@Override
	public ApiResult listByIds(StudentInfoListQueryReq req, Long id) {
		Long schoolId = LoginUtils.getCurrentUser().getSchoolId();
		StudentInfoExample example = new StudentInfoExample();
		StudentInfoExample.Criteria cri = example.createCriteria();
		cri.andSchoolIdEqualTo(schoolId);
		cri.andIdIn(req.getIds());
		List<StudentInfo> students = studentInfoMapper.selectByExample(example);
		return ApiResultUtils.SUCCESS(students,null);
	}


}
