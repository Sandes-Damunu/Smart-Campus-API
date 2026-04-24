/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcampus.resource;

import com.smartcampus.dao.MockDatabase;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.SensorReading;
import com.smartcampus.exceptions.SensorUnavailableException;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import com.smartcampus.exceptions.DataNotFoundException;

public class SensorReadingResource {

    private String sensorId;

    // Constructor to pass the context from the parent resource
    public SensorReadingResource(String sensorId) {
        this.sensorId = sensorId;
    }

    // 1. GET ALL READINGS FOR THIS SENSOR [cite: 145]
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<SensorReading> getReadings() {
        return MockDatabase.READINGS.getOrDefault(sensorId, new ArrayList<>());
    }

    // 2. POST NEW READING [cite: 145]
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addReading(SensorReading reading) {
        Sensor sensor = MockDatabase.SENSORS.get(sensorId);
        
        // Validation: Ensure the sensor exists
        if (sensor == null) {
        throw new DataNotFoundException("Sensor with ID " + sensorId + " was not found.");
        }
        // State Constraint (Task 5.3): Block readings if in MAINTENANCE [cite: 159, 160]
        if ("MAINTENANCE".equalsIgnoreCase(sensor.getStatus())) {
            throw new SensorUnavailableException("Sensor " + sensorId + " is under maintenance and cannot accept readings.");
        }

        // Auto-generate metadata as requested in Task 5.3 logic
        reading.setId(UUID.randomUUID().toString());
        reading.setTimestamp(System.currentTimeMillis());

        // Store the reading in the history [cite: 145]
        MockDatabase.READINGS.computeIfAbsent(sensorId, k -> new ArrayList<>()).add(reading);

        // CRITICAL REQUIREMENT (Task 4.2): Update parent sensor's currentValue [cite: 146]
        sensor.setCurrentValue(reading.getValue());

        return Response.status(Response.Status.CREATED).entity(reading).build();
    }
}