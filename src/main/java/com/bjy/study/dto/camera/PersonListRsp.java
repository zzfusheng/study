package com.bjy.study.dto.camera;

import java.util.List;

import lombok.Data;

@Data
public class PersonListRsp {

	private int pageNo;
	
	private int pageSize;
	
	private int pageCount;
	
	private int totalCount;
	
	private List<Person> list;
	
	public class Person{
		private String personId;
		
		private String personName;
		
		private String picUrl;

		public String getPersonId() {
			return personId;
		}

		public void setPersonId(String personId) {
			this.personId = personId;
		}

		public String getPersonName() {
			return personName;
		}

		public void setPersonName(String personName) {
			this.personName = personName;
		}

		public String getPicUrl() {
			return picUrl;
		}

		public void setPicUrl(String picUrl) {
			this.picUrl = picUrl;
		}
		
		
		
	}
}
