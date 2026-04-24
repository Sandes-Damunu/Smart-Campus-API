/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcampus.resource;

import com.smartcampus.resource.SensorReadingResource;
import com.smartcampus.dao.MockDatabase;
import com.smartcampus.model.Sensor;
import com.smartcampus.model.Room;
import com.smartcampus.exceptions.LinkedResourceNotFoundException;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import com.smartcampus.exceptions.DataNotFoundException;

@Path("/sensors")
public class SensorResource {
    
    @Path("/{sensorId}/readings")
    public SensorReadingResource getReadingResource(@PathParam("sensorId") String sensorId) {
        // This method DOES NOT have @GET or @POST.
        // Its only job is to return the class that WILL handle the request.
        return new SensorReadingResource(sensorId);
    }

    // 1. FILTERED RETRIEVAL (10 Marks Task)
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Sensor> getSensors(@QueryParam("type") String type) {
        List<Sensor> allSensors = new ArrayList<>(MockDatabase.SENSORS.values());
        
        // If the 'type' parameter is provided (e.g., ?type=CO2), filter the list
        if (type != null && !type.isEmpty()) {
            allSensors.removeIf(s -> !s.getType().equalsIgnoreCase(type));
        }
        
        return allSensors;
    }
    
    @GET
    @Path("/{sensorId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSensorById(@PathParam("sensorId") String sensorId) {
        Sensor sensor = MockDatabase.SENSORS.get(sensorId);
        if (sensor == null) {
            throw new DataNotFoundException("Sensor with ID " + sensorId + " was not found.");
        }
        return Response.ok(sensor).build();
    }

    // 2. SENSOR REGISTRATION & INTEGRITY (10 Marks Task)
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createSensor(Sensor newSensor) {
        // Validation: Ensure the roomId specified actually exists 
        Room room = MockDatabase.ROOMS.get(newSensor.getRoomId());
        
        if (room == null) {
            // Throwing this will be mapped to a 422 error in Part 5 [cite: 155]
            throw new LinkedResourceNotFoundException("Cannot create sensor: Room ID " 
                    + newSensor.getRoomId() + " does not exist.");
        }

        // Save the sensor to the database
        MockDatabase.SENSORS.put(newSensor.getId(), newSensor);
        
        // Linking: Add this sensor ID to the room's sensorIds list
        room.getSensorIds().add(newSensor.getId());

        return Response.status(Response.Status.CREATED).entity(newSensor).build();
    }
}