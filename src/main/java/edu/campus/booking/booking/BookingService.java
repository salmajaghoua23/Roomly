package edu.campus.booking.booking;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import edu.campus.booking.room.DemoUser;
import edu.campus.booking.room.DemoUserRepository;
import edu.campus.booking.room.Room;
import edu.campus.booking.room.RoomRepository;

@Service
public class BookingService {

	private final RoomRepository roomRepository;
	private final DemoUserRepository demoUserRepository;
	private final BookingRepository bookingRepository;
	private final Clock clock;

	public BookingService(RoomRepository roomRepository, DemoUserRepository demoUserRepository,
			BookingRepository bookingRepository, Clock clock) {
		this.roomRepository = roomRepository;
		this.demoUserRepository = demoUserRepository;
		this.bookingRepository = bookingRepository;
		this.clock = clock;
	}

	public List<Room> getRooms() {
		return roomRepository.findAllByOrderByIdAsc();
	}

	public List<DemoUser> getDemoUsers() {
		return demoUserRepository.findAllByOrderByIdAsc();
	}

	public DayView getDayView(LocalDate requestedDate) {
		LocalDate date = requestedDate != null ? requestedDate : defaultDate();
		List<Booking> bookings = bookingRepository.findByDate(date);
		Map<String, Booking> bookingsByRoomAndSlot = bookings.stream()
				.collect(Collectors.toMap(
						booking -> booking.getRoom().getId() + ":" + booking.getStartTime(),
						booking -> booking));

		List<RoomAvailability> rooms = getRooms().stream()
				.map(room -> new RoomAvailability(room, Slot.ALL.stream()
						.map(slot -> toSlotAvailability(room, slot, date, bookingsByRoomAndSlot))
						.toList()))
				.toList();

		return new DayView(date, defaultSlot(), rooms);
	}

	private SlotAvailability toSlotAvailability(Room room, Slot slot, LocalDate date,
			Map<String, Booking> bookingsByRoomAndSlot) {
		Booking booking = bookingsByRoomAndSlot.get(room.getId() + ":" + slot.start());
		if (booking == null) {
			return new SlotAvailability(slot, "Free", null, null);
		}
		return new SlotAvailability(slot, "Booked", booking.getUser().getName(), booking.getPurpose());
	}

	public LocalDate defaultDate() {
		LocalDate today = LocalDate.now(clock);
		return LocalTime.now(clock).isBefore(LocalTime.of(20, 0)) ? today : today.plusDays(1);
	}

	public LocalTime defaultSlot() {
		LocalTime now = LocalTime.now(clock);
		if (now.isBefore(LocalTime.of(8, 0))) {
			return LocalTime.of(8, 0);
		}
		if (!now.isBefore(LocalTime.of(20, 0))) {
			return LocalTime.of(8, 0);
		}
		return Slot.ALL.stream()
				.map(Slot::start)
				.filter(start -> !start.isBefore(now))
				.findFirst()
				.orElse(LocalTime.of(8, 0));
	}

	public record RoomAvailability(Room room, List<SlotAvailability> slots) {
	}

	public record SlotAvailability(Slot slot, String state, String userName, String purpose) {
	}

	public record DayView(LocalDate date, LocalTime selectedSlot, List<RoomAvailability> rooms) {
	}
}
