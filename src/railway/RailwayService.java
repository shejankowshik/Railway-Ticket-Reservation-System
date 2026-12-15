package railway;

import java.io.IOException;
import java.time.LocalDate;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

/** Business logic. Swing screens call these methods instead of manipulating files directly. */
public class RailwayService {
    private final FileManager files;
    private final List<Train> trains = new ArrayList<>();
    private final List<Passenger> passengers = new ArrayList<>();
    private final List<TrainSchedule> schedules = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();
    private final Admin admin = new Admin("A001", "System Admin", "admin", "admin123");

    public RailwayService() throws IOException {
        this(Paths.get("data"));
    }

    public RailwayService(Path dataFolder) throws IOException {
        files = new FileManager(dataFolder);
        loadAll();
        seedDemoDataIfNeeded();
    }

    public synchronized Admin getAdmin() { return admin; }
    public synchronized List<Train> getTrains() { return new ArrayList<>(trains); }
    public synchronized List<Passenger> getPassengers() { return new ArrayList<>(passengers); }
    public synchronized List<TrainSchedule> getSchedules() { return new ArrayList<>(schedules); }
    public synchronized List<Reservation> getReservations() { return new ArrayList<>(reservations); }

    private void loadAll() throws IOException {
        loadRows("trains.txt", line -> trains.add(Train.fromFileLine(line)));
        loadRows("passengers.txt", line -> passengers.add(passengerFromLine(line)));
        loadRows("schedules.txt", line -> schedules.add(TrainSchedule.fromFileLine(line)));
        loadRows("reservations.txt", line -> reservations.add(Reservation.fromFileLine(line)));
    }

    private interface RowLoader { void load(String line); }
    private void loadRows(String file, RowLoader loader) throws IOException {
        for (String line : files.readLines(file)) {
            if (line.trim().isEmpty()) continue;
            try { loader.load(line); }
            catch (RuntimeException ex) {
                System.err.println("Skipping invalid row in " + file + ": " + line);
            }
        }
    }

    private Passenger passengerFromLine(String line) {
        String[] p = line.split("\\|", -1);
        return new Passenger(p[0], Train.dec(p[1]), Train.dec(p[2]), Train.dec(p[3]), Train.dec(p[4]));
    }

    private String passengerToLine(Passenger p) {
        return String.join("|", p.getId(), Train.enc(p.getName()), Train.enc(p.getUsername()),
                Train.enc(p.getPassword()), Train.enc(p.getContact()));
    }

    private void seedDemoDataIfNeeded() throws IOException {
        if (trains.isEmpty()) {
            trains.add(new Train("TR101", "Subarna Express", "Dhaka", "Chattogram", "07:00", "13:30",
                    Arrays.asList("Bhairab", "Comilla"), Arrays.asList("08:40", "10:45"),
                    Arrays.asList(200.0, 200.0, 300.0), Arrays.asList(100.0, 100.0, 150.0)));
            trains.add(new Train("TR102", "Mahanagar Express", "Dhaka", "Chattogram", "21:00", "04:30",
                    Arrays.asList("Bhairab", "Comilla"), Arrays.asList("22:30", "01:30"),
                    Arrays.asList(180.0, 180.0, 270.0), Arrays.asList(90.0, 90.0, 135.0)));
            trains.add(new Train("TR103", "Parabat Express", "Dhaka", "Sylhet", "06:30", "13:00",
                    Arrays.asList("Bhairab", "Brahmanbaria"), Arrays.asList("08:00", "09:15"),
                    Arrays.asList(150.0, 120.0, 180.0), Arrays.asList(75.0, 60.0, 90.0)));
            saveTrains();
        }
        if (schedules.isEmpty()) {
            // A sample future schedule. Admin can add more dates from the dashboard.
            String date = LocalDate.now().plusDays(1).toString();
            for (Train t : trains) schedules.add(new TrainSchedule(nextId("SC", schedules), t.getId(), date));
            saveSchedules();
        }
    }

    public synchronized boolean loginAdmin(String username, String password) {
        return admin.getUsername().equals(username) && admin.getPassword().equals(password);
    }

    public synchronized Passenger loginPassenger(String username, String password) {
        for (Passenger p : passengers)
            if (p.getUsername().equalsIgnoreCase(username) && p.getPassword().equals(password)) return p;
        return null;
    }

