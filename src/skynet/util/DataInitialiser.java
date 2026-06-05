package skynet.util;

import skynet.ds.*;
import skynet.model.*;

/**
 * Seeds the system with sample global airports, flights and passengers.
 */
public class DataInitialiser {

    public static Airport[] createAirports() {
        return new Airport[]{
            new Airport("JFK", "John F. Kennedy International", "New York",     "USA"),
            new Airport("LHR", "Heathrow Airport",              "London",       "UK"),
            new Airport("DXB", "Dubai International",           "Dubai",        "UAE"),
            new Airport("SIN", "Changi Airport",                "Singapore",    "Singapore"),
            new Airport("NRT", "Narita International",          "Tokyo",        "Japan"),
            new Airport("CDG", "Charles de Gaulle",             "Paris",        "France"),
            new Airport("FRA", "Frankfurt Airport",             "Frankfurt",    "Germany"),
            new Airport("SYD", "Kingsford Smith International", "Sydney",       "Australia"),
            new Airport("HKG", "Hong Kong International",       "Hong Kong",    "China"),
            new Airport("IST", "Istanbul Airport",              "Istanbul",     "Turkey"),
        };
    }

    public static void populateGraph(FlightGraph graph, Airport[] airports) {
        // Map for easy lookup
        java.util.Map<String, Airport> map = new java.util.HashMap<>();
        for (Airport a : airports) { graph.addVertex(a); map.put(a.getCode(), a); }

        Airport JFK = map.get("JFK"), LHR = map.get("LHR"), DXB = map.get("DXB"),
                SIN = map.get("SIN"), NRT = map.get("NRT"), CDG = map.get("CDG"),
                FRA = map.get("FRA"), SYD = map.get("SYD"), HKG = map.get("HKG"),
                IST = map.get("IST");

        // (from, to, cost$, flightNo)
        addBoth(graph, JFK, LHR,  650,  "BA175",  "BA176");
        addBoth(graph, JFK, CDG,  720,  "AF007",  "AF006");
        addBoth(graph, JFK, FRA,  680,  "LH400",  "LH401");
        addBoth(graph, LHR, DXB,  550,  "EK002",  "EK003");
        addBoth(graph, LHR, SIN,  890,  "SQ318",  "SQ319");
        addBoth(graph, LHR, FRA,  150,  "LH902",  "LH903");
        addBoth(graph, CDG, DXB,  600,  "EK073",  "EK074");
        addBoth(graph, CDG, IST,  250,  "TK1827", "TK1828");
        addBoth(graph, FRA, DXB,  520,  "EK048",  "EK049");
        addBoth(graph, FRA, IST,  280,  "TK1633", "TK1634");
        addBoth(graph, DXB, SIN,  480,  "SQ495",  "SQ496");
        addBoth(graph, DXB, NRT, 1100,  "EK319",  "EK318");
        addBoth(graph, DXB, HKG,  620,  "CX763",  "CX764");
        addBoth(graph, SIN, NRT,  700,  "SQ637",  "SQ638");
        addBoth(graph, SIN, SYD,  500,  "QF7",    "QF8");
        addBoth(graph, SIN, HKG,  250,  "CX710",  "CX711");
        addBoth(graph, NRT, HKG,  380,  "CX543",  "CX544");
        addBoth(graph, IST, DXB,  350,  "TK760",  "TK761");
        addBoth(graph, HKG, SYD,  750,  "QF127",  "QF128");
    }

    private static void addBoth(FlightGraph g, Airport a, Airport b,
                                 double cost, String f1, String f2) {
        g.addEdge(a, b, cost, f1);
        g.addEdge(b, a, cost, f2);
    }

