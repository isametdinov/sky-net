package skynet.model;

public class Flight implements Comparable<Flight> {
    private String flightNumber;
    private Airport origin;
    private Airport destination;
    private double cost;
    private double distance;
    private int durationMinutes;
    private String departureTime; // "HH:MM"
    private double fuelEfficiency; // km per litre

    public Flight(String flightNumber, Airport origin, Airport destination,
                  double cost, double distance, int durationMinutes,
                  String departureTime, double fuelEfficiency) {
        this.flightNumber    = flightNumber;
        this.origin          = origin;
        this.destination     = destination;
        this.cost            = cost;
        this.distance        = distance;
        this.durationMinutes = durationMinutes;
        this.departureTime   = departureTime;
        this.fuelEfficiency  = fuelEfficiency;
    }

    public String  getFlightNumber()  { return flightNumber; }
    public Airport getOrigin()        { return origin; }
    public Airport getDestination()   { return destination; }
    public double  getCost()          { return cost; }
    public double  getDistance()      { return distance; }
    public int     getDurationMinutes(){ return durationMinutes; }
    public String  getDepartureTime() { return departureTime; }
    public double  getFuelEfficiency(){ return fuelEfficiency; }

    /** Compare by departure time for sorting */
    @Override
    public int compareTo(Flight other) {
        return this.departureTime.compareTo(other.departureTime);
    }

    @Override
    public String toString() {
        return String.format("%s: %s -> %s | $%.0f | %d min | Dep: %s",
                flightNumber,
                origin.getCode(), destination.getCode(),
                cost, durationMinutes, departureTime);
    }
}
