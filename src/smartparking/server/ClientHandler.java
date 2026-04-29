package smartparking.server;

import smartparking.common.Request;
import smartparking.common.Response;
import smartparking.server.model.UserDAO;
import smartparking.server.model.SpotDAO;
import smartparking.server.model.VehicleDAO;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Map;

public class ClientHandler implements Runnable {
    private Socket socket;
    private UserDAO userDAO;
    private SpotDAO spotDAO;
    private VehicleDAO vehicleDAO;

    public ClientHandler(Socket socket) {
        this.socket = socket;
        this.userDAO = new UserDAO();
        this.spotDAO = new SpotDAO();
        this.vehicleDAO = new VehicleDAO();
    }

    @Override
    public void run() {
        try (
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
        ) {
            while (true) {
                Request request = (Request) in.readObject();
                Response response = processRequest(request);
                out.writeObject(response);
                out.flush();
            }
        } catch (Exception e) {
            System.out.println("Client disconnected: " + socket.getInetAddress());
        }
    }

    private Response processRequest(Request request) {
        try {
            switch (request.getAction()) {
                case "LOGIN": {
                    Map<String, String> data = (Map<String, String>) request.getData();
                    Object user = userDAO.authenticate(data.get("username"), data.get("password"));
                    if (user != null) {
                        return new Response(true, user, "Login successful");
                    } else {
                        return new Response(false, null, "Invalid credentials");
                    }
                }
                case "GET_ALL_SPOTS": {
                    return new Response(true, spotDAO.getAllSpots(), "Success");
                }
                case "ADD_SPOT": {
                    Map<String, String> data = (Map<String, String>) request.getData();
                    spotDAO.addSpot(data.get("spotNumber"), data.get("status"));
                    return new Response(true, null, "Spot added");
                }
                case "UPDATE_SPOT": {
                    Map<String, String> data = (Map<String, String>) request.getData();
                    spotDAO.updateSpot(Integer.parseInt(data.get("id")), data.get("spotNumber"), data.get("status"));
                    return new Response(true, null, "Spot updated");
                }
                case "DELETE_SPOT": {
                    spotDAO.deleteSpot((Integer) request.getData());
                    return new Response(true, null, "Spot deleted");
                }
                case "GET_AVAILABLE_SPOTS": {
                    return new Response(true, spotDAO.getAvailableSpots(), "Success");
                }
                case "GET_VEHICLES": {
                    return new Response(true, vehicleDAO.getVehiclesByOwner((Integer) request.getData()), "Success");
                }
                case "ADD_VEHICLE": {
                    Map<String, Object> data = (Map<String, Object>) request.getData();
                    vehicleDAO.addVehicle((String) data.get("licensePlate"), (Integer) data.get("ownerId"));
                    return new Response(true, null, "Vehicle added");
                }
                case "UPDATE_VEHICLE": {
                    Map<String, Object> data = (Map<String, Object>) request.getData();
                    vehicleDAO.updateVehicle((Integer) data.get("id"), (String) data.get("licensePlate"), (Integer) data.get("ownerId"));
                    return new Response(true, null, "Vehicle updated");
                }
                case "DELETE_VEHICLE": {
                    Map<String, Integer> data = (Map<String, Integer>) request.getData();
                    vehicleDAO.deleteVehicle(data.get("id"), data.get("ownerId"));
                    return new Response(true, null, "Vehicle deleted");
                }
                case "BOOK_SPOT": {
                    Map<String, Integer> data = (Map<String, Integer>) request.getData();
                    spotDAO.bookSpot(data.get("spotId"), data.get("vehicleId"));
                    return new Response(true, null, "Booking successful");
                }
                case "UPDATE_BOOKING": {
                    Map<String, Integer> data = (Map<String, Integer>) request.getData();
                    spotDAO.updateBooking(data.get("txId"), data.get("newSpotId"));
                    return new Response(true, null, "Booking updated");
                }
                case "GET_ACTIVE_BOOKINGS": {
                    return new Response(true, spotDAO.getActiveBookings((Integer) request.getData()), "Success");
                }
                case "RELEASE_BOOKING": {
                    spotDAO.releaseBooking((Integer) request.getData());
                    return new Response(true, null, "Booking released");
                }
                case "GET_ALL_SPOTS_DATA": {
                    return new Response(true, spotDAO.getAllSpotsData(), "Success");
                }
                default:
                    return new Response(false, null, "Unknown action");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            return new Response(false, null, ex.getMessage());
        }
    }
}