    public synchronized Passenger registerPassenger(String name, String username, String password, String contact) throws IOException {
        if (name == null || name.trim().isEmpty() || username == null || username.trim().isEmpty()
                || password == null || password.trim().isEmpty()) throw new IllegalArgumentException("Name, username and password are required.");
        for (Passenger p : passengers)
            if (p.getUsername().equalsIgnoreCase(username.trim())) throw new IllegalArgumentException("That username is already registered.");
        Passenger p = new Passenger(nextId("P", passengers), name.trim(), username.trim(), password, contact);
        passengers.add(p);
        savePassengers();
        return p;
    }

    public synchronized void updateProfile(Passenger passenger, String name, String contact, String newPassword) throws IOException {
        passenger.setName(name);
        passenger.setContact(contact);
        if (newPassword != null && !newPassword.trim().isEmpty()) passenger.setPassword(newPassword);
        savePassengers();
    }

    public synchronized void addTrain(Train train) throws IOException {
        if (findTrain(train.getId()) != null) throw new IllegalArgumentException("Train ID already exists.");
        trains.add(train);
        saveTrains();
    }

    public synchronized void updateTrainRoute(String id, String name, String source, String destination, String departure,
                                 String arrival, double fare, List<String> stations) throws IOException {
        Train t = findTrain(id);
        if (t == null) throw new IllegalArgumentException("Train not found.");
        if (!t.isActive()) throw new IllegalArgumentException("Reactivate the train before editing it.");
        t.updateRoute(name, source, destination, departure, arrival, fare, stations);
        saveTrains();
    }

    public synchronized void updateTrainRoute(String id, String name, String source, String destination, String departure,
                                 String arrival, List<String> stations, List<Double> acFares,
                                 List<Double> nonAcFares) throws IOException {
        updateTrainRoute(id, name, source, destination, departure, arrival, stations,
                stations == null ? Collections.emptyList() : Collections.nCopies(stations.size(), ""), acFares, nonAcFares);
    }

    public synchronized void updateTrainRoute(String id, String name, String source, String destination, String departure,
                                 String arrival, List<String> stations, List<String> stationTimes,
                                 List<Double> acFares, List<Double> nonAcFares) throws IOException {
        Train t = findTrain(id);
        if (t == null) throw new IllegalArgumentException("Train not found.");
        if (!t.isActive()) throw new IllegalArgumentException("Reactivate the train before editing it.");
        t.updateRoute(name, source, destination, departure, arrival, stations, stationTimes, acFares, nonAcFares);
        saveTrains();
    }

    public synchronized void deactivateTrain(String id) throws IOException {
        Train t = findTrain(id);
        if (t == null) throw new IllegalArgumentException("Train not found.");
        t.setActive(false);
        saveTrains();
    }

    /**
     * Permanently removes a train and its schedules when no reservation history refers to them.
     * Reservation records are retained, so trains with any booking history must be deactivated instead.
     */
    public synchronized void deleteTrain(String id) throws IOException {
        Train train = findTrain(id);
        if (train == null) throw new IllegalArgumentException("Train not found.");

        Set<String> trainScheduleIds = new HashSet<>();
        List<TrainSchedule> schedulesToRemove = new ArrayList<>();
        for (TrainSchedule schedule : schedules) {
            if (schedule.getTrainId().equalsIgnoreCase(train.getId())) {
                trainScheduleIds.add(schedule.getId());
                schedulesToRemove.add(schedule);
            }
        }

        for (Reservation reservation : reservations) {
            if (trainScheduleIds.contains(reservation.getScheduleId())) {
                throw new IllegalArgumentException(
                        "This train has reservation history and cannot be permanently deleted. Deactivate it instead.");
            }
        }

        int originalTrainIndex = trains.indexOf(train);
        trains.remove(train);
        schedules.removeAll(schedulesToRemove);
        try {
            saveTrains();
            saveSchedules();
        } catch (IOException ex) {
            // Restore in-memory state and attempt to restore both persisted files as well.
            trains.add(Math.max(0, Math.min(originalTrainIndex, trains.size())), train);
            schedules.addAll(schedulesToRemove);
            try {
                saveTrains();
                saveSchedules();
            } catch (IOException rollbackFailure) {
                ex.addSuppressed(rollbackFailure);
            }
            throw ex;
        }
    }

    public synchronized void reactivateTrain(String id) throws IOException {
        Train t = findTrain(id);
        if (t == null) throw new IllegalArgumentException("Train not found.");
        t.setActive(true);
        saveTrains();
    }

