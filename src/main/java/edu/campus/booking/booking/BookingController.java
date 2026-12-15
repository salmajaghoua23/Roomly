package edu.campus.booking.booking;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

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
	public String day(Model model) {
		model.addAttribute("rooms", bookingService.getRooms());
		model.addAttribute("users", bookingService.getDemoUsers());
		return "day";
	}
}
