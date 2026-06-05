package skynet.model;

public class Airport {
    private String code;       // IATA code e.g. "JFK"
    private String name;
    private String city;
    private String country;

    public Airport(String code, String name, String city, String country) {
        this.code = code;
        this.name = name;
        this.city = city;
        this.country = country;
    }

    public String getCode()    { return code; }
    public String getName()    { return name; }
    public String getCity()    { return city; }
    public String getCountry() { return country; }

    @Override
    public String toString() {
        return code + " - " + name + " (" + city + ", " + country + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Airport)) return false;
        return code.equals(((Airport) o).code);
    }

    @Override
    public int hashCode() { return code.hashCode(); }
}
