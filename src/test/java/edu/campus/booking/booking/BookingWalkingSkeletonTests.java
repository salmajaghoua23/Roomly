package edu.campus.booking.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import edu.campus.booking.room.Role;
import edu.campus.booking.room.Room;
import edu.campus.booking.room.RoomRepository;
import edu.campus.booking.room.DemoUserRepository;
import edu.campus.booking.room.DemoUser;
import edu.campus.booking.booking.Booking;
import edu.campus.booking.booking.BookingRepository;
import org.junit.jupiter.api.BeforeEach;

@SpringBootTest
@AutoConfigureMockMvc
class BookingWalkingSkeletonTests {

	@Autowired
	private BookingService bookingService;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private RoomRepository roomRepository;

	@Autowired
	private DemoUserRepository demoUserRepository;

	@Autowired
	private BookingRepository bookingRepository;

	@BeforeEach
	void clearBookings() {
		bookingRepository.deleteAll();
	}

	@Test
	void seedCreatesSixRoomsAndFourDemoUsers() {
		assertThat(bookingService.getRooms()).hasSize(6);
		assertThat(bookingService.getRooms()).filteredOn(Room::isStaffOnly).hasSize(2);
		assertThat(bookingService.getRooms()).filteredOn(room -> !room.isStaffOnly()).hasSize(4);
		assertThat(bookingService.getDemoUsers()).hasSize(4);
		assertThat(bookingService.getDemoUsers()).filteredOn(user -> user.getRole() == Role.STUDENT).hasSize(2);
		assertThat(bookingService.getDemoUsers()).filteredOn(user -> user.getRole() == Role.STAFF).hasSize(2);
	}

	@Test
	void dayPageRendersSeededRoomsAndDemoUsers() throws Exception {
		mockMvc.perform(get("/day"))
				.andExpect(status().isOk())
				.andExpect(view().name("day"))
				.andExpect(model().attributeExists("rooms", "users"))
				.andExpect(content().string(containsString("/css/roomly.css")))
				.andExpect(content().string(containsString("search-panel")))
				.andExpect(content().string(containsString("Study Room A")))
				.andExpect(content().string(containsString("Executive Conference Room")))
				.andExpect(content().string(containsString("Staff only")))
				.andExpect(content().string(containsString("Amina")))
				.andExpect(content().string(containsString("Sara")));
	}

	@Test
	void servesRoomlyStylesheet() throws Exception {
		mockMvc.perform(get("/css/roomly.css"))
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith("text/css"))
				.andExpect(content().string(containsString(".room-grid")));
	}

	@Test
	void rootRedirectsToDayPage() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().is3xxRedirection())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/day"));
	}

	@Test
	void dayPageRendersEveryRoomSlotCombinationAsFree() throws Exception {
		mockMvc.perform(get("/day").param("date", "2026-12-15").param("slot", "08:00"))
				.andExpect(status().isOk())
				.andExpect(model().attributeExists("availability"))
				.andExpect(content().string(containsString("08:00 - 09:00")))
				.andExpect(content().string(containsString("19:00 - 20:00")));

		org.springframework.test.web.servlet.MvcResult result = mockMvc.perform(get("/day"))
				.andExpect(status().isOk())
				.andReturn();
		assertThat(result.getResponse().getContentAsString().split("Free", -1)).hasSizeGreaterThanOrEqualTo(73);
	}

	@Test
	void availabilityContainsExactlySixRoomsAndTwelveSlots() {
		BookingService.DayView dayView = bookingService.getDayView(LocalDate.of(2026, 12, 15));

		assertThat(dayView.rooms()).hasSize(6);
		assertThat(dayView.rooms())
				.allSatisfy(room -> assertThat(room.slots()).hasSize(12));
		assertThat(dayView.rooms())
				.flatExtracting(BookingService.RoomAvailability::slots)
				.allSatisfy(slot -> assertThat(slot.state()).isEqualTo("Free"));
	}

	@Test
	void slotsAlreadyStartedTodayAreNotBookable() {
		Clock fixedClock = Clock.fixed(
				Instant.parse("2026-12-15T10:30:00Z"),
				ZoneId.of("UTC"));
		BookingService fixedClockService = new BookingService(
				roomRepository, demoUserRepository, bookingRepository, fixedClock);

		BookingService.RoomAvailability room = fixedClockService.getDayView(LocalDate.of(2026, 12, 15))
				.rooms().getFirst();

		assertThat(room.slots().get(1).bookable()).isFalse();
		assertThat(room.slots().get(2).bookable()).isFalse();
		assertThat(room.slots().get(3).bookable()).isTrue();
	}

	@Test
	void defaultDateAndSlotUseInjectedClock() {
		Clock morning = Clock.fixed(
				Instant.parse("2026-12-15T07:30:00Z"),
				ZoneId.of("UTC"));
		BookingService morningService = new BookingService(null, null, null, morning);

		assertThat(morningService.defaultDate()).isEqualTo(LocalDate.of(2026, 12, 15));
		assertThat(morningService.defaultSlot()).isEqualTo(LocalTime.of(8, 0));

		Clock evening = Clock.fixed(
				Instant.parse("2026-12-15T20:00:00Z"),
				ZoneId.of("UTC"));
		BookingService eveningService = new BookingService(null, null, null, evening);

		assertThat(eveningService.defaultDate()).isEqualTo(LocalDate.of(2026, 12, 16));
		assertThat(eveningService.defaultSlot()).isEqualTo(LocalTime.of(8, 0));
	}

	@Test
	void bookedSlotShowsUserAndPurpose() {
		Room room = roomRepository.findAllByOrderByIdAsc().get(0);
		DemoUser user = demoUserRepository.findAllByOrderByIdAsc().get(0);
		bookingRepository.save(new Booking(
				room,
				user,
				LocalDate.of(2026, 12, 15),
				LocalTime.of(9, 0),
				"Study session"));

		BookingService.DayView dayView = bookingService.getDayView(LocalDate.of(2026, 12, 15));
		BookingService.RoomAvailability roomAvailability = dayView.rooms().get(0);
		BookingService.SlotAvailability bookedSlot = roomAvailability.slots().stream()
				.filter(slot -> slot.slot().start().equals(LocalTime.of(9, 0)))
				.findFirst()
				.orElseThrow();

		assertThat(bookedSlot.state()).isEqualTo("Booked");
		assertThat(bookedSlot.userName()).isEqualTo("Amina");
		assertThat(bookedSlot.purpose()).isEqualTo("Study session");
	}
}
