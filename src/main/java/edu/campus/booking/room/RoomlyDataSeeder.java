package edu.campus.booking.room;

import java.util.List;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class RoomlyDataSeeder implements ApplicationRunner {

	private final RoomRepository roomRepository;
	private final DemoUserRepository demoUserRepository;

	public RoomlyDataSeeder(RoomRepository roomRepository, DemoUserRepository demoUserRepository) {
		this.roomRepository = roomRepository;
		this.demoUserRepository = demoUserRepository;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (roomRepository.count() == 0) {
			roomRepository.saveAll(List.of(
					new Room("Study Room A", "Building A · Floor 1", 4, false),
					new Room("Study Room B", "Building C · Floor 2", 6, false),
					new Room("Lecture Hall 1", "Building B · Floor 1", 80, false),
					new Room("Seminar Room", "Building A · Floor 3", 12, false),
					new Room("Faculty Meeting Room", "Building D · Floor 2", 10, true),
					new Room("Executive Conference Room", "Administration · Floor 1", 16, true)
			));
		}

		if (demoUserRepository.count() == 0) {
			demoUserRepository.saveAll(List.of(
					new DemoUser("Amina", Role.STUDENT),
					new DemoUser("Youssef", Role.STUDENT),
					new DemoUser("Sara", Role.STAFF),
					new DemoUser("Mehdi", Role.STAFF)
			));
		}
	}
}
