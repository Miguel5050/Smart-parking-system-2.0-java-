package smartparking.common;

import java.io.Serializable;

public class ParkingSpot implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String spotNumber;
    private String status;

    public ParkingSpot(int id, String spotNumber, String status) {
        this.id = id;
        this.spotNumber = spotNumber;
        this.status = status;
    }

    public int getId() { return id; }
    public String getSpotNumber() { return spotNumber; }
    public String getStatus() { return status; }
}
