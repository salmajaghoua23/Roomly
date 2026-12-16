package edu.campus.booking.booking;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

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
			@RequestParam(required = false) String slot, Model model) {
		BookingService.DayView dayView = bookingService.getDayView(date);
		model.addAttribute("rooms", bookingService.getRooms());
		model.addAttribute("users", bookingService.getDemoUsers());
		model.addAttribute("availability", dayView);
		model.addAttribute("selectedDate", dayView.date());
		model.addAttribute("selectedSlot", slot != null ? slot : dayView.selectedSlot().toString());
		return "day";
	}
}
