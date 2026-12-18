package edu.campus.booking.booking;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import edu.campus.booking.room.Role;

@Controller
public class BookingController {

	private final BookingService bookingService;

	public BookingController(BookingService bookingService) {
		this.bookingService = bookingService;
	}

	@GetMapping("/")
	public String home() {
		return "redirect:/day";
	}

	@GetMapping("/day")
	public String day(@RequestParam(required = false) LocalDate date,
			@RequestParam(required = false) String slot,
			@RequestParam(required = false) Long userId,
			@RequestParam(required = false) String duration, Model model) {
		var users = bookingService.getDemoUsers();
		Long selectedUserId = userId != null ? userId : users.getFirst().getId();
		BookingService.DayView dayView = bookingService.getDayView(date, selectedUserId);
		model.addAttribute("rooms", bookingService.getRooms());
		model.addAttribute("users", users);
		model.addAttribute("availability", dayView);
		model.addAttribute("selectedDate", dayView.date());
		model.addAttribute("selectedSlot", slot != null ? slot : dayView.selectedSlot().toString());
		model.addAttribute("selectedUserId", selectedUserId);
		model.addAttribute("selectedDuration", selectedDuration(duration));
		model.addAttribute("selectedUserIsStudent", users.stream()
				.filter(user -> user.getId().equals(selectedUserId))
				.findFirst()
				.map(user -> user.getRole() == Role.STUDENT)
				.orElse(true));
		return "day";
	}

	@PostMapping("/book")
	public String book(@RequestParam(required = false) String roomId,
			@RequestParam(required = false) String userId,
			@RequestParam(required = false) String date,
			@RequestParam(required = false) String startTime,
			@RequestParam(required = false) String duration,
			@RequestParam(required = false) String purpose, RedirectAttributes redirectAttributes) {
		Long parsedUserId = null;
		LocalDate parsedDate = null;
		LocalTime parsedStartTime = null;
		try {
			parsedUserId = parseId(userId, "User");
			Long parsedRoomId = parseId(roomId, "Room");
			parsedDate = parseDate(date);
			parsedStartTime = parseStartTime(startTime);
			int parsedDuration = parseDuration(duration, 1);
			if (parsedDuration == 1) {
				bookingService.createBooking(parsedUserId, parsedRoomId, parsedDate, parsedStartTime, purpose);
			} else {
				bookingService.createMultiSlotBooking(parsedUserId, parsedRoomId, parsedDate,
						parsedStartTime, parsedDuration, purpose);
			}
			redirectAttributes.addFlashAttribute("message", "Booking created successfully.");
			return "redirect:" + dayUrl(parsedDate, parsedUserId);
		} catch (BookingRefusedException exception) {
			redirectAttributes.addFlashAttribute("message", exception.getMessage());
			return "redirect:" + dayUrl(parsedDate, parsedUserId, parsedStartTime);
		}
	}

	@PostMapping("/cancel")
	public String cancel(@RequestParam Long bookingId, @RequestParam Long userId,
			@RequestParam LocalDate date, RedirectAttributes redirectAttributes) {
		try {
			bookingService.cancelBooking(bookingId, userId);
			redirectAttributes.addFlashAttribute("message", "Booking cancelled successfully.");
		} catch (BookingRefusedException exception) {
			redirectAttributes.addFlashAttribute("message", exception.getMessage());
		}
		return "redirect:/day?date=" + date + "&userId=" + userId;
	}

	private Long parseId(String value, String field) {
		if (value == null || value.isBlank()) {
			return null;
		}
		try {
			return Long.valueOf(value);
		} catch (NumberFormatException exception) {
			throw new BookingRefusedException("Invalid " + field + ".");
		}
	}

	private LocalDate parseDate(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		try {
			return LocalDate.parse(value);
		} catch (DateTimeParseException exception) {
			throw new BookingRefusedException("Invalid date.");
		}
	}

	private int selectedDuration(String value) {
		try {
			return parseDuration(value, 1);
		} catch (BookingRefusedException exception) {
			return 1;
		}
	}

	private int parseDuration(String value, int defaultValue) {
		if (value == null || value.isBlank()) {
			return defaultValue;
		}
		try {
			return Integer.parseInt(value);
		} catch (NumberFormatException exception) {
			throw new BookingRefusedException("Invalid duration.");
		}
	}

	private LocalTime parseStartTime(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		try {
			return LocalTime.parse(value);
		} catch (DateTimeParseException exception) {
			throw new BookingRefusedException("Invalid Slot.");
		}
	}

	private String dayUrl(LocalDate date, Long userId) {
		return dayUrl(date, userId, null);
	}

	private String dayUrl(LocalDate date, Long userId, LocalTime startTime) {
		StringBuilder url = new StringBuilder("/day");
		boolean hasQuery = false;
		if (date != null) {
			url.append("?date=").append(date);
			hasQuery = true;
		}
		if (userId != null) {
			url.append(hasQuery ? "&" : "?").append("userId=").append(userId);
			hasQuery = true;
		}
		if (startTime != null) {
			url.append(hasQuery ? "&" : "?").append("slot=").append(startTime);
		}
		return url.toString();
	}
}
