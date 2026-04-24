/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcampus.dao;

import com.smartcampus.model.Room;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Collections;

public class MockDatabase {
    
    // Upgraded to ConcurrentHashMap for thread safety
    public static final Map<String, Room> ROOMS = new ConcurrentHashMap<>();
    public static final Map<String, Sensor> SENSORS = new ConcurrentHashMap<>();
    
    // Wrapped in a synchronized list for thread-safe reading/writing
    public static final Map<String, List<SensorReading>> READINGS = new ConcurrentHashMap<>();

    static {
    // --- Rooms ---
    Room r1 = new Room("LIB-301", "Library Quiet Study", 50, Collections.synchronizedList(new ArrayList<>()));
    Room r2 = new Room("LAB-101", "Computer Science Lab", 30, Collections.synchronizedList(new ArrayList<>()));
    Room r3 = new Room("HALL-A", "Main Lecture Hall", 200, Collections.synchronizedList(new ArrayList<>()));
    ROOMS.put(r1.getId(), r1);
    ROOMS.put(r2.getId(), r2);
    ROOMS.put(r3.getId(), r3);

    // --- Sensors ---
    Sensor s1 = new Sensor("TEMP-001", "Temperature", "ACTIVE", 22.5, "LIB-301");
    Sensor s2 = new Sensor("CO2-001", "CO2", "ACTIVE", 450.0, "LAB-101");
    Sensor s3 = new Sensor("OCC-001", "Occupancy", "MAINTENANCE", 0.0, "HALL-A");
    SENSORS.put(s1.getId(), s1);
    SENSORS.put(s2.getId(), s2);
    SENSORS.put(s3.getId(), s3);

    // --- Link sensors to rooms ---
    r1.getSensorIds().add(s1.getId());
    r2.getSensorIds().add(s2.getId());
    r3.getSensorIds().add(s3.getId());

    // --- Empty reading histories ---
    READINGS.put(s1.getId(), Collections.synchronizedList(new ArrayList<>()));
    READINGS.put(s2.getId(), Collections.synchronizedList(new ArrayList<>()));
    READINGS.put(s3.getId(), Collections.synchronizedList(new ArrayList<>()));
    }
}