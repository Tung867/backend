package com.unispace.config;

import com.unispace.domain.room.Room;
import com.unispace.domain.room.RoomRepository;
import com.unispace.domain.room.SpaceType;
import com.unispace.domain.user.Role;
import com.unispace.domain.user.User;
import com.unispace.domain.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** 최초 실행 시 관리자 계정과 데모용 공간을 생성 (없을 때만). 로그인은 이메일 기준. */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final PasswordEncoder passwordEncoder;

    private final String adminEmail;
    private final String adminPassword;
    private final String adminName;

    public DataInitializer(UserRepository userRepository,
                           RoomRepository roomRepository,
                           PasswordEncoder passwordEncoder,
                           @Value("${unispace.admin.email:admin@unispace.local}") String adminEmail,
                           @Value("${unispace.admin.password:admin1234}") String adminPassword,
                           @Value("${unispace.admin.name:관리자}") String adminName) {
        this.userRepository = userRepository;
        this.roomRepository = roomRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.adminName = adminName;
    }

    @Override
    public void run(String... args) {
        if (userRepository.findByEmail(adminEmail).isEmpty()) {
            userRepository.save(User.builder()
                    .username(adminEmail)   // username = email 로 통일
                    .email(adminEmail)
                    .password(passwordEncoder.encode(adminPassword))
                    .name(adminName)
                    .affiliation("System")
                    .role(Role.ADMIN)
                    .build());
            log.info("[Init] 관리자 계정 생성: {} / {}", adminEmail, adminPassword);
        }

        if (roomRepository.count() == 0) {
            save("IT 2호관 독서실", "오도 IT 2호관 3층", 1, "개인 학습용 독서실 좌석",
                    "engineering", SpaceType.INDIVIDUAL_SEAT, "모니터");
            save("공학관 세미나실", "공학관 401호", 8, "팀 프로젝트·세미나용 회의실",
                    "engineering", SpaceType.MEETING_ROOM, "빔 프로젝터, 화이트보드");
            save("도서관 개인 열람석 A", "중앙도서관 3층", 1, "조용한 집중 학습 좌석",
                    "library", SpaceType.INDIVIDUAL_SEAT, "스탠드 조명");
            save("도서관 그룹 스터디룸", "중앙도서관 5층", 6, "그룹 스터디 전용 룸",
                    "library", SpaceType.MEETING_ROOM, "모니터, 화이트보드");
            save("학생회관 동아리 회의실", "학생회관 2층", 10, "동아리·소모임 회의 공간",
                    "student-union", SpaceType.MEETING_ROOM, "빔 프로젝터");
            log.info("[Init] 데모용 공간 생성 완료");
        }
    }

    private void save(String name, String location, int capacity, String desc,
                      String building, SpaceType type, String facilities) {
        roomRepository.save(Room.builder()
                .name(name).location(location).capacity(capacity).description(desc)
                .building(building).spaceType(type).facilitiesText(facilities)
                .active(true)
                .build());
    }
}
