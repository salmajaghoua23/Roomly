package edu.campus.booking.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import edu.campus.booking.room.DemoUser;
import edu.campus.booking.room.Room;

@SpringBootTest
@AutoConfigureMockMvc
class MultiSlotBookingTests {

	@Autowired
	private BookingService bookingService;

	@Autowired
	private BookingRepository bookingRepository;

	@Autowired
	private MockMvc mockMvc;

	@BeforeEach
	void clearBookings() {
		bookingRepository.deleteAll();
	}

	@Test
	void multiSlotBookingCreatesOneBookingPerConsecutiveSlotWithOnePurpose() {
		Room room = bookingService.getRooms().getFirst();
		DemoUser user = bookingService.getDemoUsers().getFirst();
		LocalDate date = LocalDate.now().plusDays(1);

		List<Booking> bookings = bookingService.createMultiSlotBooking(
				user.getId(), room.getId(), date, LocalTime.of(9, 0), 3, "Project meeting");

		assertThat(bookings).hasSize(3);
		assertThat(bookings).extracting(Booking::getStartTime)
				.containsExactly(LocalTime.of(9, 0), LocalTime.of(10, 0), LocalTime.of(11, 0));
		assertThat(bookings).allSatisfy(booking -> {
			assertThat(booking.getRoom().getId()).isEqualTo(room.getId());
			assertThat(booking.getUser().getId()).isEqualTo(user.getId());
			assertThat(booking.getDate()).isEqualTo(date);
			assertThat(booking.getPurpose()).isEqualTo("Project meeting");
		});
		assertThat(bookingService.getDayView(date).rooms().getFirst().slots())
				.extracting(BookingService.SlotAvailability::state)
				.containsExactly("Free", "Booked", "Booked", "Booked",
						"Free", "Free", "Free", "Free", "Free", "Free", "Free", "Free");
		assertThat(bookingService.getDayView(date).rooms().getFirst().slots())
				.filteredOn(slot -> slot.state().equals("Booked"))
				.allSatisfy(slot -> assertThat(slot.purpose()).isEqualTo("Project meeting"));
	}

	@Test
	void bookingFormCreatesMultiSlotBookingAndShowsBookedSlots() throws Exception {
		Room room = bookingService.getRooms().getFirst();
		DemoUser user = bookingService.getDemoUsers().getFirst();
		LocalDate date = LocalDate.now().plusDays(1);

		MvcResult postResult = mockMvc.perform(post("/book")
						.param("roomId", room.getId().toString())
						.param("userId", user.getId().toString())
						.param("date", date.toString())
						.param("startTime", "09:00")
						.param("duration", "3")
						.param("purpose", "Project meeting"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/day?date=" + date + "&userId=" + user.getId()))
				.andExpect(flash().attribute("message", "Booking created successfully."))
				.andReturn();

		assertThat(bookingService.getDayView(date).rooms().getFirst().slots())
				.filteredOn(slot -> slot.state().equals("Booked")).hasSize(3);

		String dayPage = mockMvc.perform(get("/day?date=" + date + "&userId=" + user.getId())
						.flashAttrs(postResult.getFlashMap()))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Booking created successfully.")))
				.andExpect(content().string(containsString("name=\"duration\"")))
				.andExpect(content().string(containsString("<option value=\"1\"")))
				.andExpect(content().string(containsString("<option value=\"2\"")))
				.andExpect(content().string(containsString("<option value=\"3\"")))
				.andExpect(content().string(containsString("<option value=\"4\"")))
				.andExpect(content().string(containsString("Project meeting")))
				.andReturn().getResponse().getContentAsString();
		assertThat(dayPage).contains("Booked");
	}

	@Test
	void refusesDurationOutsideOneToFourHoursWithoutCreatingBooking() {
		Room room = bookingService.getRooms().getFirst();
		DemoUser user = bookingService.getDemoUsers().getFirst();
		LocalDate date = LocalDate.now().plusDays(1);

		assertThatThrownBy(() -> bookingService.createMultiSlotBooking(
				user.getId(), room.getId(), date, LocalTime.of(9, 0), 0, null))
				.isInstanceOf(BookingRefusedException.class)
				.hasMessage("Duration must be 1 to 4 hours.");
		assertThatThrownBy(() -> bookingService.createMultiSlotBooking(
				user.getId(), room.getId(), date, LocalTime.of(9, 0), 5, null))
				.isInstanceOf(BookingRefusedException.class)
				.hasMessage("Duration must be 1 to 4 hours.");
		assertThat(dayViewHasBookedSlots(date)).isZero();
	}

	@Test
	void refusesMultiSlotBookingCrossingTwentyOClockWithoutCreatingBooking() {
		Room room = bookingService.getRooms().getFirst();
		DemoUser user = bookingService.getDemoUsers().getFirst();
		LocalDate date = LocalDate.now().plusDays(1);

		assertThatThrownBy(() -> bookingService.createMultiSlotBooking(
				user.getId(), room.getId(), date, LocalTime.of(19, 0), 2, null))
				.isInstanceOf(BookingRefusedException.class)
				.hasMessage("Multi-slot booking must not cross 20:00.");
		assertThat(dayViewHasBookedSlots(date)).isZero();
	}

	@Test
	void refusesMultiSlotBookingWithConflictInAnySlotWithoutCreatingPartialBooking() {
		Room room = bookingService.getRooms().getFirst();
		Room anotherRoom = bookingService.getRooms().get(1);
		DemoUser user = bookingService.getDemoUsers().getFirst();
		LocalDate date = LocalDate.now().plusDays(1);
		bookingService.createBooking(user.getId(), anotherRoom.getId(), date, LocalTime.of(10, 0), null);

		assertThatThrownBy(() -> bookingService.createMultiSlotBooking(
				user.getId(), room.getId(), date, LocalTime.of(9, 0), 3, "Project meeting"))
				.isInstanceOf(BookingRefusedException.class)
				.hasMessage(BookingRefusedException.DOUBLE_BOOKING_MESSAGE);
		assertThat(dayViewHasBookedSlots(date)).isEqualTo(1);
		assertThat(bookingService.getDayView(date).rooms().getFirst().slots())
				.allSatisfy(slot -> assertThat(slot.state()).isEqualTo("Free"));
	}

	@Test
	void refusesPurposeLongerThanOneHundredCharactersWithoutCreatingBooking() {
		Room room = bookingService.getRooms().getFirst();
		DemoUser user = bookingService.getDemoUsers().getFirst();
		LocalDate date = LocalDate.now().plusDays(1);

		assertThatThrownBy(() -> bookingService.createMultiSlotBooking(
				user.getId(), room.getId(), date, LocalTime.of(9, 0), 2, "P".repeat(101)))
				.isInstanceOf(BookingRefusedException.class)
				.hasMessage("Purpose must be 100 characters or fewer.");
		assertThat(dayViewHasBookedSlots(date)).isZero();
	}

	private long dayViewHasBookedSlots(LocalDate date) {
		return bookingService.getDayView(date).rooms().stream()
				.flatMap(room -> room.slots().stream())
				.filter(slot -> slot.state().equals("Booked"))
				.count();
	}
}
