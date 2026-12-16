package edu.campus.booking.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import edu.campus.booking.room.DemoUser;
import edu.campus.booking.room.Room;
import edu.campus.booking.room.Role;

@SpringBootTest
@AutoConfigureMockMvc
class StaffOnlyBookingTests {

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
	void studentCannotBookStaffOnlyRoom() {
		Room room = bookingService.getRooms().stream().filter(Room::isStaffOnly).findFirst().orElseThrow();
		DemoUser student = bookingService.getDemoUsers().stream()
				.filter(user -> user.getRole() == Role.STUDENT).findFirst().orElseThrow();

		assertThatThrownBy(() -> bookingService.createBooking(student.getId(), room.getId(),
				LocalDate.now().plusDays(1), LocalTime.of(9, 0), null))
				.isInstanceOf(BookingRefusedException.class)
				.hasMessage("Staff only.");
		assertThat(bookingRepository.count()).isZero();
	}

	@Test
	void staffCanBookStaffOnlyRoom() {
		Room room = bookingService.getRooms().stream().filter(Room::isStaffOnly).findFirst().orElseThrow();
		DemoUser staff = bookingService.getDemoUsers().stream()
				.filter(user -> user.getRole() == Role.STAFF).findFirst().orElseThrow();

		Booking booking = bookingService.createBooking(staff.getId(), room.getId(),
				LocalDate.now().plusDays(1), LocalTime.of(9, 0), null);

		assertThat(booking.getId()).isNotNull();
		assertThat(booking.getRoom().isStaffOnly()).isTrue();
	}

	@Test
	void studentSeesDisabledStaffOnlyBookAction() throws Exception {
		DemoUser student = bookingService.getDemoUsers().stream()
				.filter(user -> user.getRole() == Role.STUDENT).findFirst().orElseThrow();

		mockMvc.perform(get("/day").param("userId", student.getId().toString()))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("Staff only")))
				.andExpect(content().string(containsString("disabled")));
	}

	@Test
	void forgedStudentBookingRequestIsRefused() throws Exception {
		Room room = bookingService.getRooms().stream().filter(Room::isStaffOnly).findFirst().orElseThrow();
		DemoUser student = bookingService.getDemoUsers().stream()
				.filter(user -> user.getRole() == Role.STUDENT).findFirst().orElseThrow();

		mockMvc.perform(post("/book")
						.param("roomId", room.getId().toString())
						.param("userId", student.getId().toString())
						.param("date", LocalDate.now().plusDays(1).toString())
						.param("startTime", "09:00"))
				.andExpect(status().is3xxRedirection())
				.andExpect(flash().attribute("message", "Staff only."));

		assertThat(bookingRepository.count()).isZero();
	}
}
