package com.example.clubmatch.repository;

import com.example.clubmatch.entity.Member;
import com.example.clubmatch.entity.PersonalSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PersonalScheduleRepository extends JpaRepository<PersonalSchedule, Long> {

    List<PersonalSchedule> findByMember(Member member);
}
