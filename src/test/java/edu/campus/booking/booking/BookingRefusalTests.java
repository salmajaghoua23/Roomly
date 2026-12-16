package edu.campus.booking.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import edu.campus.booking.room.DemoUser;
import edu.campus.booking.room.DemoUserRepository;
import edu.campus.booking.room.Room;
import edu.campus.booking.room.RoomRepository;

@SpringBootTest
@AutoConfigureMockMvc
class BookingRefusalTests {

	@Autowired
	private BookingService bookingService;

	@Autowired
	private BookingRepository bookingRepository;

	@Autowired
	private DemoUserRepository demoUserRepository;

	@Autowired
	private RoomRepository roomRepository;

	@Autowired
	private MockMvc mockMvc;

	@BeforeEach
	void clearBookings() {
		bookingRepository.deleteAll();
	}

	@Test
	void refusesUnknownUserWithoutCreatingBooking() {
		assertRefused(() -> createBooking(Long.MAX_VALUE, firstRoom().getId(), tomorrow(), LocalTime.of(9, 0), null),
				"Unknown User.", 0);
	}

	@Test
	void refusesUnknownRoomWithoutCreatingBooking() {
		assertRefused(() -> createBooking(firstUser().getId(), Long.MAX_VALUE, tomorrow(), LocalTime.of(9, 0), null),
				"Room not found.", 0);
	}

	@Test
	void refusesMissingUserOrRoomWithoutCreatingBooking() {
		assertRefused(() -> bookingService.createBooking(null, firstRoom().getId(), tomorrow(),
				LocalTime.of(9, 0), null), "Select a User and Room.", 0);
		assertRefused(() -> bookingService.createBooking(firstUser().getId(), null, tomorrow(),
				LocalTime.of(9, 0), null), "Select a User and Room.", 0);
	}

	@Test
	void refusesMissingDateOrSlotWithoutCreatingBooking() {
		assertRefused(() -> createBooking(firstUser().getId(), firstRoom().getId(), null, LocalTime.of(9, 0), null),
				"Select a date and Slot.", 0);
		assertRefused(() -> createBooking(firstUser().getId(), firstRoom().getId(), tomorrow(), null, null),
				"Select a date and Slot.", 0);
	}

	@Test
	void refusesSlotOutsideFixedGridWithoutCreatingBooking() {
		assertRefused(() -> createBooking(firstUser().getId(), firstRoom().getId(), tomorrow(),
				LocalTime.of(8, 30), null), "Invalid Slot.", 0);
	}

	@Test
	void refusesDatesOutsideBookingHorizonWithoutCreatingBooking() {
		assertRefused(() -> createBooking(firstUser().getId(), firstRoom().getId(), LocalDate.now().minusDays(1),
				LocalTime.of(9, 0), null), "Date is outside the Booking horizon.", 0);
		assertRefused(() -> createBooking(firstUser().getId(), firstRoom().getId(), LocalDate.now().plusDays(31),
				LocalTime.of(9, 0), null), "Date is outside the Booking horizon.", 0);
	}

