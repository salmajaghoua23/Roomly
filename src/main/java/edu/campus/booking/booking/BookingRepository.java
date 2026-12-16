package edu.campus.booking.booking;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {

	List<Booking> findByDate(LocalDate date);

	boolean existsByRoomIdAndDateAndStartTime(Long roomId, LocalDate date, LocalTime startTime);

	boolean existsByUserIdAndDateAndStartTime(Long userId, LocalDate date, LocalTime startTime);
}
