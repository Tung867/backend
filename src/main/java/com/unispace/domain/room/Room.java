package com.unispace.domain.room;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/** 예약 가능한 공간 */
@Entity
@Table(name = "rooms")
@Getter @Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    /** 위치 (예: IT 2호관 독서실) */
    @Column(length = 150)
    private String location;

    private Integer capacity;

    @Column(length = 500)
    private String description;

    /** 예약 가능 여부 (Admin 이 비활성화 가능) */
    @Column(nullable = false)
    private boolean active;

    /** 프론트엔드 건물 ID (engineering, library, student-union, liberal-arts, science) */
    @Column(length = 50)
    private String building;

    /** 공간 유형 (회의실 / 개인 좌석) */
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private SpaceType spaceType;

    /** 편의 시설 (프론트엔드는 문자열로 사용: "모니터, 빔 프로젝터") */
    @Column(length = 300)
    private String facilitiesText;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "room_facilities",
        joinColumns = @JoinColumn(name = "room_id"),
        inverseJoinColumns = @JoinColumn(name = "facility_id")
    )
    @Builder.Default
    private Set<Facility> facilities = new HashSet<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
