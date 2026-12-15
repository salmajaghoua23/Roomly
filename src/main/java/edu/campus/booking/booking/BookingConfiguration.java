package edu.campus.booking.booking;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BookingConfiguration {

	@Bean
	public Clock clock() {
		return Clock.systemDefaultZone();
	}
}
