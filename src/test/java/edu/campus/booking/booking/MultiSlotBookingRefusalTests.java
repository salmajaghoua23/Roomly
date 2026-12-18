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

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import edu.campus.booking.room.DemoUser;
import edu.campus.booking.room.Room;

@SpringBootTest
@AutoConfigureMockMvc
class MultiSlotBookingRefusalTests {

	@Autowired
	private BookingService bookingService;

	@Autowired
	private BookingRepository bookingRepository;

	@Autowired
	private MockMvc mockMvc;

	@BeforeEach
	void clearBookings() {
		ReflectionTestUtils.setField(bookingService, "bookingRepository", bookingRepository);
		bookingRepository.deleteAll();
	}

	@Test
	void rollsBackWholeMultiSlotBookingWhenDatabaseConstraintConflicts() {
		Room room = bookingService.getRooms().getFirst();
		DemoUser user = bookingService.getDemoUsers().getFirst();
		LocalDate date = LocalDate.now().plusDays(1);
		AtomicInteger saves = new AtomicInteger();
		BookingRepository conflictingRepository = (BookingRepository) Proxy.newProxyInstance(
				BookingRepository.class.getClassLoader(),
				new Class<?>[] { BookingRepository.class },
				(proxy, method, arguments) -> {
					try {
						if (method.getName().equals("saveAndFlush") && saves.incrementAndGet() == 2) {
							throw new DataIntegrityViolationException("simulated unique constraint conflict",
									new org.hibernate.exception.ConstraintViolationException(
											"simulated", null, "uk_booking_room_slot"));
						}
						return method.invoke(bookingRepository, arguments);
					} catch (InvocationTargetException exception) {
						throw exception.getCause();
					}
				});
		ReflectionTestUtils.setField(bookingService, "bookingRepository", conflictingRepository);

		assertThatThrownBy(() -> bookingService.createMultiSlotBooking(
				user.getId(), room.getId(), date, LocalTime.of(9, 0), 3, "Project meeting"))
				.isInstanceOf(BookingRefusedException.class)
				.hasMessage(BookingRefusedException.DOUBLE_BOOKING_MESSAGE);

		assertThat(bookingRepository.findByDate(date)).isEmpty();
	}

	@Test
	void bookingFormShowsMultiSlotBookingRefusalAndKeepsSelectedDateAndStartSlot() throws Exception {
		Room room = bookingService.getRooms().getFirst();
		Room anotherRoom = bookingService.getRooms().get(1);
		DemoUser user = bookingService.getDemoUsers().getFirst();
		LocalDate date = LocalDate.now().plusDays(1);
		bookingService.createBooking(user.getId(), anotherRoom.getId(), date, LocalTime.of(10, 0), null);

		MvcResult result = mockMvc.perform(post("/book")
						.param("roomId", room.getId().toString())
						.param("userId", user.getId().toString())
						.param("date", date.toString())
						.param("startTime", "09:00")
						.param("duration", "3")
						.param("purpose", "Project meeting"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/day?date=" + date + "&userId=" + user.getId() + "&slot=09:00"))
				.andExpect(flash().attribute("message", BookingRefusedException.DOUBLE_BOOKING_MESSAGE))
				.andReturn();

		assertThat(bookingRepository.findByDate(date)).hasSize(1);

		mockMvc.perform(get("/day?date=" + date + "&userId=" + user.getId() + "&slot=09:00")
						.flashAttrs(result.getFlashMap()))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString(BookingRefusedException.DOUBLE_BOOKING_MESSAGE)))
				.andExpect(content().string(containsString("value=\"" + date + "\"")))
				.andExpect(content().string(containsString("option value=\"09:00\" selected")));
	}
}
