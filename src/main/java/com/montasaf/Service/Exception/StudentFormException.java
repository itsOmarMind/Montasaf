package com.montasaf.Service;

import lombok.Getter;
@Getter
public class StudentFormException extends RuntimeException {

	private final String field;

	public StudentFormException(String field, String message) {
		super(message);
		this.field = field;
	}

}
