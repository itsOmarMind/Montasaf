package com.montasaf.Entity;

import com.montasaf.Enums.ApplicationStatus;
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
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "applications", uniqueConstraints = @UniqueConstraint(
		name = "uk_applications_student_opportunity_major", columnNames = {"student_id", "opportunity_major_id"}))
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Application {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "application_id")
	private Integer applicationId;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "student_id", nullable = false)
	@ToString.Exclude
	private Student student;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "opportunity_major_id", nullable = false)
	@ToString.Exclude
	private OpportunityMajor opportunityMajor;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false)
	private ApplicationStatus status = ApplicationStatus.PENDING;

	@Column(name = "applied_at", nullable = false, updatable = false)
	@Setter(AccessLevel.NONE)
	private LocalDateTime appliedAt;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "reviewed_by")
	@ToString.Exclude
	private Admin reviewedBy;

	@Column(name = "reviewed_at")
	private LocalDateTime reviewedAt;

	@Column(name = "admin_notes", columnDefinition = "TEXT")
	private String adminNotes;

	@PrePersist
	protected void onCreate() {
		appliedAt = LocalDateTime.now();
	}

}
