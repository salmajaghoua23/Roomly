package edu.campus.booking.booking;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import edu.campus.booking.room.DemoUser;
import edu.campus.booking.room.DemoUserRepository;
import edu.campus.booking.room.Room;
import edu.campus.booking.room.RoomRepository;
import edu.campus.booking.room.Role;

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

	@Transactional
	public Booking createBooking(Long userId, Long roomId, LocalDate date, LocalTime startTime, String purpose) {
		if (userId == null || roomId == null) {
			throw new BookingRefusedException("Select a User and Room.");
		}
		DemoUser user = demoUserRepository.findById(userId)
				.orElseThrow(() -> new BookingRefusedException("Unknown User."));
		Room room = roomRepository.findById(roomId)
				.orElseThrow(() -> new BookingRefusedException("Room not found."));
		if (room.isStaffOnly() && user.getRole() != Role.STAFF) {
			throw new BookingRefusedException("Staff only.");
		}
		if (date == null || startTime == null) {
			throw new BookingRefusedException("Select a date and Slot.");
		}
		Slot slot = Slot.ALL.stream()
				.filter(candidate -> candidate.start().equals(startTime))
				.findFirst()
				.orElseThrow(() -> new BookingRefusedException("Invalid Slot."));

		LocalDate today = LocalDate.now(clock);
		if (date.isBefore(today) || date.isAfter(today.plusDays(30))) {
			throw new BookingRefusedException("Date is outside the Booking horizon.");
		}
		if (date.equals(today) && !slot.start().isAfter(LocalTime.now(clock))) {
			throw new BookingRefusedException("Slot already started.");
		}
		if (purpose != null && purpose.length() > 100) {
			throw new BookingRefusedException("Purpose must be 100 characters or fewer.");
		}
		String cleanedPurpose = purpose == null || purpose.isBlank() ? null : purpose.trim();
		if (bookingRepository.existsByRoomIdAndDateAndStartTime(roomId, date, slot.start())) {
			throw new BookingRefusedException(BookingRefusedException.DOUBLE_BOOKING_MESSAGE);
		}
		if (bookingRepository.existsByUserIdAndDateAndStartTime(userId, date, slot.start())) {
			throw new BookingRefusedException(BookingRefusedException.DOUBLE_BOOKING_MESSAGE);
		}
		try {
			return bookingRepository.saveAndFlush(new Booking(room, user, date, slot.start(), cleanedPurpose));
		} catch (DataIntegrityViolationException exception) {
			if (isBookingUniqueConstraint(exception)) {
				throw new BookingRefusedException(BookingRefusedException.DOUBLE_BOOKING_MESSAGE, exception);
			}
			throw exception;
		}
	}

	@Transactional
	public List<Booking> createMultiSlotBooking(Long userId, Long roomId, LocalDate date, LocalTime startTime,
			int durationHours, String purpose) {
		if (durationHours < 1 || durationHours > 4) {
			throw new BookingRefusedException("Duration must be 1 to 4 hours.");
		}
		int startIndex = -1;
		for (int index = 0; index < Slot.ALL.size(); index++) {
			if (Slot.ALL.get(index).start().equals(startTime)) {
				startIndex = index;
				break;
			}
		}
		if (startIndex < 0) {
			throw new BookingRefusedException("Invalid Slot.");
		}
		if (startIndex + durationHours > Slot.ALL.size()) {
			throw new BookingRefusedException("Multi-slot booking must not cross 20:00.");
		}
		List<Booking> bookings = new ArrayList<>();
		for (int offset = 0; offset < durationHours; offset++) {
			bookings.add(createBooking(userId, roomId, date, Slot.ALL.get(startIndex + offset).start(), purpose));
		}
		return bookings;
	}

	private boolean isBookingUniqueConstraint(DataIntegrityViolationException exception) {
		Throwable cause = exception;
		while (cause != null) {
			if (cause instanceof org.hibernate.exception.ConstraintViolationException violation) {
				String constraintName = violation.getConstraintName();
				if (constraintName == null) {
					return false;
				}
				String normalizedName = constraintName.toUpperCase(Locale.ROOT);
				return normalizedName.contains("UK_BOOKING_ROOM_SLOT")
						|| normalizedName.contains("UK_BOOKING_USER_SLOT");
			}
			cause = cause.getCause();
		}
		return false;
	}

	@Transactional
	public void cancelBooking(Long bookingId, Long userId) {
		DemoUser user = demoUserRepository.findById(userId)
				.orElseThrow(() -> new BookingRefusedException("Unknown User."));
		Booking booking = bookingRepository.findById(bookingId)
				.orElseThrow(() -> new BookingRefusedException("Booking not found."));
		if (!booking.getUser().getId().equals(user.getId())) {
			throw new BookingRefusedException("Only the Booking author can cancel this Booking.");
		}
		LocalDate today = LocalDate.now(clock);
		if (booking.getDate().isBefore(today)
				|| (booking.getDate().equals(today)
						&& !booking.getStartTime().isAfter(LocalTime.now(clock)))) {
			throw new BookingRefusedException("Slot already started.");
		}
		bookingRepository.delete(booking);
	}

	public DayView getDayView(LocalDate requestedDate) {
		return getDayView(requestedDate, null);
	}

	public DayView getDayView(LocalDate requestedDate, Long actingUserId) {
		LocalDate date = requestedDate != null ? requestedDate : defaultDate();
		List<Booking> bookings = bookingRepository.findByDate(date);
		Map<String, Booking> bookingsByRoomAndSlot = bookings.stream()
				.collect(Collectors.toMap(
						booking -> booking.getRoom().getId() + ":" + booking.getStartTime(),
						booking -> booking));

		List<RoomAvailability> rooms = getRooms().stream()
				.map(room -> new RoomAvailability(room, Slot.ALL.stream()
						.map(slot -> toSlotAvailability(room, slot, date, actingUserId, bookingsByRoomAndSlot))
						.toList()))
				.toList();

		return new DayView(date, defaultSlot(), rooms);
	}

	private SlotAvailability toSlotAvailability(Room room, Slot slot, LocalDate date, Long actingUserId,
			Map<String, Booking> bookingsByRoomAndSlot) {
		Booking booking = bookingsByRoomAndSlot.get(room.getId() + ":" + slot.start());
		if (booking == null) {
			LocalDate today = LocalDate.now(clock);
			boolean withinHorizon = !date.isBefore(today) && !date.isAfter(today.plusDays(30));
			boolean notStarted = date.isAfter(today) || slot.start().isAfter(LocalTime.now(clock));
			return new SlotAvailability(slot, "Free", null, null, withinHorizon && notStarted, null, false);
		}
		boolean bookingAuthor = actingUserId != null && booking.getUser().getId().equals(actingUserId);
		LocalDate today = LocalDate.now(clock);
		boolean notStarted = date.isAfter(today)
				|| (date.equals(today) && slot.start().isAfter(LocalTime.now(clock)));
		return new SlotAvailability(slot, "Booked", booking.getUser().getName(), booking.getPurpose(),
				false, booking.getId(), bookingAuthor && notStarted);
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

	public record SlotAvailability(Slot slot, String state, String userName, String purpose, boolean bookable,
			Long bookingId, boolean cancelable) {
	}

	public record DayView(LocalDate date, LocalTime selectedSlot, List<RoomAvailability> rooms) {
	}
}