    public synchronized void addSchedule(String trainId, String date) throws IOException {
        if (findTrain(trainId) == null || !findTrain(trainId).isActive()) throw new IllegalArgumentException("Select an active train.");
        LocalDate journeyDate;
        try { journeyDate = LocalDate.parse(date); } catch (Exception e) { throw new IllegalArgumentException("Date must use YYYY-MM-DD."); }
        if (journeyDate.isBefore(LocalDate.now())) throw new IllegalArgumentException("Schedules cannot be created in the past.");
        for (TrainSchedule s : schedules)
            if (s.getTrainId().equals(trainId) && s.getDate().equals(date)) throw new IllegalArgumentException("Schedule already exists for this train and date.");
        schedules.add(new TrainSchedule(nextId("SC", schedules), trainId, date));
        saveSchedules();
    }

    // Overloaded method: when coach is omitted, search AC schedules by default.
    public synchronized List<TrainSchedule> searchSchedules(String source, String destination, String date) throws IOException {
        return searchSchedules(source, destination, date, "AC");
    }

    public synchronized List<TrainSchedule> searchSchedules(String source, String destination, String date, String coach) throws IOException {
        LocalDate journeyDate;
        try { journeyDate = LocalDate.parse(date); } catch (Exception e) { throw new IllegalArgumentException("Date must use YYYY-MM-DD."); }
        if (journeyDate.isBefore(LocalDate.now())) throw new IllegalArgumentException("Past dates cannot be booked.");
        List<TrainSchedule> result = new ArrayList<>();
        for (Train t : trains) {
            if (!t.isActive() || !t.servesSegment(source.trim(), destination.trim())) continue;
            TrainSchedule schedule = null;
            for (TrainSchedule existing : schedules)
                if (existing.getTrainId().equals(t.getId()) && existing.getDate().equals(date)) schedule = existing;
            if (schedule == null) {
                schedule = new TrainSchedule(nextId("SC", schedules), t.getId(), date);
                schedules.add(schedule);
                saveSchedules();
            }
            if (availableSeats(schedule, coach, source, destination) > 0) result.add(schedule);
        }
        return result;
    }

    public synchronized int availableSeats(TrainSchedule schedule) { return availableSeats(schedule, "AC"); }

    public synchronized int availableSeats(TrainSchedule schedule, String coachType) {
        Train train = findTrain(schedule.getTrainId());
        return train == null ? 0 : availableSeats(schedule, coachType, train.getSource(), train.getDestination());
    }

    public synchronized int availableSeats(TrainSchedule schedule, String coachType, String from, String to) {
        Set<String> occupied = new HashSet<>();
        for (String seat : seatsForCoach(coachType))
            if (!isSeatAvailable(schedule, seat, from, to)) occupied.add(seat);
        return 100 - occupied.size();
    }

    public List<String> seatsForCoach(String coachType) {
        List<String> seats = new ArrayList<>();
        String prefix = coachType.equalsIgnoreCase("AC") ? "AC" : "NAC";
        for (int coach = 1; coach <= 2; coach++)
            for (int seat = 1; seat <= 50; seat++)
                seats.add(prefix + coach + "-" + String.format("%02d", seat));
        return seats;
    }

    public synchronized boolean isSeatAvailable(TrainSchedule schedule, String seatNumber) {
        Train train = findTrain(schedule.getTrainId());
        return train != null && isSeatAvailable(schedule, seatNumber, train.getSource(), train.getDestination());
    }

    public synchronized boolean isSeatAvailable(TrainSchedule schedule, String seatNumber, String from, String to) {
        Train train = findTrain(schedule.getTrainId());
        if (train == null || !train.servesSegment(from, to)) return false;
        for (Reservation r : reservations)
            if (reservationMatchesTrainDate(r, schedule)
                    && r.getSeatNumber().equalsIgnoreCase(seatNumber)
                    && r.getStatus().equals("CONFIRMED")) {
                // Old rows did not store a segment; treat those reservations as full-route trips.
                if (r.getFromStation().isEmpty() || r.getToStation().isEmpty()
                        || train.segmentsOverlap(from, to, r.getFromStation(), r.getToStation())) return false;
            }
        return true;
    }

