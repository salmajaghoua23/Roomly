package edu.campus.booking.room;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DemoUserRepository extends JpaRepository<DemoUser, Long> {

	List<DemoUser> findAllByOrderByIdAsc();
}
