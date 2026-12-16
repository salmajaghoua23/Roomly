package edu.campus.booking.booking;

public class BookingRefusedException extends RuntimeException {

	static final String DOUBLE_BOOKING_MESSAGE =
			"Double booking refused: the Room or User already has a Booking in this Slot.";

	public BookingRefusedException(String message) {
		super(message);
	}

	public BookingRefusedException(String message, Throwable cause) {
		super(message, cause);
	}
}
