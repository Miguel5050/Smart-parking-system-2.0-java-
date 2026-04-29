package smartparking.client.controller;

import smartparking.client.SocketClient;
import smartparking.common.ParkingSpot;
import smartparking.common.Request;
import smartparking.common.Response;
import smartparking.common.Vehicle;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CustomerController {

    public List<Vehicle> getVehicles(int ownerId) throws Exception {
        Request request = new Request("GET_VEHICLES", ownerId);
        Response response = SocketClient.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            return (List<Vehicle>) response.getData();
        }
        throw new Exception(response.getMessage());
    }

    public List<ParkingSpot> getAvailableSpots() throws Exception {
        Request request = new Request("GET_AVAILABLE_SPOTS", null);
        Response response = SocketClient.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            return (List<ParkingSpot>) response.getData();
        }
        throw new Exception(response.getMessage());
    }

    public void addVehicle(String licensePlate, int ownerId) throws Exception {
        Map<String, Object> data = new HashMap<>();
        data.put("licensePlate", licensePlate);
        data.put("ownerId", ownerId);
        Request request = new Request("ADD_VEHICLE", data);
        Response response = SocketClient.getInstance().sendRequest(request);
        if (!response.isSuccess()) throw new Exception(response.getMessage());
    }

    public void updateVehicle(int id, String licensePlate, int ownerId) throws Exception {
        Map<String, Object> data = new HashMap<>();
        data.put("id", id);
        data.put("licensePlate", licensePlate);
        data.put("ownerId", ownerId);
        Request request = new Request("UPDATE_VEHICLE", data);
        Response response = SocketClient.getInstance().sendRequest(request);
        if (!response.isSuccess()) throw new Exception(response.getMessage());
    }

    public void deleteVehicle(int id, int ownerId) throws Exception {
        Map<String, Integer> data = new HashMap<>();
        data.put("id", id);
        data.put("ownerId", ownerId);
        Request request = new Request("DELETE_VEHICLE", data);
        Response response = SocketClient.getInstance().sendRequest(request);
        if (!response.isSuccess()) throw new Exception(response.getMessage());
    }

    public void bookSpot(int spotId, int vehicleId) throws Exception {
        Map<String, Integer> data = new HashMap<>();
        data.put("spotId", spotId);
        data.put("vehicleId", vehicleId);
        Request request = new Request("BOOK_SPOT", data);
        Response response = SocketClient.getInstance().sendRequest(request);
        if (!response.isSuccess()) throw new Exception(response.getMessage());
    }

    public void updateBooking(int txId, int newSpotId) throws Exception {
        Map<String, Integer> data = new HashMap<>();
        data.put("txId", txId);
        data.put("newSpotId", newSpotId);
        Request request = new Request("UPDATE_BOOKING", data);
        Response response = SocketClient.getInstance().sendRequest(request);
        if (!response.isSuccess()) throw new Exception(response.getMessage());
    }

    public List<Map<String, Object>> getActiveBookings(int customerId) throws Exception {
        Request request = new Request("GET_ACTIVE_BOOKINGS", customerId);
        Response response = SocketClient.getInstance().sendRequest(request);
        if (response.isSuccess()) return (List<Map<String, Object>>) response.getData();
        throw new Exception(response.getMessage());
    }

    public void releaseBooking(int txId) throws Exception {
        Request request = new Request("RELEASE_BOOKING", txId);
        Response response = SocketClient.getInstance().sendRequest(request);
        if (!response.isSuccess()) throw new Exception(response.getMessage());
    }
}
