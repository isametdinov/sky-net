package skynet.model;

public class Passenger implements Comparable<Passenger> {

    public enum TicketClass { ECONOMY(1), GOLD(2), PLATINUM(3);
        private final int priority;
        TicketClass(int p){ this.priority = p; }
        public int getPriority(){ return priority; }
    }

    private String pnr;          // Passenger Name Record (unique ID)
    private String name;
    private String passportNumber;
    private TicketClass ticketClass;
    private String flightNumber;
    private int    luggageCount;
    private long   checkInTimestamp; // epoch millis

    public Passenger(String pnr, String name, String passportNumber,
                     TicketClass ticketClass, String flightNumber, int luggageCount) {
        this.pnr              = pnr;
        this.name             = name;
        this.passportNumber   = passportNumber;
        this.ticketClass      = ticketClass;
        this.flightNumber     = flightNumber;
        this.luggageCount     = luggageCount;
        this.checkInTimestamp = System.currentTimeMillis();
    }

    public String      getPnr()             { return pnr; }
    public String      getName()            { return name; }
    public String      getPassportNumber()  { return passportNumber; }
    public TicketClass getTicketClass()     { return ticketClass; }
    public String      getFlightNumber()    { return flightNumber; }
    public int         getLuggageCount()    { return luggageCount; }
    public long        getCheckInTimestamp(){ return checkInTimestamp; }

    /**
     * Higher priority = served first (Max-Heap behaviour).
     * Ties broken by earlier check-in time.
     */
    @Override
    public int compareTo(Passenger other) {
        int cmp = Integer.compare(this.ticketClass.getPriority(),
                                  other.ticketClass.getPriority());
        if (cmp != 0) return cmp;
        // Earlier check-in wins (smaller timestamp = higher priority)
        return Long.compare(other.checkInTimestamp, this.checkInTimestamp);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | Flight: %s | Luggage: %d",
                pnr, name, ticketClass, flightNumber, luggageCount);
    }
}
