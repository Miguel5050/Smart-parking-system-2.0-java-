package smartparking.common;

import java.io.Serializable;

public class Vehicle implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private String licensePlate;
    private int ownerId;

    public Vehicle(int id, String licensePlate, int ownerId) {
        this.id = id;
        this.licensePlate = licensePlate;
        this.ownerId = ownerId;
    }

    public int getId() { return id; }
    public String getLicensePlate() { return licensePlate; }
    public int getOwnerId() { return ownerId; }
}
