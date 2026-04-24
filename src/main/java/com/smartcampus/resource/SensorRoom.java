/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smartcampus.resource;

import com.smartcampus.dao.MockDatabase;
import com.smartcampus.model.Room;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.List;
import com.smartcampus.exceptions.DataNotFoundException;
import com.smartcampus.exceptions.RoomNotEmptyException;

@Path("/rooms")
public class SensorRoom {

    // GET /api/v1/rooms: List all rooms [cite: 115]
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<Room> getAllRooms() {
        return new ArrayList<>(MockDatabase.ROOMS.values());
    }

    // GET /api/v1/rooms/{roomId}: Fetch specific room metadata [cite: 117]
    @GET
    @Path("/{roomId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getRoom(@PathParam("roomId") String roomId) {
        Room room = MockDatabase.ROOMS.get(roomId);
        if (room == null) {
        throw new DataNotFoundException("Room with ID " + roomId + " was not found.");
        }
        return Response.ok(room).build();
    }

    // POST /api/v1/rooms: Create a new room [cite: 116]
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createRoom(Room room) {
        MockDatabase.ROOMS.put(room.getId(), room);
        return Response.status(Response.Status.CREATED).entity(room).build();
    }

    // DELETE /api/v1/rooms/{roomId}: Delete a room with safety logic [cite: 121]
    @DELETE
    @Path("/{roomId}")
    public Response deleteRoom(@PathParam("roomId") String roomId) {
        Room room = MockDatabase.ROOMS.get(roomId);
        
        // Check if room exists
        if (room == null) {
        throw new DataNotFoundException("Room with ID " + roomId + " was not found.");
        }
        
        // Safety Logic: Room cannot be deleted if it has active sensors [cite: 122]
        if (!room.getSensorIds().isEmpty()) {
        throw new RoomNotEmptyException("Cannot delete room " + roomId + ": it still has active sensors assigned.");
        }

        MockDatabase.ROOMS.remove(roomId);
        return Response.noContent().build();
    }
}