package com.montasaf.Entity;

import com.montasaf.Enums.UserRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "user_id")
	private Integer userId;

	@Column(name = "full_name", nullable = false)
	private String fullName;

	@Column(name = "email", nullable = false, unique = true)
	private String email;

	@Column(name = "password_hash", nullable = false)
	@ToString.Exclude
	private String passwordHash;

	@Enumerated(EnumType.STRING)
	@Column(name = "role", nullable = false)
	private UserRole role = UserRole.USER;

	// Required for DEPARTMENT_ADMIN. Empty for USER and SUPER_ADMIN.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "department_id")
	@ToString.Exclude
	private Department department;

	// Student details, filled in at registration. Empty for accounts created before they were required.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "university_id")
	@ToString.Exclude
	private University university;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "major_id")
	@ToString.Exclude
	private Major major;

	@Column(name = "university_student_number")
	private String universityStudentNumber;

	@Column(name = "national_id", unique = true)
	private String nationalId;

	@Column(name = "phone")
	private String phone;

	@Column(name = "gpa", precision = 3, scale = 2)
	private BigDecimal gpa;

	@Column(name = "created_at", nullable = false, updatable = false)
	@Setter(AccessLevel.NONE)
	private LocalDateTime createdAt;

	@PrePersist
	protected void onCreate() {
		createdAt = LocalDateTime.now();
	}

}
