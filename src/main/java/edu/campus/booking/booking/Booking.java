package edu.campus.booking.booking;

import java.time.LocalDate;
import java.time.LocalTime;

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

import edu.campus.booking.room.DemoUser;
import edu.campus.booking.room.Room;

@Entity
@Table(name = "bookings", uniqueConstraints = {
		@UniqueConstraint(name = "uk_booking_room_slot", columnNames = {"room_id", "date", "start_time"}),
		@UniqueConstraint(name = "uk_booking_user_slot", columnNames = {"user_id", "date", "start_time"})
})
public class Booking {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "room_id", nullable = false)
	private Room room;

	@ManyToOne(fetch = FetchType.EAGER, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private DemoUser user;

	@Column(name = "date", nullable = false)
	private LocalDate date;

	@Column(name = "start_time", nullable = false)
	private LocalTime startTime;

	@Column(length = 100)
	private String purpose;

	protected Booking() {
	}

	public Booking(Room room, DemoUser user, LocalDate date, LocalTime startTime, String purpose) {
		this.room = room;
		this.user = user;
		this.date = date;
		this.startTime = startTime;
		this.purpose = purpose;
	}

	public Long getId() {
		return id;
	}

	public Room getRoom() {
		return room;
	}

	public DemoUser getUser() {
		return user;
	}

	public LocalDate getDate() {
		return date;
	}

	public LocalTime getStartTime() {
		return startTime;
	}

	public String getPurpose() {
		return purpose;
	}
}