    private boolean reservationMatchesTrainDate(Reservation reservation, TrainSchedule schedule) {
        TrainSchedule reservedSchedule = findSchedule(reservation.getScheduleId());
        if (reservedSchedule == null) return reservation.getScheduleId().equals(schedule.getId());
        return reservedSchedule.getTrainId().equals(schedule.getTrainId())
                && reservedSchedule.getDate().equals(schedule.getDate());
    }

    public synchronized Reservation book(Passenger passenger, String scheduleId) throws IOException {
        TrainSchedule s = findSchedule(scheduleId);
        if (s == null) throw new IllegalArgumentException("Schedule not found.");
        for (String seat : seatsForCoach("AC")) if (isSeatAvailable(s, seat)) return book(passenger, scheduleId, seat);
        for (String seat : seatsForCoach("Non-AC")) if (isSeatAvailable(s, seat)) return book(passenger, scheduleId, seat);
        throw new IllegalArgumentException("No seats are available.");
    }

    public synchronized Reservation book(Passenger passenger, String scheduleId, String seatNumber) throws IOException {
        TrainSchedule schedule = findSchedule(scheduleId);
        if (schedule == null) throw new IllegalArgumentException("Schedule not found.");
        Train train = findTrain(schedule.getTrainId());
        if (train == null) throw new IllegalArgumentException("Train not found.");
        return bookSeats(passenger, scheduleId, train.getSource(), train.getDestination(),
                Collections.singletonList(seatNumber)).get(0);
    }

    public synchronized List<Reservation> bookSeats(Passenger passenger, String scheduleId, String from, String to,
                                       List<String> seatNumbers) throws IOException {
        TrainSchedule s = findSchedule(scheduleId);
        if (s == null) throw new IllegalArgumentException("Schedule not found.");
        Train t = findTrain(s.getTrainId());
        if (t == null || !t.isActive()) throw new IllegalArgumentException("This train is not available.");
        if (LocalDate.parse(s.getDate()).isBefore(LocalDate.now())) throw new IllegalArgumentException("Cannot book a journey in the past.");
        if (!t.servesSegment(from, to)) throw new IllegalArgumentException("Select a valid forward journey on this train.");
        if (seatNumbers == null || seatNumbers.isEmpty() || seatNumbers.size() > 4)
            throw new IllegalArgumentException("Select between 1 and 4 seats per booking.");
        Set<String> unique = new HashSet<>();
        List<String> normalizedSeats = new ArrayList<>();
        for (String value : seatNumbers) {
            String seat = value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
            if ((!seatsForCoach("AC").contains(seat) && !seatsForCoach("Non-AC").contains(seat))
                    || !unique.add(seat)) throw new IllegalArgumentException("Invalid or duplicate seat selection.");
            if (!isSeatAvailable(s, seat, from, to))
                throw new IllegalArgumentException("Seat " + seat + " is no longer available for this journey segment.");
            normalizedSeats.add(seat);
        }
        String groupId = nextId("GR", reservations);
        List<Reservation> newReservations = new ArrayList<>();
        for (String seat : normalizedSeats) {
            String coach = seat.startsWith("AC") ? "AC" : "Non-AC";
            double fare = t.getFare(from, to, coach);
            newReservations.add(new Reservation("BK" + String.format("%04d", reservations.size() + newReservations.size() + 1),
                    passenger.getId(), s.getId(), seat, fare, "CONFIRMED", from, to, groupId));
        }
        reservations.addAll(newReservations);
        try {
            saveReservations();
        } catch (IOException ex) {
            reservations.removeAll(newReservations);
            throw ex;
        }
        return newReservations;
    }

    public synchronized void cancelReservation(Passenger passenger, String reservationId) throws IOException {
        Reservation r = findReservation(reservationId);
        if (r == null || !r.getPassengerId().equals(passenger.getId())) throw new IllegalArgumentException("Reservation not found for this passenger.");
        cancelReservation(r);
    }

    public synchronized void cancelReservationByAdmin(String reservationId) throws IOException {
        Reservation r = findReservation(reservationId);
        if (r == null) throw new IllegalArgumentException("Reservation not found.");
        cancelReservation(r);
    }

    private synchronized void cancelReservation(Reservation r) throws IOException {
        if (!r.getStatus().equals("CONFIRMED")) throw new IllegalArgumentException("Only confirmed bookings can be cancelled.");
        TrainSchedule s = findSchedule(r.getScheduleId());
        if (s != null && s.getDate().compareTo(LocalDate.now().toString()) < 0) throw new IllegalArgumentException("Past journeys cannot be cancelled.");
        r.cancel();
        saveReservations();
    }

