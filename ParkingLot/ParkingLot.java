package SystemDesign.ParkingLot;

import java.util.*;

enum VehicleType {
    BIKE, CAR, BUS
}
enum SpotType  {
    SINGLE,COMPACT,LARGE
}
class Vehicle {
    String noPlate;
    VehicleType type;
    Vehicle(String noPlate, VehicleType type) {
        this.noPlate = noPlate;
        this.type = type;
    }
}

class ParkingSpot {
    String id;
    SpotType type;;
    boolean isOccupied;
    Vehicle vehicle;
    boolean isAvailable() {
        return !isOccupied;
    }
    void assignVehicle(Vehicle v) {
        this.vehicle = v;
        this.isOccupied = true;
    }
    void removeVehicle() {
        this.vehicle = null;
        this.isOccupied = false;
    }
}
class Row {
    int rowNo;
    List<ParkingSpot> spots;
    ParkingSpot findAvailableSpot(Vehicle v) {
        for(ParkingSpot spot: spots) {
            if(spot.isAvailable() && canFit(v, spot)) {
                return spot;
            }
        }
        return null;
    }
    List<ParkingSpot> findConsecutiveSpots(int count) {
        for(int i=0;i<=spots.size()-count;i++) {
            List<ParkingSpot> temp=new java.util.ArrayList<>();
            boolean valid=true;
            for(int j=i;j<i+count;j++) {
                ParkingSpot spot=spots.get(j);
                if(!spot.isAvailable() || spot.type!=SpotType.LARGE) {
                    valid=false;
                    break;
                }
                temp.add(spot);
            }
            if(valid) return temp;
        }
        return null;
    }
    boolean canFit(Vehicle v, ParkingSpot spot) {
        if(v.type == VehicleType.BIKE) return true;
        if(v.type == VehicleType.CAR)
            return spot.type == SpotType.COMPACT || spot.type == SpotType.LARGE;
        return false;
    }
}
class Floor {
    int floorNo;
    List<Row> rows;
    List<ParkingSpot> findAvailableSpots(Vehicle v) {
        for(Row row : rows) {
            if(v.type == VehicleType.BUS) {
                List<ParkingSpot> spots = row.findConsecutiveSpots(5);
                if(spots != null) {
                    return spots;
                }
            }
            else {
                ParkingSpot spot = row.findAvailableSpot(v);
                if(spot != null) {
                    return Arrays.asList(spot);
                }
            }
        }
        return null;
    }
}
class Ticket {
    String ticketId;
    Vehicle vehicle;
    List<ParkingSpot> spots;
    long entryTime;
    long exitTime;

    Ticket(String ticketId, Vehicle vehicle, List<ParkingSpot> spots, long entryTime) {
        this.ticketId = ticketId;
        this.vehicle = vehicle;
        this.spots = spots;
        this.entryTime = entryTime;
    }
}
class Payment {
    Ticket ticket;
    double amount;
    String status;
    Payment(Ticket ticket) {
        this.ticket = ticket;
    }
    double calculateAmount() {
        long duration = ticket.exitTime - ticket.entryTime;
        double hours = duration / (1000.0 * 60 * 60);
        if(ticket.vehicle.type == VehicleType.BIKE) {
            amount = hours * 10;
        } else if(ticket.vehicle.type == VehicleType.CAR) {
            amount = hours * 20;
        } else {
            amount = hours * 50;
        }

        return amount;
    }
    void processPayment() {
        status = "PAID";
        System.out.println("Payment done: " + amount);
    }
}
class ParkingLot {
    private static ParkingLot instance;
    List<Floor> floors;
    Map<String, Ticket> activeTickets = new HashMap<>();
    private ParkingLot() {}
    static ParkingLot getInstance() {
        if(instance == null) {
            instance = new ParkingLot();
        }
        return instance;
    }
    String generateTicketId(Floor floor, Row row, ParkingSpot spot) {
        return "F" + floor.floorNo + "-R" + row.rowNo + "-S" + spot.id;
    }
    Ticket parkVehicle(Vehicle v) {
        for(Floor floor : floors) {
            for(Row row : floor.rows) {
                List<ParkingSpot> spots;
                if(v.type == VehicleType.BUS) {
                    spots = row.findConsecutiveSpots(5);
                } else {
                    ParkingSpot spot = row.findAvailableSpot(v);
                    spots = (spot == null) ? null : Arrays.asList(spot);
                }
                if(spots != null) {
                    for(ParkingSpot s : spots) {
                        s.assignVehicle(v);
                    }
                    ParkingSpot firstSpot = spots.get(0);
                    String ticketId = generateTicketId(floor, row, firstSpot);
                    Ticket ticket = new Ticket(ticketId, v, spots, System.currentTimeMillis());
                    activeTickets.put(ticketId, ticket);
                    return ticket;
                }
            }
        }
        return null;
    }
    void exitVehicle(String ticketId) {
        Ticket ticket = activeTickets.get(ticketId);
        if(ticket == null) {
            System.out.println("Invalid ticket");
            return;
        }
        ticket.exitTime = System.currentTimeMillis();
        Payment payment = new Payment(ticket);
        payment.calculateAmount();
        payment.processPayment();
        for(ParkingSpot s : ticket.spots) {
            s.removeVehicle();
        }
        activeTickets.remove(ticketId);
    }
}