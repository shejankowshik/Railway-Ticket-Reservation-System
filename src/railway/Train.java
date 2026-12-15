package railway;

import java.util.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

/** A train with a fixed 200-seat layout and fares for each route section. */
public class Train {
    private String id, name, source, destination, departure, arrival;
    private boolean active = true;
    private final List<String> intermediateStations = new ArrayList<>();
    private final List<String> intermediateStationTimes = new ArrayList<>();
    private final List<Double> acSegmentFares = new ArrayList<>();
    private final List<Double> nonAcSegmentFares = new ArrayList<>();
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);

    /** Compatibility constructor for older callers and TXT data. */
    public Train(String id, String name, String source, String destination,
                 String departure, String arrival, int ignoredSeats, double fare, String ignoredCoach) {
        this(id, name, source, destination, departure, arrival, fare,
                Arrays.asList("Station 1", "Station 2"));
    }

    /** Compatibility constructor: applies the old flat fare to each route section. */
    public Train(String id, String name, String source, String destination,
                 String departure, String arrival, double fare, List<String> stations) {
        this(id, name, source, destination, departure, arrival, stations,
                blankTimes(stations), uniformFares(stations, fare), uniformFares(stations, fare));
    }

    public Train(String id, String name, String source, String destination,
                 String departure, String arrival, List<String> stations,
                 List<Double> acFares, List<Double> nonAcFares) {
        this(id, name, source, destination, departure, arrival, stations,
                blankTimes(stations), acFares, nonAcFares);
    }

    public Train(String id, String name, String source, String destination,
                 String departure, String arrival, List<String> stations,
                 List<String> stationTimes, List<Double> acFares, List<Double> nonAcFares) {
        this.id = require(id, "Train ID");
        this.name = require(name, "Train name");
        this.source = require(source, "Source");
        this.destination = require(destination, "Destination");
        if (this.source.equalsIgnoreCase(this.destination))
            throw new IllegalArgumentException("Source and destination must differ.");
        this.departure = require(departure, "Departure time");
        this.arrival = require(arrival, "Arrival time");
        setIntermediateStations(stations);
        setIntermediateStationTimes(stationTimes);
        setSegmentFares(acFares, nonAcFares);
    }

    private static List<String> blankTimes(List<String> stations) {
        if (stations == null) throw new IllegalArgumentException("Add 2 or 3 intermediate stations.");
        return new ArrayList<>(Collections.nCopies(stations.size(), ""));
    }

    private static List<Double> uniformFares(List<String> stations, double fare) {
        if (stations == null) throw new IllegalArgumentException("Add 2 or 3 intermediate stations.");
        List<Double> result = new ArrayList<>();
        double sectionFare = fare / (stations.size() + 1);
        for (int i = 0; i < stations.size() + 1; i++) result.add(sectionFare);
        return result;
    }

    private static String require(String value, String label) {
        if (value == null || value.trim().isEmpty())
            throw new IllegalArgumentException(label + " cannot be empty.");
        return value.trim();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public String getDeparture() { return departure; }
    public String getArrival() { return arrival; }
    public int getTotalSeats() { return 200; }
    public boolean isActive() { return active; }
    public void setActive(boolean value) { active = value; }
    public List<String> getIntermediateStations() { return new ArrayList<>(intermediateStations); }
    public List<String> getIntermediateStationTimes() { return new ArrayList<>(intermediateStationTimes); }
    public List<Double> getAcSegmentFares() { return new ArrayList<>(acSegmentFares); }
    public List<Double> getNonAcSegmentFares() { return new ArrayList<>(nonAcSegmentFares); }

    /** Legacy summary getter: returns the full-route AC fare. */
    public double getFare() { return sum(acSegmentFares); }
    public double getFare(String from, String to, String coachType) {
        int start = stationIndex(from), end = stationIndex(to);
        if (start < 0 || end <= start)
            throw new IllegalArgumentException("Choose two stations in forward order on this train's route.");
        List<Double> fares = coachType != null && coachType.equalsIgnoreCase("AC")
                ? acSegmentFares : nonAcSegmentFares;
        double total = 0;
        for (int i = start; i < end; i++) total += fares.get(i);
        return total;
    }
    public double getFare(String coachType) {
        return sum(coachType != null && coachType.equalsIgnoreCase("AC")
                ? acSegmentFares : nonAcSegmentFares);
    }

    public String getCoachType() { return "AC + Non-AC"; }

    public List<String> getRouteStations() {
        List<String> route = new ArrayList<>();
        route.add(source); route.addAll(intermediateStations); route.add(destination);
        return route;
    }

    public String getRouteText() { return String.join(" → ", getRouteStations()); }

    public String getRouteTimeText() {
        List<String> stops = getRouteStations();
        List<String> values = new ArrayList<>();
        values.add(stops.get(0) + " (" + departure + ")");
        for (int i = 0; i < intermediateStations.size(); i++) {
            String time = intermediateStationTimes.get(i).isEmpty() ? "time not set" : intermediateStationTimes.get(i);
            values.add(intermediateStations.get(i) + " (" + time + ")");
        }
        values.add(destination + " (" + arrival + ")");
        return String.join(" → ", values);
    }

    public String getTimeAtStation(String station) {
        if (station == null) return "";
        if (source.equalsIgnoreCase(station.trim())) return departure;
        if (destination.equalsIgnoreCase(station.trim())) return arrival;
        for (int i = 0; i < intermediateStations.size(); i++)
            if (intermediateStations.get(i).equalsIgnoreCase(station.trim())) return intermediateStationTimes.get(i);
        return "";
    }

    public boolean servesSegment(String from, String to) {
        int start = stationIndex(from), end = stationIndex(to);
        return start >= 0 && end > start;
    }

    public boolean segmentsOverlap(String fromA, String toA, String fromB, String toB) {
        int startA = stationIndex(fromA), endA = stationIndex(toA);
        int startB = stationIndex(fromB), endB = stationIndex(toB);
        if (startA < 0 || endA <= startA || startB < 0 || endB <= startB) return true;
        return Math.max(startA, startB) < Math.min(endA, endB);
    }

    private int stationIndex(String station) {
        if (station == null) return -1;
        List<String> route = getRouteStations();
        for (int i = 0; i < route.size(); i++)
            if (route.get(i).equalsIgnoreCase(station.trim())) return i;
        return -1;
    }

    public void setIntermediateStations(List<String> stations) {
        if (stations == null || stations.size() < 2 || stations.size() > 3)
            throw new IllegalArgumentException("Add 2 or 3 intermediate stations.");
        List<String> validated = new ArrayList<>();
        Set<String> unique = new HashSet<>();
        unique.add(source.toLowerCase(Locale.ROOT));
        unique.add(destination.toLowerCase(Locale.ROOT));
        for (String station : stations) {
            String value = require(station, "Station");
            if (!unique.add(value.toLowerCase(Locale.ROOT)))
                throw new IllegalArgumentException("Stations on a route must be unique: " + value);
            validated.add(value);
        }
        intermediateStations.clear();
        intermediateStations.addAll(validated);
    }

    public void setIntermediateStationTimes(List<String> times) {
        if (times == null || times.size() != intermediateStations.size())
            throw new IllegalArgumentException("Enter one time for each intermediate station.");
        List<String> validated = new ArrayList<>();
        boolean anySet = false, anyBlank = false;
        for (String value : times) {
            String time = value == null ? "" : value.trim();
            if (time.isEmpty()) {
                anyBlank = true;
            } else {
                try { LocalTime.parse(time, TIME_FORMAT); }
                catch (Exception ex) { throw new IllegalArgumentException("Station times must use 24-hour HH:mm format."); }
                anySet = true;
            }
            validated.add(time);
        }
        if (anySet && anyBlank)
            throw new IllegalArgumentException("Enter a time for every intermediate station.");
        if (anySet) validateTimeOrder(validated);
        intermediateStationTimes.clear();
        intermediateStationTimes.addAll(validated);
    }

    private void validateTimeOrder(List<String> stationTimes) {
        List<String> times = new ArrayList<>();
        times.add(departure);
        times.addAll(stationTimes);
        times.add(arrival);
        int previousClockMinute = -1;
        int previousAbsoluteMinute = -1;
        int dayOffset = 0;
        for (String value : times) {
            LocalTime parsed;
            try { parsed = LocalTime.parse(value, TIME_FORMAT); }
            catch (Exception ex) { throw new IllegalArgumentException("Train and station times must use 24-hour HH:mm format."); }
            int minute = parsed.getHour() * 60 + parsed.getMinute();
            if (previousClockMinute >= 0 && minute <= previousClockMinute) dayOffset++;
            if (dayOffset > 1)
                throw new IllegalArgumentException("Station times must follow the train route in order.");
            int absoluteMinute = minute + dayOffset * 24 * 60;
            if (previousAbsoluteMinute >= 0 && absoluteMinute <= previousAbsoluteMinute)
                throw new IllegalArgumentException("Station times must follow the train route in order.");
            previousClockMinute = minute;
            previousAbsoluteMinute = absoluteMinute;
        }
    }

    private void setSegmentFares(List<Double> acFares, List<Double> nonAcFares) {
        int expected = intermediateStations.size() + 1;
        validateFares(acFares, expected, "AC");
        validateFares(nonAcFares, expected, "Non-AC");
        acSegmentFares.clear(); acSegmentFares.addAll(acFares);
        nonAcSegmentFares.clear(); nonAcSegmentFares.addAll(nonAcFares);
    }

    private void validateFares(List<Double> fares, int expected, String label) {
        if (fares == null || fares.size() != expected)
            throw new IllegalArgumentException(label + " fares: enter one amount for each of the " + expected + " route sections.");
        for (Double fare : fares)
            if (fare == null || !Double.isFinite(fare) || fare < 0)
                throw new IllegalArgumentException(label + " fares must be zero or greater.");
    }

    public void update(String name, String source, String destination, String departure,
                       String arrival, int ignoredSeats, double fare, String ignoredCoach) {
        throw new IllegalArgumentException("Use updateRoute to update train details, stations, and fares.");
    }

    public void updateRoute(String name, String source, String destination, String departure,
                            String arrival, double fare, List<String> stations) {
        updateRoute(name, source, destination, departure, arrival, stations, blankTimes(stations),
                uniformFares(stations, fare), uniformFares(stations, fare));
    }

    public void updateRoute(String name, String source, String destination, String departure,
                            String arrival, List<String> stations,
                            List<Double> acFares, List<Double> nonAcFares) {
        updateRoute(name, source, destination, departure, arrival, stations, blankTimes(stations), acFares, nonAcFares);
    }

    public void updateRoute(String name, String source, String destination, String departure,
                            String arrival, List<String> stations, List<String> stationTimes,
                            List<Double> acFares, List<Double> nonAcFares) {
        Train updated = new Train(id, name, source, destination, departure, arrival,
                stations, stationTimes, acFares, nonAcFares);
        this.name = updated.name; this.source = updated.source; this.destination = updated.destination;
        this.departure = updated.departure; this.arrival = updated.arrival;
        this.intermediateStations.clear(); this.intermediateStations.addAll(updated.intermediateStations);
        this.intermediateStationTimes.clear(); this.intermediateStationTimes.addAll(updated.intermediateStationTimes);
        this.acSegmentFares.clear(); this.acSegmentFares.addAll(updated.acSegmentFares);
        this.nonAcSegmentFares.clear(); this.nonAcSegmentFares.addAll(updated.nonAcSegmentFares);
    }

    public String toFileLine() {
        return String.join("|", enc(id), enc(name), enc(source), enc(destination), enc(departure), enc(arrival),
                "200", String.valueOf(getFare()), "AC + Non-AC", String.valueOf(active),
                enc(String.join("~", intermediateStations)),
                enc(joinFares(acSegmentFares)), enc(joinFares(nonAcSegmentFares)),
                enc(String.join("~", intermediateStationTimes)));
    }

    public static Train fromFileLine(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 8) throw new IllegalArgumentException("Invalid train row.");
        List<String> stations = new ArrayList<>();
        if (p.length > 10 && !dec(p[10]).isEmpty())
            stations.addAll(Arrays.asList(dec(p[10]).split("~", -1)));
        else {
            stations.add("Station 1"); stations.add("Station 2");
        }
        double oldFare = Double.parseDouble(p[7]);
        List<Double> ac = uniformFares(stations, oldFare);
        List<Double> nonAc = uniformFares(stations, oldFare);
        List<String> stationTimes = blankTimes(stations);
        if (p.length > 12 && !dec(p[11]).isEmpty() && !dec(p[12]).isEmpty()) {
            ac = parseFares(dec(p[11]));
            nonAc = parseFares(dec(p[12]));
        }
        if (p.length > 13 && !dec(p[13]).isEmpty())
            stationTimes = Arrays.asList(dec(p[13]).split("~", -1));
        Train train = new Train(dec(p[0]), dec(p[1]), dec(p[2]), dec(p[3]), dec(p[4]), dec(p[5]),
                stations, stationTimes, ac, nonAc);
        train.active = p.length <= 9 || Boolean.parseBoolean(p[9]);
        return train;
    }

    private static String joinFares(List<Double> fares) {
        List<String> parts = new ArrayList<>();
        for (Double fare : fares) parts.add(String.valueOf(fare));
        return String.join("~", parts);
    }

    private static List<Double> parseFares(String text) {
        List<Double> fares = new ArrayList<>();
        if (text.isEmpty()) return fares;
        for (String part : text.split("~", -1)) fares.add(Double.parseDouble(part));
        return fares;
    }

    private static double sum(List<Double> values) {
        double result = 0;
        for (double value : values) result += value;
        return result;
    }

    static String enc(String value) {
        return value.replace("%", "%25").replace("|", "%7C")
                .replace("\n", "%0A").replace("~", "%7E");
    }

    static String dec(String value) {
        return value.replace("%0A", "\n").replace("%7C", "|")
                .replace("%7E", "~").replace("%25", "%");
    }
}
