package edu.campus.booking.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import edu.campus.booking.room.Role;
import edu.campus.booking.room.Room;

@SpringBootTest
@AutoConfigureMockMvc
class BookingWalkingSkeletonTests {

	@Autowired
	private BookingService bookingService;

	@Autowired
	private MockMvc mockMvc;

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
				.andExpect(content().string(containsString("Study Room A")))
				.andExpect(content().string(containsString("Executive Conference Room")))
				.andExpect(content().string(containsString("Staff only")))
				.andExpect(content().string(containsString("Amina")))
				.andExpect(content().string(containsString("Sara")));
	}

	@Test
	void rootRedirectsToDayPage() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().is3xxRedirection())
				.andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl("/day"));
	}
}
