package edu.campus.booking.room;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "rooms")
public class Room {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String name;

	@Column(nullable = false)
	private String location;

	@Column(nullable = false)
	private int capacity;

	@Column(nullable = false)
	private boolean staffOnly;

	protected Room() {
	}

	public Room(String name, String location, int capacity, boolean staffOnly) {
		this.name = name;
		this.location = location;
		this.capacity = capacity;
		this.staffOnly = staffOnly;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getLocation() {
		return location;
	}

	public int getCapacity() {
		return capacity;
	}

	public boolean isStaffOnly() {
		return staffOnly;
	}
}
