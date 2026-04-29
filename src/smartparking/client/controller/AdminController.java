package smartparking.client.controller;

import smartparking.client.SocketClient;
import smartparking.common.ParkingSpot;
import smartparking.common.Request;
import smartparking.common.Response;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminController {

    public List<ParkingSpot> getAllSpots() throws Exception {
        Request request = new Request("GET_ALL_SPOTS", null);
        Response response = SocketClient.getInstance().sendRequest(request);
        if (response.isSuccess()) {
            return (List<ParkingSpot>) response.getData();
        }
        throw new Exception(response.getMessage());
    }

    public void addSpot(String spotNumber, String status) throws Exception {
        Map<String, String> data = new HashMap<>();
        data.put("spotNumber", spotNumber);
        data.put("status", status);
        Request request = new Request("ADD_SPOT", data);
        Response response = SocketClient.getInstance().sendRequest(request);
        if (!response.isSuccess()) throw new Exception(response.getMessage());
    }

    public void updateSpot(int id, String spotNumber, String status) throws Exception {
        Map<String, String> data = new HashMap<>();
        data.put("id", String.valueOf(id));
        data.put("spotNumber", spotNumber);
        data.put("status", status);
        Request request = new Request("UPDATE_SPOT", data);
        Response response = SocketClient.getInstance().sendRequest(request);
        if (!response.isSuccess()) throw new Exception(response.getMessage());
    }

    public void deleteSpot(int id) throws Exception {
        Request request = new Request("DELETE_SPOT", id);
        Response response = SocketClient.getInstance().sendRequest(request);
        if (!response.isSuccess()) throw new Exception(response.getMessage());
    }

    public List<Map<String, Object>> getAllSpotsData() throws Exception {
        Request request = new Request("GET_ALL_SPOTS_DATA", null);
        Response response = SocketClient.getInstance().sendRequest(request);
        if (response.isSuccess()) return (List<Map<String, Object>>) response.getData();
        throw new Exception(response.getMessage());
    }
}
