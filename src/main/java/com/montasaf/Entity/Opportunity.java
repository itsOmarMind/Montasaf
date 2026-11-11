package com.montasaf.Entity;

import com.montasaf.Enums.OpportunityStatus;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "opportunities")
@Getter
@Setter
@NoArgsConstructor
@ToString
public class Opportunity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "opportunity_id")
	private Integer opportunityId;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "department_id", nullable = false)
	@ToString.Exclude
	private Department department;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "created_by", nullable = false)
	@ToString.Exclude
	private Admin createdBy;

	@Column(name = "title", nullable = false)
	private String title;

	@Column(name = "description", nullable = false, columnDefinition = "TEXT")
	private String description;

	@Column(name = "requirements", columnDefinition = "TEXT")
	private String requirements;

	@Column(name = "location", nullable = false)
	private String location;

	@Column(name = "duration_weeks", nullable = false)
	private Integer durationWeeks;

	@Column(name = "start_date", nullable = false)
	private LocalDate startDate;

	@Column(name = "application_deadline", nullable = false)
	private LocalDate applicationDeadline;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false)
	private OpportunityStatus status = OpportunityStatus.DRAFT;

	@Column(name = "created_at", nullable = false, updatable = false)
	@Setter(AccessLevel.NONE)
	private LocalDateTime createdAt;

	@PrePersist
	protected void onCreate() {
		createdAt = LocalDateTime.now();
	}

}