    public synchronized List<Reservation> reservationsFor(Passenger p) {
        List<Reservation> list = new ArrayList<>();
        for (Reservation r : reservations) if (r.getPassengerId().equals(p.getId())) list.add(r);
        return list;
    }

    public synchronized Train findTrain(String id) {
        for (Train t : trains) if (t.getId().equalsIgnoreCase(id)) return t;
        return null;
    }
    public synchronized TrainSchedule findSchedule(String id) {
        for (TrainSchedule s : schedules) if (s.getId().equalsIgnoreCase(id)) return s;
        return null;
    }
    public synchronized Reservation findReservation(String id) {
        for (Reservation r : reservations) if (r.getId().equalsIgnoreCase(id)) return r;
        return null;
    }
    public synchronized Passenger findPassenger(String id) {
        for (Passenger p : passengers) if (p.getId().equals(id)) return p;
        return null;
    }

    public synchronized String scheduleLabel(TrainSchedule s) {
        Train t = findTrain(s.getTrainId());
        return s.getId() + " | " + (t == null ? s.getTrainId() : t.getName()) + " | " + s.getDate();
    }

    public synchronized String reservationDetails(Reservation r) {
        TrainSchedule s = findSchedule(r.getScheduleId());
        Train t = s == null ? null : findTrain(s.getTrainId());
        Passenger p = findPassenger(r.getPassengerId());
        String route = t == null ? "" : (r.getFromStation().isEmpty() ? t.getRouteText()
                : r.getFromStation() + " to " + r.getToStation());
        String boardingStation = t == null ? "" : (r.getFromStation().isEmpty() ? t.getSource() : r.getFromStation());
        String destinationStation = t == null ? "" : (r.getToStation().isEmpty() ? t.getDestination() : r.getToStation());
        String boardingTime = t == null ? "" : displayTime(t.getTimeAtStation(boardingStation));
        String destinationTime = t == null ? "" : displayTime(t.getTimeAtStation(destinationStation));
        return "Reservation: " + r.getId() + "\nPassenger: " + (p == null ? r.getPassengerId() : p.getName())
                + "\nTrain: " + (t == null ? "Unknown" : t.getName())
                + "\nRoute: " + route
                + "\nDate: " + (s == null ? "" : s.getDate())
                + "\nBoarding time: " + boardingTime
                + "\nArrival time: " + destinationTime
                + "\nCoach: " + (r.getSeatNumber().startsWith("AC") ? "AC" : "Non-AC")
                + "\nSeat: " + r.getSeatNumber() + "\nFare: Tk " + String.format("%.2f", r.getFare())
                + "\nStatus: " + r.getStatus();
    }

    private String displayTime(String time) {
        return time == null || time.isEmpty() ? "Not set" : time;
    }

    public synchronized String reportSummary() {
        int confirmed = 0, cancelled = 0;
        double revenue = 0;
        for (Reservation r : reservations) {
            if (r.getStatus().equals("CONFIRMED")) { confirmed++; revenue += r.getFare(); }
            else cancelled++;
        }
        return "Total trains: " + trains.size() + "\nRegistered passengers: " + passengers.size()
                + "\nSchedules: " + schedules.size() + "\nConfirmed bookings: " + confirmed
                + "\nCancelled bookings: " + cancelled + "\nConfirmed booking value: Tk "
                + String.format("%.2f", revenue);
    }

    private String nextId(String prefix, List<?> list) {
        return prefix + String.format("%04d", list.size() + 1);
    }
    private void saveTrains() throws IOException {
        List<String> rows = new ArrayList<>(); for (Train t : trains) rows.add(t.toFileLine());
        files.writeLines("trains.txt", rows);
    }
    private void savePassengers() throws IOException {
        List<String> rows = new ArrayList<>(); for (Passenger p : passengers) rows.add(passengerToLine(p));
        files.writeLines("passengers.txt", rows);
    }
    private void saveSchedules() throws IOException {
        List<String> rows = new ArrayList<>(); for (TrainSchedule s : schedules) rows.add(s.toFileLine());
        files.writeLines("schedules.txt", rows);
    }
    private void saveReservations() throws IOException {
        List<String> rows = new ArrayList<>(); for (Reservation r : reservations) rows.add(r.toFileLine());
        files.writeLines("reservations.txt", rows);
    }
}
