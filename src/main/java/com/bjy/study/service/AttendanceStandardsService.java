package com.bjy.study.service;

import com.bjy.study.model.AttendanceStandards;

public interface AttendanceStandardsService {

	void add(AttendanceStandards req);

	void update(AttendanceStandards req);

	AttendanceStandards detail(AttendanceStandards req);

}