	@Test
	void refusesAlreadyStartedSlotWithoutCreatingBooking() {
		BookingService fixedClockService = serviceWithClock(
				Clock.fixed(Instant.parse("2026-12-15T10:30:00Z"), ZoneId.of("UTC")));

		assertThatThrownBy(() -> fixedClockService.createBooking(firstUser().getId(), firstRoom().getId(),
				LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), null))
				.isInstanceOf(BookingRefusedException.class)
				.hasMessage("Slot already started.");
		assertThat(bookingRepository.count()).isZero();
	}

	@Test
	void refusesRoomAlreadyBookedWithoutCreatingAnotherBooking() {
		DemoUser user = firstUser();
		Room room = firstRoom();
		LocalDate date = tomorrow();
		createBooking(user.getId(), room.getId(), date, LocalTime.of(9, 0), null);

		assertRefused(() -> createBooking(secondUser().getId(), room.getId(), date, LocalTime.of(9, 0), null),
				BookingRefusedException.DOUBLE_BOOKING_MESSAGE, 1);
	}

	@Test
	void refusesUserAlreadyBookedInAnotherRoomWithoutCreatingAnotherBooking() {
		DemoUser user = firstUser();
		LocalDate date = tomorrow();
		createBooking(user.getId(), firstRoom().getId(), date, LocalTime.of(9, 0), null);
		Room anotherRoom = roomRepository.findAllByOrderByIdAsc().get(1);

		assertRefused(() -> createBooking(user.getId(), anotherRoom.getId(), date, LocalTime.of(9, 0), null),
				BookingRefusedException.DOUBLE_BOOKING_MESSAGE, 1);
	}

	@Test
	void refusesPurposeLongerThanOneHundredCharactersWithoutCreatingBooking() {
		assertRefused(() -> createBooking(firstUser().getId(), firstRoom().getId(), tomorrow(),
				LocalTime.of(9, 0), "P".repeat(101)), "Purpose must be 100 characters or fewer.", 0);
	}

	@Test
	void bookingFormShowsRefusalForMissingAndMalformedSelection() throws Exception {
		MvcResult missingSlot = mockMvc.perform(post("/book")
						.param("roomId", firstRoom().getId().toString())
						.param("userId", firstUser().getId().toString())
						.param("date", tomorrow().toString()))
				.andExpect(status().is3xxRedirection())
				.andExpect(flash().attribute("message", "Select a date and Slot."))
				.andReturn();

		mockMvc.perform(post("/book")
						.param("roomId", firstRoom().getId().toString())
						.param("userId", firstUser().getId().toString())
						.param("date", tomorrow().toString())
						.param("startTime", "not-a-time"))
				.andExpect(status().is3xxRedirection())
				.andExpect(flash().attribute("message", "Invalid Slot."));

		mockMvc.perform(post("/book")
						.param("roomId", firstRoom().getId().toString())
						.param("userId", firstUser().getId().toString())
						.param("date", "not-a-date")
						.param("startTime", "09:00"))
				.andExpect(status().is3xxRedirection())
				.andExpect(flash().attribute("message", "Invalid date."));

		mockMvc.perform(post("/book")
						.param("roomId", "not-a-room")
						.param("userId", firstUser().getId().toString())
						.param("date", tomorrow().toString())
						.param("startTime", "09:00"))
				.andExpect(status().is3xxRedirection())
				.andExpect(flash().attribute("message", "Invalid Room."));

		mockMvc.perform(post("/book")
						.param("userId", firstUser().getId().toString())
						.param("date", tomorrow().toString())
						.param("startTime", "09:00"))
				.andExpect(status().is3xxRedirection())
				.andExpect(flash().attribute("message", "Select a User and Room."));

		mockMvc.perform(get("/day")
						.flashAttrs(missingSlot.getFlashMap()))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Select a date and Slot.")));
		assertThat(bookingRepository.count()).isZero();
	}

	@Test
	void bookingFormShowsRefusalForUnknownUserAndDoesNotCreateBooking() throws Exception {
		mockMvc.perform(post("/book")
						.param("roomId", firstRoom().getId().toString())
						.param("userId", Long.toString(Long.MAX_VALUE))
						.param("date", tomorrow().toString())
						.param("startTime", "09:00"))
				.andExpect(status().is3xxRedirection())
				.andExpect(flash().attribute("message", "Unknown User."));

		assertThat(bookingRepository.count()).isZero();
	}

	private void assertRefused(Runnable bookingRequest, String message, long existingBookings) {
		assertThatThrownBy(bookingRequest::run)
				.isInstanceOf(BookingRefusedException.class)
				.hasMessage(message);
		assertThat(bookingRepository.count()).isEqualTo(existingBookings);
	}

	private Booking createBooking(Long userId, Long roomId, LocalDate date, LocalTime startTime, String purpose) {
		return bookingService.createBooking(userId, roomId, date, startTime, purpose);
	}

	private BookingService serviceWithClock(Clock clock) {
		return new BookingService(roomRepository, demoUserRepository, bookingRepository, clock);
	}

	private DemoUser firstUser() {
		return bookingService.getDemoUsers().getFirst();
	}

	private DemoUser secondUser() {
		return bookingService.getDemoUsers().get(1);
	}

	private Room firstRoom() {
		return bookingService.getRooms().getFirst();
	}

	private LocalDate tomorrow() {
		return LocalDate.now().plusDays(1);
	}
}
