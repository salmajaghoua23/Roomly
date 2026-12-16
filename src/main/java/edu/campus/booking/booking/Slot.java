package edu.campus.booking.booking;

import java.time.LocalTime;
import java.util.List;

public record Slot(LocalTime start, LocalTime end) {

	public static final List<Slot> ALL = List.of(
			new Slot(LocalTime.of(8, 0), LocalTime.of(9, 0)),
			new Slot(LocalTime.of(9, 0), LocalTime.of(10, 0)),
			new Slot(LocalTime.of(10, 0), LocalTime.of(11, 0)),
			new Slot(LocalTime.of(11, 0), LocalTime.of(12, 0)),
			new Slot(LocalTime.of(12, 0), LocalTime.of(13, 0)),
			new Slot(LocalTime.of(13, 0), LocalTime.of(14, 0)),
			new Slot(LocalTime.of(14, 0), LocalTime.of(15, 0)),
			new Slot(LocalTime.of(15, 0), LocalTime.of(16, 0)),
			new Slot(LocalTime.of(16, 0), LocalTime.of(17, 0)),
			new Slot(LocalTime.of(17, 0), LocalTime.of(18, 0)),
			new Slot(LocalTime.of(18, 0), LocalTime.of(19, 0)),
			new Slot(LocalTime.of(19, 0), LocalTime.of(20, 0))
	);

	public String label() {
		return start + " - " + end;
	}

	public String startLabel() {
		return start.toString();
	}
}
