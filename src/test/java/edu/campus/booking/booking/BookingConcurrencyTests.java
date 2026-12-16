package edu.campus.booking.booking;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import edu.campus.booking.room.DemoUser;
import edu.campus.booking.room.DemoUserRepository;
import edu.campus.booking.room.Room;
import edu.campus.booking.room.RoomRepository;

@SpringBootTest
@AutoConfigureMockMvc
class BookingConcurrencyTests {

	@Autowired
	private BookingService bookingService;

	@Autowired
	private BookingRepository bookingRepository;

	@Autowired
	private DemoUserRepository demoUserRepository;

	@Autowired
	private RoomRepository roomRepository;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@Autowired
	private MockMvc mockMvc;

	@BeforeEach
	void clearBookings() {
		bookingRepository.deleteAll();
	}

	@Test
	void databaseEnforcesBothUniqueBookingConstraints() {
		DemoUser firstUser = bookingService.getDemoUsers().getFirst();
		DemoUser secondUser = bookingService.getDemoUsers().get(1);
		Room firstRoom = bookingService.getRooms().getFirst();
		Room secondRoom = bookingService.getRooms().get(1);
		LocalDate date = LocalDate.now().plusDays(1);
		LocalTime time = LocalTime.of(9, 0);

		bookingRepository.saveAndFlush(new Booking(firstRoom, firstUser, date, time, null));
		assertThatThrownBy(() -> bookingRepository.saveAndFlush(
				new Booking(firstRoom, secondUser, date, time, null)))
				.isInstanceOf(DataIntegrityViolationException.class);

		bookingRepository.deleteAll();
		bookingRepository.saveAndFlush(new Booking(firstRoom, firstUser, date, time, null));
		assertThatThrownBy(() -> bookingRepository.saveAndFlush(
				new Booking(secondRoom, firstUser, date, time, null)))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void concurrentBookingsProduceOneSuccessAndOneClearRefusal() throws Exception {
		DemoUser user = bookingService.getDemoUsers().getFirst();
		Room room = bookingService.getRooms().getFirst();
		LocalDate date = LocalDate.now().plusDays(1);
		LocalTime time = LocalTime.of(9, 0);
		CountDownLatch bothPrechecksComplete = new CountDownLatch(2);
		BookingRepository coordinatedRepository = repositoryWithPrecheckBarrier(bothPrechecksComplete);
		BookingService concurrentService = new BookingService(
				roomRepository, demoUserRepository, coordinatedRepository, java.time.Clock.systemDefaultZone());
		ExecutorService executor = Executors.newFixedThreadPool(2);
		TransactionTemplate transactions = new TransactionTemplate(transactionManager);

		try {
			Future<Booking> firstAttempt = executor.submit(() ->
					transactions.execute(status -> concurrentService.createBooking(
							user.getId(), room.getId(), date, time, null)));
			Future<Booking> secondAttempt = executor.submit(() ->
					transactions.execute(status -> concurrentService.createBooking(
							user.getId(), room.getId(), date, time, null)));

			int successfulBookings = 0;
			for (Future<Booking> attempt : List.of(firstAttempt, secondAttempt)) {
				try {
					assertThat(attempt.get(15, TimeUnit.SECONDS)).isNotNull();
					successfulBookings++;
				} catch (ExecutionException exception) {
					assertThat(exception.getCause())
							.isInstanceOf(BookingRefusedException.class)
							.hasMessage(BookingRefusedException.DOUBLE_BOOKING_MESSAGE);
				}
			}

			assertThat(successfulBookings).isEqualTo(1);
			assertThat(bookingRepository.findByDate(date)).hasSize(1);
		} finally {
			executor.shutdownNow();
			assertThat(executor.awaitTermination(10, TimeUnit.SECONDS)).isTrue();
		}
	}

	@Test
	void bookingFormShowsClearDoubleBookingRefusal() throws Exception {
		DemoUser author = bookingService.getDemoUsers().getFirst();
		DemoUser anotherUser = bookingService.getDemoUsers().get(1);
		Room room = bookingService.getRooms().getFirst();
		LocalDate date = LocalDate.now().plusDays(1);
		bookingService.createBooking(author.getId(), room.getId(), date, LocalTime.of(9, 0), null);

		MvcResult result = mockMvc.perform(post("/book")
						.param("roomId", room.getId().toString())
						.param("userId", anotherUser.getId().toString())
						.param("date", date.toString())
						.param("startTime", "09:00"))
				.andExpect(status().is3xxRedirection())
				.andExpect(flash().attribute("message", BookingRefusedException.DOUBLE_BOOKING_MESSAGE))
				.andReturn();

		assertThat(bookingRepository.findByDate(date)).hasSize(1);
		mockMvc.perform(get("/day").flashAttrs(result.getFlashMap()))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString(BookingRefusedException.DOUBLE_BOOKING_MESSAGE)));
	}

	private BookingRepository repositoryWithPrecheckBarrier(CountDownLatch bothPrechecksComplete) {
		return (BookingRepository) Proxy.newProxyInstance(
				BookingRepository.class.getClassLoader(),
				new Class<?>[] { BookingRepository.class },
				(proxy, method, arguments) -> {
					try {
						Object result = method.invoke(bookingRepository, arguments);
						if (method.getName().equals("existsByUserIdAndDateAndStartTime")) {
							bothPrechecksComplete.countDown();
							if (!bothPrechecksComplete.await(10, TimeUnit.SECONDS)) {
								throw new IllegalStateException("Concurrent booking prechecks did not synchronize.");
							}
						}
						return result;
					} catch (InvocationTargetException exception) {
						throw exception.getCause();
					}
				});
	}
}
