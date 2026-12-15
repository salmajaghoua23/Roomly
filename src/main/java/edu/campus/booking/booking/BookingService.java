package edu.campus.booking.booking;

import java.util.List;

import org.springframework.stereotype.Service;

import edu.campus.booking.room.DemoUser;
import edu.campus.booking.room.DemoUserRepository;
import edu.campus.booking.room.Room;
import edu.campus.booking.room.RoomRepository;

@Service
public class BookingService {

	private final RoomRepository roomRepository;
	private final DemoUserRepository demoUserRepository;

	public BookingService(RoomRepository roomRepository, DemoUserRepository demoUserRepository) {
		this.roomRepository = roomRepository;
		this.demoUserRepository = demoUserRepository;
	}

	public List<Room> getRooms() {
		return roomRepository.findAllByOrderByIdAsc();
	}

	public List<DemoUser> getDemoUsers() {
		return demoUserRepository.findAllByOrderByIdAsc();
	}
}
