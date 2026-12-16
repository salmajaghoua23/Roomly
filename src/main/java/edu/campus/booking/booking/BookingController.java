package edu.campus.booking.booking;

import java.time.LocalDate;
import java.time.LocalTime;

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
			@RequestParam(required = false) Long userId, Model model) {
		var users = bookingService.getDemoUsers();
		Long selectedUserId = userId != null ? userId : users.getFirst().getId();
		BookingService.DayView dayView = bookingService.getDayView(date, selectedUserId);
		model.addAttribute("rooms", bookingService.getRooms());
		model.addAttribute("users", users);
		model.addAttribute("availability", dayView);
		model.addAttribute("selectedDate", dayView.date());
		model.addAttribute("selectedSlot", slot != null ? slot : dayView.selectedSlot().toString());
		model.addAttribute("selectedUserId", selectedUserId);
		model.addAttribute("selectedUserIsStudent", users.stream()
				.filter(user -> user.getId().equals(selectedUserId))
				.findFirst()
				.map(user -> user.getRole() == Role.STUDENT)
				.orElse(true));
		return "day";
	}

	@PostMapping("/book")
	public String book(@RequestParam Long roomId, @RequestParam Long userId,
			@RequestParam LocalDate date, @RequestParam LocalTime startTime,
			@RequestParam(required = false) String purpose, RedirectAttributes redirectAttributes) {
		try {
			bookingService.createBooking(userId, roomId, date, startTime, purpose);
			redirectAttributes.addFlashAttribute("message", "Booking created successfully.");
		} catch (BookingRefusedException exception) {
			redirectAttributes.addFlashAttribute("message", exception.getMessage());
		}
		return "redirect:/day?date=" + date + "&userId=" + userId;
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
}
