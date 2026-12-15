package edu.campus.booking.prototype;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * PROTOTYPE ONLY - Throwaway prototype.
 * Question answered: "What are two distinct ways of displaying a room's free slots for one day?"
 * - Variant A: Timeline List (Vertical schedule with status indicators and action buttons)
 * - Variant B: Slot Board (Visual grid cards for high-contrast schedule scanning)
 */
@Controller
public class PrototypeRoomSlotsController {

    @GetMapping("/prototype/room-slots")
    public String roomSlots(@RequestParam(defaultValue = "A") String variant,
                            @RequestParam(required = false) String selectedSlot,
                            Model model) {
        // PROTOTYPE ONLY: In-memory mock data for one Room and one day (12 one-hour slots from 08:00 to 20:00)
        var room = new RoomView("Study Room B (204)", "Building C · Floor 2", 6, false, "Whiteboard, 4K Monitor, Power Outlets");
        var dateLabel = "Monday, Dec 14, 2026";
        
        var slots = List.of(
                new SlotView("08:00 - 09:00", "08:00", "09:00", "Free"),
                new SlotView("09:00 - 10:00", "09:00", "10:00", "Booked"),
                new SlotView("10:00 - 11:00", "10:00", "11:00", "Free"),
                new SlotView("11:00 - 12:00", "11:00", "12:00", "Free"),
                new SlotView("12:00 - 13:00", "12:00", "13:00", "Booked"),
                new SlotView("13:00 - 14:00", "13:00", "14:00", "Booked"),
                new SlotView("14:00 - 15:00", "14:00", "15:00", "Free"),
                new SlotView("15:00 - 16:00", "15:00", "16:00", "Free"),
                new SlotView("16:00 - 17:00", "16:00", "17:00", "Booked"),
                new SlotView("17:00 - 18:00", "17:00", "18:00", "Free"),
                new SlotView("18:00 - 19:00", "18:00", "19:00", "Free"),
                new SlotView("19:00 - 20:00", "19:00", "20:00", "Booked")
        );

        long freeCount = slots.stream().filter(s -> "Free".equalsIgnoreCase(s.status())).count();
        long bookedCount = slots.size() - freeCount;

        String safeVariant = "B".equalsIgnoreCase(variant) ? "B" : "A";
        String variantName = safeVariant.equals("A") ? "Timeline List" : "Slot Board Grid";

        String selected = slots.stream()
                .anyMatch(s -> s.label().equals(selectedSlot) && "Free".equalsIgnoreCase(s.status()))
                ? selectedSlot : null;

        model.addAttribute("variant", safeVariant);
        model.addAttribute("variantName", variantName);
        model.addAttribute("room", room);
        model.addAttribute("dateLabel", dateLabel);
        model.addAttribute("slots", slots);
        model.addAttribute("freeCount", freeCount);
        model.addAttribute("bookedCount", bookedCount);
        model.addAttribute("totalCount", slots.size());
        model.addAttribute("selectedSlot", selected);

        return "prototype/room-slots";
    }

    public record RoomView(String name, String location, int capacity, boolean staffOnly, String amenities) {}
    public record SlotView(String label, String startTime, String endTime, String status) {}
}
