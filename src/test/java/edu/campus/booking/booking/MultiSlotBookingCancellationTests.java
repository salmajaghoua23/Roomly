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

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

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
class MultiSlotBookingCancellationTests {

	@Autowired
	private BookingService bookingService;

	@Autowired
	private BookingRepository bookingRepository;

	@Autowired
	private RoomRepository roomRepository;

	@Autowired
	private DemoUserRepository demoUserRepository;

	@Autowired
	private MockMvc mockMvc;

	@BeforeEach
	void clearBookings() {
		bookingRepository.deleteAll();
	}

	@Test
	void bookingAuthorCanCancelOneSlotOfMultiSlotBookingBeforeItStarts() {
		DemoUser author = bookingService.getDemoUsers().getFirst();
		Room room = bookingService.getRooms().getFirst();
		LocalDate date = LocalDate.now().plusDays(1);
		List<Booking> bookings = bookingService.createMultiSlotBooking(
				author.getId(), room.getId(), date, LocalTime.of(9, 0), 3, "Project meeting");
		Booking bookingToCancel = bookings.stream()
				.filter(booking -> booking.getStartTime().equals(LocalTime.of(10, 0)))
				.findFirst()
				.orElseThrow();

		bookingService.cancelBooking(bookingToCancel.getId(), author.getId());

		assertThat(bookingRepository.findById(bookingToCancel.getId())).isEmpty();
		assertThat(bookingRepository.findByDate(date)).hasSize(2);
		List<BookingService.SlotAvailability> slots = bookingService.getDayView(date, author.getId())
				.rooms().getFirst().slots();
		assertThat(slots).filteredOn(slot -> slot.slot().start().equals(LocalTime.of(9, 0)))
				.allSatisfy(slot -> {
					assertThat(slot.state()).isEqualTo("Booked");
					assertThat(slot.userName()).isEqualTo(author.getName());
					assertThat(slot.purpose()).isEqualTo("Project meeting");
				});
		assertThat(slots).filteredOn(slot -> slot.slot().start().equals(LocalTime.of(10, 0)))
				.allSatisfy(slot -> {
					assertThat(slot.state()).isEqualTo("Free");
					assertThat(slot.bookingId()).isNull();
				});
		assertThat(slots).filteredOn(slot -> slot.slot().start().equals(LocalTime.of(11, 0)))
				.allSatisfy(slot -> {
					assertThat(slot.state()).isEqualTo("Booked");
					assertThat(slot.userName()).isEqualTo(author.getName());
					assertThat(slot.purpose()).isEqualTo("Project meeting");
				});
	}

	@Test
	void anotherUserCannotCancelOneSlotOfMultiSlotBooking() {
		DemoUser author = bookingService.getDemoUsers().getFirst();
		DemoUser otherUser = bookingService.getDemoUsers().get(1);
		Room room = bookingService.getRooms().getFirst();
		LocalDate date = LocalDate.now().plusDays(1);
		List<Booking> bookings = bookingService.createMultiSlotBooking(
				author.getId(), room.getId(), date, LocalTime.of(9, 0), 2, "Project meeting");
		Booking bookingToCancel = bookings.getFirst();

		assertThatThrownBy(() -> bookingService.cancelBooking(bookingToCancel.getId(), otherUser.getId()))
				.isInstanceOf(BookingRefusedException.class)
				.hasMessage("Only the Booking author can cancel this Booking.");
		assertThat(bookingRepository.findByDate(date)).hasSize(2);
	}

	@Test
	void cancellingOneSlotAfterItStartsIsRefusedAndLeavesOtherBookings() {
		DemoUser author = demoUserRepository.findAllByOrderByIdAsc().getFirst();
		Room room = roomRepository.findAllByOrderByIdAsc().getFirst();
		LocalDate date = LocalDate.of(2026, 12, 15);
		Booking startedBooking = bookingRepository.save(new Booking(room, author, date, LocalTime.of(9, 0), "Project meeting"));
		Booking laterBooking = bookingRepository.save(new Booking(room, author, date, LocalTime.of(10, 0), "Project meeting"));
		BookingService fixedClockService = new BookingService(
				roomRepository, demoUserRepository, bookingRepository,
				Clock.fixed(Instant.parse("2026-12-15T10:30:00Z"), ZoneId.of("UTC")));

		assertThatThrownBy(() -> fixedClockService.cancelBooking(startedBooking.getId(), author.getId()))
				.isInstanceOf(BookingRefusedException.class)
				.hasMessage("Slot already started.");
		assertThat(bookingRepository.findById(startedBooking.getId())).isPresent();
		assertThat(bookingRepository.findById(laterBooking.getId())).isPresent();
	}

	@Test
	void cancelFormCancelsOneSlotOfMultiSlotBookingAndShowsSuccessMessage() throws Exception {
		DemoUser author = bookingService.getDemoUsers().getFirst();
		Room room = bookingService.getRooms().getFirst();
		LocalDate date = LocalDate.now().plusDays(1);
		List<Booking> bookings = bookingService.createMultiSlotBooking(
				author.getId(), room.getId(), date, LocalTime.of(9, 0), 3, "Project meeting");
		Booking bookingToCancel = bookings.stream()
				.filter(booking -> booking.getStartTime().equals(LocalTime.of(10, 0)))
				.findFirst()
				.orElseThrow();

		MvcResult postResult = mockMvc.perform(post("/cancel")
						.param("bookingId", bookingToCancel.getId().toString())
						.param("userId", author.getId().toString())
						.param("date", date.toString()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/day?date=" + date + "&userId=" + author.getId()))
				.andExpect(flash().attribute("message", "Booking cancelled successfully."))
				.andReturn();

		assertThat(bookingRepository.findById(bookingToCancel.getId())).isEmpty();
		assertThat(bookingRepository.findByDate(date)).hasSize(2);

		String dayPage = mockMvc.perform(get("/day?date=" + date + "&userId=" + author.getId())
						.flashAttrs(postResult.getFlashMap()))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Booking cancelled successfully.")))
				.andExpect(content().string(containsString("Project meeting")))
				.andReturn().getResponse().getContentAsString();
		assertThat(dayPage).contains("09:00 - 10:00");
		assertThat(dayPage).contains("10:00 - 11:00");
		assertThat(dayPage).contains("11:00 - 12:00");
	}

	@Test
	void cancelFormRefusesNonAuthorForOneSlotOfMultiSlotBooking() throws Exception {
		DemoUser author = bookingService.getDemoUsers().getFirst();
		DemoUser otherUser = bookingService.getDemoUsers().get(1);
		Room room = bookingService.getRooms().getFirst();
		LocalDate date = LocalDate.now().plusDays(1);
		List<Booking> bookings = bookingService.createMultiSlotBooking(
				author.getId(), room.getId(), date, LocalTime.of(9, 0), 2, "Project meeting");
		Booking bookingToCancel = bookings.getFirst();

		MvcResult postResult = mockMvc.perform(post("/cancel")
						.param("bookingId", bookingToCancel.getId().toString())
						.param("userId", otherUser.getId().toString())
						.param("date", date.toString()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/day?date=" + date + "&userId=" + otherUser.getId()))
				.andExpect(flash().attribute("message", "Only the Booking author can cancel this Booking."))
				.andReturn();

		assertThat(bookingRepository.findByDate(date)).hasSize(2);

		mockMvc.perform(get("/day?date=" + date + "&userId=" + otherUser.getId())
						.flashAttrs(postResult.getFlashMap()))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Only the Booking author can cancel this Booking.")));
	}
}