    public static java.util.List<Flight> createFlights(Airport[] airports) {
        java.util.Map<String, Airport> map = new java.util.HashMap<>();
        for (Airport a : airports) map.put(a.getCode(), a);

        java.util.List<Flight> flights = new java.util.ArrayList<>();
        flights.add(new Flight("BA175", map.get("JFK"), map.get("LHR"), 650, 5539, 420, "09:00", 8.2));
        flights.add(new Flight("AF007", map.get("JFK"), map.get("CDG"), 720, 5836, 450, "07:30", 7.9));
        flights.add(new Flight("LH400", map.get("JFK"), map.get("FRA"), 680, 6197, 480, "16:00", 7.5));
        flights.add(new Flight("EK002", map.get("LHR"), map.get("DXB"), 550, 5479, 390, "08:15", 9.1));
        flights.add(new Flight("SQ318", map.get("LHR"), map.get("SIN"), 890, 10841, 780, "22:00", 8.8));
        flights.add(new Flight("EK048", map.get("FRA"), map.get("DXB"), 520, 4828, 360, "13:30", 9.3));
        flights.add(new Flight("SQ495", map.get("DXB"), map.get("SIN"), 480, 5840, 420, "02:30", 8.6));
        flights.add(new Flight("EK319", map.get("DXB"), map.get("NRT"), 1100, 7960, 580, "05:00", 8.0));
        flights.add(new Flight("QF7",   map.get("SIN"), map.get("SYD"), 500, 6307, 450, "18:45", 8.4));
        flights.add(new Flight("SQ637", map.get("SIN"), map.get("NRT"), 700, 5322, 400, "00:10", 8.3));
        flights.add(new Flight("TK1827",map.get("CDG"), map.get("IST"), 250, 2239, 210, "11:00", 9.5));
        flights.add(new Flight("CX710", map.get("SIN"), map.get("HKG"), 250, 2575, 225, "06:30", 9.7));
        flights.add(new Flight("QF127", map.get("HKG"), map.get("SYD"), 750, 7375, 540, "21:30", 8.1));
        return flights;
    }

    public static void populatePNR(PNRHashTable table, MaxHeapPQ<Passenger> checkInQueue) {
        Passenger[] passengers = {
            new Passenger("PNR001","Alice Chen",     "A1234567", Passenger.TicketClass.PLATINUM, "BA175", 2),
            new Passenger("PNR002","Bob Martinez",   "B2345678", Passenger.TicketClass.ECONOMY,  "BA175", 1),
            new Passenger("PNR003","Carla Romano",   "C3456789", Passenger.TicketClass.GOLD,     "EK002", 3),
            new Passenger("PNR004","David Liu",      "D4567890", Passenger.TicketClass.PLATINUM, "SQ318", 2),
            new Passenger("PNR005","Elena Novak",    "E5678901", Passenger.TicketClass.ECONOMY,  "AF007", 1),
            new Passenger("PNR006","Frank Osei",     "F6789012", Passenger.TicketClass.GOLD,     "LH400", 2),
            new Passenger("PNR007","Grace Kim",      "G7890123", Passenger.TicketClass.PLATINUM, "QF7",   1),
            new Passenger("PNR008","Hassan Al-Said", "H8901234", Passenger.TicketClass.ECONOMY,  "EK319", 3),
            new Passenger("PNR009","Ingrid Svensson","I9012345", Passenger.TicketClass.GOLD,     "SQ637", 2),
            new Passenger("PNR010","James Okafor",   "J0123456", Passenger.TicketClass.ECONOMY,  "CX710", 1),
        };
        for (Passenger p : passengers) {
            table.put(p.getPnr(), p);
            checkInQueue.offer(p);
        }
    }

    public static void populateCargoStack(SkyStack<String> stack) {
        String[] items = {"Pallet-A1","Pallet-B2","Cargo-C3","Luggage-D4",
                           "Freight-E5","Parcel-F6","Container-G7"};
        for (String item : items) stack.push(item);
    }

    public static void populateBoardingQueue(SkyQueue<String> queue) {
        String[] names = {"Alice Chen","David Liu","Grace Kim","Bob Martinez",
                           "Frank Osei","Elena Novak","Ingrid Svensson"};
        for (String name : names) queue.enqueue(name);
    }
}
