package com.montasaf.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "opportunity_majors", uniqueConstraints = @UniqueConstraint(
		name = "uk_opportunity_majors_opportunity_major", columnNames = {"opportunity_id", "major_id"}))
@Getter
@Setter
@NoArgsConstructor
@ToString
public class OpportunityMajor {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "opportunity_major_id")
	private Integer opportunityMajorId;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "opportunity_id", nullable = false)
	@ToString.Exclude
	private Opportunity opportunity;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "major_id", nullable = false)
	@ToString.Exclude
	private Major major;

	@Column(name = "seats_count", nullable = false)
	private Integer seatsCount;

}
