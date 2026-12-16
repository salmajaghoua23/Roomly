package edu.campus.booking.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalTime;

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
class BookingCreationTests {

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
	void createsBookingWithoutPurpose() {
		Room room = bookingService.getRooms().get(0);
		DemoUser user = bookingService.getDemoUsers().get(0);
		LocalDate date = LocalDate.now().plusDays(1);

		Booking booking = bookingService.createBooking(user.getId(), room.getId(), date,
				LocalTime.of(9, 0), null);

		assertThat(booking.getId()).isNotNull();
		assertThat(booking.getPurpose()).isNull();
		assertThat(bookingRepository.findByDate(date)).hasSize(1);
		assertThat(bookingRepository.findByDate(date).getFirst().getUser().getId()).isEqualTo(user.getId());
		assertThat(bookingService.getDayView(date).rooms().getFirst().slots())
				.anySatisfy(slot -> {
					assertThat(slot.state()).isEqualTo("Booked");
					assertThat(slot.userName()).isEqualTo(user.getName());
				});
	}

	@Test
	void createsBookingWithPurposeOfOneHundredCharacters() {
		Room room = bookingService.getRooms().get(0);
		DemoUser user = bookingService.getDemoUsers().get(0);
		String purpose = "P".repeat(100);

		Booking booking = bookingService.createBooking(user.getId(), room.getId(),
				LocalDate.now().plusDays(2), LocalTime.of(10, 0), purpose);

		assertThat(booking.getPurpose()).hasSize(100);
	}

	@Test
	void bookingFormCreatesBookingAndShowsSuccessMessage() throws Exception {
		Room room = bookingService.getRooms().get(0);
		DemoUser user = bookingService.getDemoUsers().get(0);
		LocalDate date = LocalDate.now().plusDays(1);

		MvcResult postResult = mockMvc.perform(post("/book")
						.param("roomId", room.getId().toString())
						.param("userId", user.getId().toString())
						.param("date", date.toString())
						.param("startTime", "09:00")
						.param("purpose", "Project meeting"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/day?date=" + date + "&userId=" + user.getId()))
				.andExpect(flash().attribute("message", "Booking created successfully."))
				.andReturn();

		assertThat(bookingRepository.findByDate(date)).hasSize(1);

		mockMvc.perform(get("/day?date=" + date).flashAttrs(postResult.getFlashMap()))
				.andExpect(status().isOk())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
						.string(org.hamcrest.Matchers.containsString("Booking created successfully.")))
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.content()
						.string(org.hamcrest.Matchers.containsString("Project meeting")));
	}

	@Test
	void bookingFormShowsRefusalForPurposeLongerThanOneHundredCharacters() throws Exception {
		Room room = bookingService.getRooms().get(0);
		DemoUser user = bookingService.getDemoUsers().get(0);
		LocalDate date = LocalDate.now().plusDays(1);

		mockMvc.perform(post("/book")
						.param("roomId", room.getId().toString())
						.param("userId", user.getId().toString())
						.param("date", date.toString())
						.param("startTime", "09:00")
						.param("purpose", "P".repeat(101)))
				.andExpect(status().is3xxRedirection())
				.andExpect(flash().attribute("message", "Purpose must be 100 characters or fewer."));

		assertThat(bookingRepository.findByDate(date)).isEmpty();
	}
}
