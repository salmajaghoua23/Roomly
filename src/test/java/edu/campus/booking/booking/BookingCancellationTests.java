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
class BookingCancellationTests {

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
	void bookingAuthorCanCancelBeforeSlotStarts() {
		DemoUser author = bookingService.getDemoUsers().getFirst();
		Room room = bookingService.getRooms().getFirst();
		LocalDate date = LocalDate.now().plusDays(1);
		Booking booking = bookingService.createBooking(author.getId(), room.getId(), date,
				LocalTime.of(9, 0), null);

		bookingService.cancelBooking(booking.getId(), author.getId());

		assertThat(bookingRepository.findById(booking.getId())).isEmpty();
		BookingService.SlotAvailability cancelledSlot = bookingService.getDayView(date)
				.rooms().getFirst().slots().stream()
				.filter(slot -> slot.slot().start().equals(LocalTime.of(9, 0)))
				.findFirst()
				.orElseThrow();
		assertThat(cancelledSlot.state()).isEqualTo("Free");
	}

	@Test
	void anotherUserCannotCancelBooking() {
		DemoUser author = bookingService.getDemoUsers().getFirst();
		DemoUser otherUser = bookingService.getDemoUsers().get(1);
		Booking booking = createFutureBooking(author);

		assertThatThrownBy(() -> bookingService.cancelBooking(booking.getId(), otherUser.getId()))
				.isInstanceOf(BookingRefusedException.class)
				.hasMessage("Only the Booking author can cancel this Booking.");
		assertThat(bookingRepository.findById(booking.getId())).isPresent();
	}

	@Test
	void bookingCannotBeCancelledAfterSlotStarts() {
		DemoUser author = demoUserRepository.findAllByOrderByIdAsc().getFirst();
		Room room = roomRepository.findAllByOrderByIdAsc().getFirst();
		Booking booking = bookingRepository.save(new Booking(room, author,
				LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), null));
		BookingService fixedClockService = new BookingService(
				roomRepository, demoUserRepository, bookingRepository,
				Clock.fixed(Instant.parse("2026-12-15T10:30:00Z"), ZoneId.of("UTC")));

		assertThatThrownBy(() -> fixedClockService.cancelBooking(booking.getId(), author.getId()))
				.isInstanceOf(BookingRefusedException.class)
				.hasMessage("Slot already started.");
		assertThat(bookingRepository.findById(booking.getId())).isPresent();
	}

	@Test
	void missingBookingCannotBeCancelled() {
		DemoUser user = bookingService.getDemoUsers().getFirst();

		assertThatThrownBy(() -> bookingService.cancelBooking(Long.MAX_VALUE, user.getId()))
				.isInstanceOf(BookingRefusedException.class)
				.hasMessage("Booking not found.");
	}

	@Test
	void cancelFormRemovesBookingAndShowsSuccessMessage() throws Exception {
		DemoUser author = bookingService.getDemoUsers().getFirst();
		Booking booking = createFutureBooking(author);
		LocalDate date = booking.getDate();

		MvcResult postResult = mockMvc.perform(post("/cancel")
						.param("bookingId", booking.getId().toString())
						.param("userId", author.getId().toString())
						.param("date", date.toString()))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/day?date=" + date + "&userId=" + author.getId()))
				.andExpect(flash().attribute("message", "Booking cancelled successfully."))
				.andReturn();

		assertThat(bookingRepository.findById(booking.getId())).isEmpty();
		BookingService.SlotAvailability cancelledSlot = bookingService.getDayView(date, author.getId())
				.rooms().getFirst().slots().stream()
				.filter(slot -> slot.slot().start().equals(LocalTime.of(9, 0)))
				.findFirst()
				.orElseThrow();
		assertThat(cancelledSlot.state()).isEqualTo("Free");
		mockMvc.perform(get("/day?date=" + date).flashAttrs(postResult.getFlashMap()))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Booking cancelled successfully.")));
	}

	private Booking createFutureBooking(DemoUser author) {
		Room room = bookingService.getRooms().getFirst();
		return bookingService.createBooking(author.getId(), room.getId(),
				LocalDate.now().plusDays(1), LocalTime.of(9, 0), null);
	}
}
