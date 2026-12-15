package railway;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/** Main Swing interface. Uses beginner-friendly panels, forms, tables, and dialogs. */
public class MainFrame extends JFrame {
    private final RailwayService service;
    private Passenger currentPassenger;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel root = new JPanel(cardLayout);

    public MainFrame(RailwayService service) {
        this.service = service;
        setTitle("Railway Ticket Reservation System");
        setSize(1000, 650);
        setMinimumSize(new Dimension(850, 560));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        root.add(createWelcomePanel(), "welcome");
        root.add(createAdminLoginPanel(), "adminLogin");
        root.add(createPassengerLoginPanel(), "passengerLogin");
        root.add(createRegisterPanel(), "register");
        setContentPane(root);
    }

    private JPanel page(String title) {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 25));
        panel.add(heading, BorderLayout.NORTH);
        return panel;
    }

    private JPanel createWelcomePanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(new Color(239, 245, 250));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 0; c.insets = new Insets(10, 10, 10, 10);
        JLabel title = new JLabel("RAILWAY TICKET RESERVATION");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        p.add(title, c);
        c.gridy++;
        JLabel subtitle = new JLabel("Java Swing • OOP • Local TXT File Storage");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 15));
        p.add(subtitle, c);
        c.gridy++;
        JButton admin = new JButton("Admin Login");
        JButton passenger = new JButton("Passenger Login");
        JButton register = new JButton("Register Passenger");
        JButton exit = new JButton("Exit");
        JPanel buttons = new JPanel(new GridLayout(4, 1, 8, 8));
        buttons.setOpaque(false);
        buttons.add(admin); buttons.add(passenger); buttons.add(register); buttons.add(exit);
        buttons.setPreferredSize(new Dimension(260, 180));
        p.add(buttons, c);
        admin.addActionListener(e -> cardLayout.show(root, "adminLogin"));
        passenger.addActionListener(e -> cardLayout.show(root, "passengerLogin"));
        register.addActionListener(e -> cardLayout.show(root, "register"));
        exit.addActionListener(e -> dispose());
        c.gridy++;
        JLabel demo = new JLabel("Demo admin: admin / admin123");
        demo.setForeground(Color.DARK_GRAY);
        p.add(demo, c);
        return p;
    }

    private JPanel createAdminLoginPanel() {
        JPanel p = page("Admin Login");
        JPanel form = new JPanel(new GridBagLayout());
        JTextField username = new JTextField(18);
        JPasswordField password = new JPasswordField(18);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(7, 7, 7, 7); c.anchor = GridBagConstraints.WEST;
        addFormRow(form, c, 0, "Username:", username);
        addFormRow(form, c, 1, "Password:", password);
        JButton login = new JButton("Login");
        JButton back = new JButton("Back");
        JPanel actions = new JPanel(); actions.add(login); actions.add(back);
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2; form.add(actions, c);
        p.add(form, BorderLayout.CENTER);
        login.addActionListener(e -> {
            if (service.loginAdmin(username.getText().trim(), new String(password.getPassword()))) showAdminDashboard();
            else message("Invalid admin username or password.");
        });
        back.addActionListener(e -> cardLayout.show(root, "welcome"));
        return p;
    }

    private JPanel createPassengerLoginPanel() {
        JPanel p = page("Passenger Login");
        JPanel form = new JPanel(new GridBagLayout());
        JTextField username = new JTextField(18);
        JPasswordField password = new JPasswordField(18);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(7, 7, 7, 7); c.anchor = GridBagConstraints.WEST;
        addFormRow(form, c, 0, "Username:", username);
        addFormRow(form, c, 1, "Password:", password);
        JButton login = new JButton("Login");
        JButton register = new JButton("Register");
        JButton back = new JButton("Back");
        JPanel actions = new JPanel(); actions.add(login); actions.add(register); actions.add(back);
        c.gridx = 0; c.gridy = 2; c.gridwidth = 2; form.add(actions, c);
        p.add(form, BorderLayout.CENTER);
        login.addActionListener(e -> {
            Passenger psg = service.loginPassenger(username.getText().trim(), new String(password.getPassword()));
            if (psg == null) message("Invalid username or password.");
            else { currentPassenger = psg; showPassengerDashboard(); }
        });
        register.addActionListener(e -> cardLayout.show(root, "register"));
        back.addActionListener(e -> cardLayout.show(root, "welcome"));
        return p;
    }

    private JPanel createRegisterPanel() {
        JPanel p = page("Passenger Registration");
        JPanel form = new JPanel(new GridBagLayout());
        JTextField name = new JTextField(20), username = new JTextField(20), contact = new JTextField(20);
        JPasswordField password = new JPasswordField(20);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6); c.anchor = GridBagConstraints.WEST;
        addFormRow(form, c, 0, "Full name:", name);
        addFormRow(form, c, 1, "Username:", username);
        addFormRow(form, c, 2, "Password:", password);
        addFormRow(form, c, 3, "Contact (optional):", contact);
        JButton create = new JButton("Create Account"), back = new JButton("Back");
        JPanel actions = new JPanel(); actions.add(create); actions.add(back);
        c.gridx = 0; c.gridy = 4; c.gridwidth = 2; form.add(actions, c);
        p.add(form, BorderLayout.CENTER);
        create.addActionListener(e -> runSafely(() -> {
            Passenger created = service.registerPassenger(name.getText(), username.getText(),
                    new String(password.getPassword()), contact.getText());
            currentPassenger = created;
            message("Registration successful. Your passenger ID is " + created.getId());
            showPassengerDashboard();
        }));
        back.addActionListener(e -> cardLayout.show(root, "welcome"));
        return p;
    }

    private void showAdminDashboard() {
        JPanel p = page("Admin Dashboard");
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Trains", adminTrainsPanel());
        tabs.addTab("Schedules", adminSchedulesPanel());
        tabs.addTab("Reservations", adminReservationsPanel());
        tabs.addTab("Passengers", adminPassengersPanel());
        JPanel report = new JPanel(new BorderLayout());
        JTextArea reportText = new JTextArea(service.reportSummary());
        reportText.setEditable(false); reportText.setFont(new Font("Monospaced", Font.PLAIN, 16));
        JButton refresh = new JButton("Refresh Report");
        refresh.addActionListener(e -> reportText.setText(service.reportSummary()));
        report.add(new JScrollPane(reportText), BorderLayout.CENTER); report.add(refresh, BorderLayout.SOUTH);
        tabs.addTab("Reports", report);
        p.add(tabs, BorderLayout.CENTER);
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> cardLayout.show(root, "welcome"));
        p.add(logout, BorderLayout.SOUTH);
        replacePage("admin", p);
    }

    private JPanel adminTrainsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        DefaultTableModel model = tableModel(new String[]{"ID","Name","Route","Departure","Arrival","Seats","AC full route","Non-AC full route","Active"});
        JTable table = new JTable(model);
        refreshTrainTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(10, 2, 5, 5));
        JTextField id=new JTextField(), name=new JTextField(), source=new JTextField(), destination=new JTextField();
        JTextField departure=new JTextField("08:00"), arrival=new JTextField("14:00");
        JTextField stations=new JTextField("Station A, Station B");
        JTextField stationTimes=new JTextField("08:40, 10:45");
        JTextField acFares=new JTextField("200, 200, 300"), nonAcFares=new JTextField("100, 100, 150");
        form.add(new JLabel("Train ID (new only)"));form.add(id);
        form.add(new JLabel("Train name"));form.add(name);
        form.add(new JLabel("Starting station"));form.add(source);
        form.add(new JLabel("Destination"));form.add(destination);
        form.add(new JLabel("Departure (HH:mm)"));form.add(departure);
        form.add(new JLabel("Arrival (HH:mm)"));form.add(arrival);
        form.add(new JLabel("2 or 3 intermediate stations (comma separated)"));form.add(stations);
        form.add(new JLabel("Intermediate arrival times (HH:mm, same order)"));form.add(stationTimes);
        form.add(new JLabel("AC fares in route order (one per section)"));form.add(acFares);
        form.add(new JLabel("Non-AC fares in route order (one per section)"));form.add(nonAcFares);
        JButton add=new JButton("Add Train"), update=new JButton("Update Selected"),
                deactivate=new JButton("Deactivate Selected"), reactivate=new JButton("Reactivate Selected"),
                delete=new JButton("Delete Selected"), refresh=new JButton("Refresh");
        JPanel buttons=new JPanel();
        buttons.add(add);buttons.add(update);buttons.add(deactivate);buttons.add(reactivate);buttons.add(delete);buttons.add(refresh);
        JPanel south=new JPanel(new BorderLayout());south.add(form,BorderLayout.CENTER);south.add(buttons,BorderLayout.SOUTH);panel.add(south,BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e->{
            if(!e.getValueIsAdjusting()&&table.getSelectedRow()>=0){
                int r=table.convertRowIndexToModel(table.getSelectedRow());
                Train t=service.findTrain(String.valueOf(model.getValueAt(r,0)));
                id.setText(t.getId());name.setText(t.getName());source.setText(t.getSource());destination.setText(t.getDestination());
                departure.setText(t.getDeparture());arrival.setText(t.getArrival());
                stations.setText(String.join(", ",t.getIntermediateStations()));
                stationTimes.setText(formatStationTimes(t.getIntermediateStationTimes()));
                acFares.setText(joinFares(t.getAcSegmentFares()));
                nonAcFares.setText(joinFares(t.getNonAcSegmentFares()));
            }
        });
        add.addActionListener(e->runSafely(()->{
            List<String> routeStations=parseStations(stations.getText());
            Train t=new Train(id.getText(),name.getText(),source.getText(),destination.getText(),departure.getText(),arrival.getText(),
                    routeStations,parseStationTimes(stationTimes.getText(),routeStations.size()),
                    parseFares(acFares.getText()),parseFares(nonAcFares.getText()));
            service.addTrain(t);refreshTrainTable(model);message("Train added with 200 fixed seats.");
        }));
        update.addActionListener(e->runSafely(()->{
            if(table.getSelectedRow()<0)throw new IllegalArgumentException("Select a train first.");
            List<String> routeStations=parseStations(stations.getText());
            service.updateTrainRoute(id.getText(),name.getText(),source.getText(),destination.getText(),departure.getText(),arrival.getText(),
                    routeStations,parseStationTimes(stationTimes.getText(),routeStations.size()),
                    parseFares(acFares.getText()),parseFares(nonAcFares.getText()));
            refreshTrainTable(model);message("Train and route updated.");
        }));
        deactivate.addActionListener(e->runSafely(()->{
            if(table.getSelectedRow()<0)throw new IllegalArgumentException("Select a train first.");
            service.deactivateTrain(id.getText());refreshTrainTable(model);message("Train deactivated. Select it and choose Reactivate when it should become bookable again.");
        }));
        reactivate.addActionListener(e->runSafely(()->{
            if(table.getSelectedRow()<0)throw new IllegalArgumentException("Select a train first.");
            service.reactivateTrain(id.getText());refreshTrainTable(model);message("Train reactivated and available for booking.");
        }));
        delete.addActionListener(e->runSafely(()->{
            int selectedRow=table.getSelectedRow();
            if(selectedRow<0)throw new IllegalArgumentException("Select a train first.");
            int modelRow=table.convertRowIndexToModel(selectedRow);
            String selectedTrainId=String.valueOf(model.getValueAt(modelRow,0));
            Train selectedTrain=service.findTrain(selectedTrainId);
            if(selectedTrain==null)throw new IllegalArgumentException("The selected train no longer exists. Refresh the table.");
            int choice=JOptionPane.showConfirmDialog(this,
                    "Permanently delete train " + selectedTrain.getId() + " - " + selectedTrain.getName()
                            + "?\nSchedules for this train will also be deleted.\n"
                            + "Trains with reservation history cannot be deleted.",
                    "Confirm Train Deletion",JOptionPane.YES_NO_OPTION,JOptionPane.WARNING_MESSAGE);
            if(choice!=JOptionPane.YES_OPTION)return;
            service.deleteTrain(selectedTrainId);
            refreshTrainTable(model);
            id.setText("");name.setText("");source.setText("");destination.setText("");
            departure.setText("08:00");arrival.setText("14:00");
            stations.setText("Station A, Station B");stationTimes.setText("08:40, 10:45");
            acFares.setText("200, 200, 300");nonAcFares.setText("100, 100, 150");
            message("Train deleted successfully. Its associated schedules were also removed.");
        }));
        refresh.addActionListener(e->refreshTrainTable(model));
        return panel;
    }

    private List<String> parseStations(String text) {
        List<String> result=new java.util.ArrayList<>();
        for(String station:text.split(",")) if(!station.trim().isEmpty()) result.add(station.trim());
        return result;
    }

    private List<Double> parseFares(String text) {
        List<Double> result=new java.util.ArrayList<>();
        for(String fare:text.split(",")) {
            if(fare.trim().isEmpty()) throw new IllegalArgumentException("Enter every segment fare as a comma-separated amount.");
            try { result.add(Double.parseDouble(fare.trim())); }
            catch(NumberFormatException ex) { throw new IllegalArgumentException("Segment fares must be numbers separated by commas."); }
        }
        return result;
    }

    private List<String> parseStationTimes(String text,int stationCount) {
        String[] parts=text.split(",",-1);
        if(parts.length!=stationCount) throw new IllegalArgumentException("Enter one HH:mm arrival time for each intermediate station, in route order.");
        List<String> result=new java.util.ArrayList<>();
        for(String part:parts) {
            String time=part.trim();
            if(time.isEmpty()) throw new IllegalArgumentException("Enter a time for every intermediate station.");
            result.add(time);
        }
        return result;
    }

    private String formatStationTimes(List<String> times) {
        List<String> values=new java.util.ArrayList<>();
        for(String time:times) values.add(time.isEmpty()?"HH:mm":time);
        return String.join(", ",values);
    }

    private String joinFares(List<Double> fares) {
        List<String> values=new java.util.ArrayList<>();
        for(Double fare:fares) values.add(String.valueOf(fare));
        return String.join(", ",values);
    }

    private void refreshTrainTable(DefaultTableModel m) {
        m.setRowCount(0);
        for(Train t:service.getTrains())m.addRow(new Object[]{t.getId(),t.getName(),t.getRouteText(),t.getDeparture(),t.getArrival(),200,
                t.getFare("AC"),t.getFare("Non-AC"),t.isActive()?"Active":"Deactivated"});
    }

    private JPanel adminSchedulesPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        DefaultTableModel model = tableModel(new String[]{"Schedule ID", "Train ID", "Train Name", "Date"});
        JTable table = new JTable(model);
        refreshScheduleTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JComboBox<String> trainBox = new JComboBox<>();
        refreshTrainCombo(trainBox);
        JSpinner date = createDateSpinner();
        JButton add = new JButton("Add Schedule"), refresh = new JButton("Refresh");
        form.add(new JLabel("Train:")); form.add(trainBox); form.add(new JLabel("Journey date:"));
        form.add(date); form.add(add); form.add(refresh);
        panel.add(form, BorderLayout.SOUTH);
        add.addActionListener(e -> runSafely(() -> {
            String selected = (String) trainBox.getSelectedItem();
            if (selected == null) throw new IllegalArgumentException("Add a train first.");
            String dateText=new java.text.SimpleDateFormat("yyyy-MM-dd").format((java.util.Date)date.getValue());
            service.addSchedule(selected.split(" - ")[0], dateText);
            refreshScheduleTable(model); message("Schedule added.");
        }));
        refresh.addActionListener(e -> { refreshTrainCombo(trainBox); refreshScheduleTable(model); });
        return panel;
    }

    private void refreshTrainCombo(JComboBox<String> box) {
        box.removeAllItems();
        for (Train t : service.getTrains()) if (t.isActive()) box.addItem(t.getId() + " - " + t.getName());
    }

    private JSpinner createDateSpinner() {
        java.util.Calendar today = java.util.Calendar.getInstance();
        today.set(java.util.Calendar.HOUR_OF_DAY, 0);
        today.set(java.util.Calendar.MINUTE, 0);
        today.set(java.util.Calendar.SECOND, 0);
        today.set(java.util.Calendar.MILLISECOND, 0);
        java.util.Date startOfToday = today.getTime();
        JSpinner date = new JSpinner(new SpinnerDateModel(startOfToday, startOfToday, null,
                java.util.Calendar.DAY_OF_MONTH));
        date.setEditor(new JSpinner.DateEditor(date, "yyyy-MM-dd"));
        return date;
    }
    private void refreshScheduleTable(DefaultTableModel m) {
        m.setRowCount(0);
        for (TrainSchedule s : service.getSchedules()) {
            Train t = service.findTrain(s.getTrainId());
            m.addRow(new Object[]{s.getId(), s.getTrainId(), t == null ? "" : t.getName(), s.getDate()});
        }
    }

    private JPanel adminReservationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        DefaultTableModel model = tableModel(new String[]{"Booking ID", "Passenger ID", "Schedule ID", "Seat", "Fare", "Status"});
        JTable table = new JTable(model);
        refreshReservationTable(model, service.getReservations());
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        JButton cancel = new JButton("Cancel Selected Booking"), details = new JButton("View Ticket"), refresh = new JButton("Refresh");
        JPanel buttons = new JPanel(); buttons.add(details); buttons.add(cancel); buttons.add(refresh);
        panel.add(buttons, BorderLayout.SOUTH);
        details.addActionListener(e -> {
            Reservation r = selectedReservation(table, model);
            if (r != null) message(service.reservationDetails(r));
        });
        cancel.addActionListener(e -> runSafely(() -> {
            Reservation r = selectedReservation(table, model);
            if (r == null) throw new IllegalArgumentException("Select a reservation.");
            service.cancelReservationByAdmin(r.getId());
            refreshReservationTable(model, service.getReservations()); message("Reservation cancelled.");
        }));
        refresh.addActionListener(e -> refreshReservationTable(model, service.getReservations()));
        return panel;
    }

    private JPanel adminPassengersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        DefaultTableModel model = tableModel(new String[]{"Passenger ID", "Name", "Username", "Contact"});
        JTable table = new JTable(model);
        refreshPassengerTable(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refreshPassengerTable(model));
        panel.add(refresh, BorderLayout.SOUTH);
        return panel;
    }
    private void refreshPassengerTable(DefaultTableModel m) {
        m.setRowCount(0);
        for (Passenger p : service.getPassengers()) m.addRow(new Object[]{p.getId(), p.getName(), p.getUsername(), p.getContact()});
    }

    private void showPassengerDashboard() {
        if (currentPassenger == null) return;
        JPanel p = page("Passenger Portal — Welcome, " + currentPassenger.getName());
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Search Trains", passengerSearchPanel());
        tabs.addTab("My Bookings", passengerBookingsPanel());
        tabs.addTab("My Profile", passengerProfilePanel());
        p.add(tabs, BorderLayout.CENTER);
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> { currentPassenger = null; cardLayout.show(root, "welcome"); });
        p.add(logout, BorderLayout.SOUTH);
        replacePage("passenger", p);
    }

    private JPanel passengerSearchPanel() {
        JPanel panel=new JPanel(new BorderLayout(8,8));
        JPanel search=new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextField from=new JTextField(10),to=new JTextField(10);
        JSpinner date=createDateSpinner();
        JComboBox<String> coach=new JComboBox<>(new String[]{"AC","Non-AC"});
        JButton searchButton=new JButton("Search Trains");
        search.add(new JLabel("From station:"));search.add(from);search.add(new JLabel("To station:"));search.add(to);
        search.add(new JLabel("Journey date:"));search.add(date);search.add(coach);search.add(searchButton);
        panel.add(search,BorderLayout.NORTH);
        DefaultTableModel model=tableModel(new String[]{"Schedule ID","Train","Date","AC seats","Non-AC seats","AC fare","Non-AC fare"});
        JTable table=new JTable(model);panel.add(new JScrollPane(table),BorderLayout.CENTER);
        JTextArea timetable=new JTextArea("Select a train to view its station timetable.",2,70);
        timetable.setEditable(false);timetable.setLineWrap(true);timetable.setWrapStyleWord(true);
        timetable.setBorder(BorderFactory.createTitledBorder("Route timetable and intermediate station times"));
        table.getSelectionModel().addListSelectionListener(e->{
            if(!e.getValueIsAdjusting()&&table.getSelectedRow()>=0){
                int row=table.convertRowIndexToModel(table.getSelectedRow());
                TrainSchedule selectedSchedule=service.findSchedule(String.valueOf(model.getValueAt(row,0)));
                Train selectedTrain=selectedSchedule==null?null:service.findTrain(selectedSchedule.getTrainId());
                if(selectedTrain!=null)timetable.setText(selectedTrain.getRouteTimeText());
            }
        });
        JButton chooseSeat=new JButton("View Seats & Book");
        JPanel resultsFooter=new JPanel(new BorderLayout(6,6));
        resultsFooter.add(new JScrollPane(timetable),BorderLayout.CENTER);
        resultsFooter.add(chooseSeat,BorderLayout.SOUTH);
        panel.add(resultsFooter,BorderLayout.SOUTH);
        searchButton.addActionListener(e->runSafely(()->{
            if(from.getText().trim().isEmpty()||to.getText().trim().isEmpty())throw new IllegalArgumentException("Enter both stations.");
            if(from.getText().trim().equalsIgnoreCase(to.getText().trim()))throw new IllegalArgumentException("Choose different stations.");
            String journeyDate=new java.text.SimpleDateFormat("yyyy-MM-dd").format((java.util.Date)date.getValue());
            LocalDate selected=LocalDate.parse(journeyDate);
            if(selected.isBefore(LocalDate.now()))throw new IllegalArgumentException("Past dates cannot be selected.");
            String fromStation=from.getText().trim();
            String toStation=to.getText().trim();
            String coachType=String.valueOf(coach.getSelectedItem());
            model.setRowCount(0);
            timetable.setText("Searching trains...");
            searchButton.setEnabled(false);
            searchButton.setText("Searching...");
            TrainSearchTask task=new TrainSearchTask(service,fromStation,toStation,journeyDate,coachType,results->{
                try {
                    model.setRowCount(0);
                    for(TrainSchedule sc:results){
                        Train t=service.findTrain(sc.getTrainId());
                        if(t==null) continue;
                        model.addRow(new Object[]{sc.getId(),t.getName(),sc.getDate(),
                                service.availableSeats(sc,"AC",fromStation,toStation),
                                service.availableSeats(sc,"Non-AC",fromStation,toStation),
                                t.getFare(fromStation,toStation,"AC"),t.getFare(fromStation,toStation,"Non-AC")});
                    }
                    if(model.getRowCount()==0) {
                        timetable.setText("No active train found for this route and date.");
                        message("No active train found for this route and date.");
                    } else {
                        table.setRowSelectionInterval(0,0);
                    }
                } catch(Exception ex) {
                    message("Search could not be displayed: " + ex.getMessage());
                } finally {
                    searchButton.setEnabled(true);
                    searchButton.setText("Search Trains");
                }
            },ex->{
                timetable.setText("Search failed.");
                searchButton.setEnabled(true);
                searchButton.setText("Search Trains");
                message("Search failed: " + ex.getMessage());
            });
            new Thread(task,"railway-train-search").start();
        }));
        chooseSeat.addActionListener(e->runSafely(()->{
            int row=table.getSelectedRow();if(row<0)throw new IllegalArgumentException("Search and select a train first.");
            String scheduleId=String.valueOf(model.getValueAt(table.convertRowIndexToModel(row),0));
            TrainSchedule sc=service.findSchedule(scheduleId);
            showSeatSelection(sc,String.valueOf(coach.getSelectedItem()),from.getText().trim(),to.getText().trim());
        }));
        return panel;
    }

    private void showSeatSelection(TrainSchedule schedule,String coachType,String from,String to) {
        JDialog dialog=new JDialog(this,"Select "+coachType+" Seats",true);
        JTabbedPane coachTabs=new JTabbedPane();
        java.util.Set<String> selected=new java.util.LinkedHashSet<>();
        for(int coachNo=1;coachNo<=2;coachNo++){
            String coachCode=(coachType.equalsIgnoreCase("AC")?"AC":"NAC")+coachNo;
            JPanel grid=new JPanel(new GridLayout(5,10,5,5));
            grid.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
            for(int seatNo=1;seatNo<=50;seatNo++){
                String seat=coachCode+"-"+String.format("%02d",seatNo);
                boolean available=service.isSeatAvailable(schedule,seat,from,to);
                JToggleButton button=new JToggleButton(seat);
                button.setEnabled(available);
                button.setToolTipText(available?seat+" - Available":seat+" - Booked");
                button.setOpaque(true);button.setContentAreaFilled(true);button.setFocusPainted(false);
                button.setBackground(available?new Color(130,210,145):new Color(225,125,125));
                button.addActionListener(e->{
                    if(button.isSelected()) {
                        if(selected.size()>=4) { button.setSelected(false);message("You can select up to four seats per booking."); }
                        else { selected.add(seat);button.setBackground(new Color(105,165,235)); }
                    } else {
                        selected.remove(seat);button.setBackground(new Color(130,210,145));
                    }
                });
                grid.add(button);
            }
            coachTabs.addTab("Coach "+coachCode,grid);
        }
        JPanel wrapper=new JPanel(new BorderLayout(8,8));
        JLabel legend=new JLabel("  "+from+" → "+to+" | Select up to 4 seats. Green = available; red = booked; blue = selected.");
        wrapper.add(legend,BorderLayout.NORTH);
        wrapper.add(coachTabs,BorderLayout.CENTER);
        JPanel actions=new JPanel();JButton confirm=new JButton("Confirm Booking"),close=new JButton("Close");
        actions.add(confirm);actions.add(close);wrapper.add(actions,BorderLayout.SOUTH);
        confirm.addActionListener(e->runSafely(()->{
            if(selected.isEmpty())throw new IllegalArgumentException("Select at least one available seat.");
            List<Reservation> booked=service.bookSeats(currentPassenger,schedule.getId(),from,to,new java.util.ArrayList<>(selected));
            StringBuilder confirmation=new StringBuilder("Booking successful for ").append(booked.size()).append(" seat(s).\n");
            double total=0;
            for(Reservation reservation:booked){confirmation.append("\n").append(reservation.getSeatNumber())
                    .append(" — Tk ").append(String.format("%.2f",reservation.getFare()));total+=reservation.getFare();}
            confirmation.append("\n\nTotal: Tk ").append(String.format("%.2f",total));
            dialog.dispose();message(confirmation.toString());
        }));
        close.addActionListener(e->dialog.dispose());
        dialog.setContentPane(wrapper);dialog.setSize(720,440);dialog.setLocationRelativeTo(this);dialog.setVisible(true);
    }

    private JPanel passengerBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        DefaultTableModel model = tableModel(new String[]{"Booking ID", "Schedule ID", "Seat", "Fare", "Status"});
        JTable table = new JTable(model);
        refreshPassengerReservationTable(model, service.reservationsFor(currentPassenger));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        JButton details = new JButton("View Ticket"), cancel = new JButton("Cancel Selected"), refresh = new JButton("Refresh");
        JPanel buttons = new JPanel(); buttons.add(details); buttons.add(cancel); buttons.add(refresh);
        panel.add(buttons, BorderLayout.SOUTH);
        details.addActionListener(e -> {
            Reservation r = selectedReservation(table, model);
            if (r != null) message(service.reservationDetails(r));
        });
        cancel.addActionListener(e -> runSafely(() -> {
            Reservation r = selectedReservation(table, model);
            if (r == null) throw new IllegalArgumentException("Select a booking.");
            service.cancelReservation(currentPassenger, r.getId());
            refreshPassengerReservationTable(model, service.reservationsFor(currentPassenger));
            message("Booking cancelled. The seat is available again.");
        }));
        refresh.addActionListener(e -> refreshPassengerReservationTable(model, service.reservationsFor(currentPassenger)));
        return panel;
    }

    private JPanel passengerProfilePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        JTextField name = new JTextField(currentPassenger.getName(), 22);
        JTextField contact = new JTextField(currentPassenger.getContact(), 22);
        JPasswordField newPassword = new JPasswordField(22);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(7, 7, 7, 7); c.anchor = GridBagConstraints.WEST;
        addFormRow(panel, c, 0, "Passenger ID:", new JLabel(currentPassenger.getId()));
        addFormRow(panel, c, 1, "Name:", name);
        addFormRow(panel, c, 2, "Contact:", contact);
        addFormRow(panel, c, 3, "New password (optional):", newPassword);
        JButton save = new JButton("Save Profile");
        c.gridx = 0; c.gridy = 4; c.gridwidth = 2; panel.add(save, c);
        save.addActionListener(e -> runSafely(() -> {
            service.updateProfile(currentPassenger, name.getText(), contact.getText(), new String(newPassword.getPassword()));
            message("Profile updated.");
            showPassengerDashboard();
        }));
        return panel;
    }

    private void refreshReservationTable(DefaultTableModel m, List<Reservation> list) {
        m.setRowCount(0);
        for (Reservation r : list) m.addRow(new Object[]{r.getId(), r.getPassengerId(), r.getScheduleId(),
                r.getSeatNumber(), r.getFare(), r.getStatus()});
    }

    private void refreshPassengerReservationTable(DefaultTableModel m, List<Reservation> list) {
        m.setRowCount(0);
        for (Reservation r : list) m.addRow(new Object[]{r.getId(), r.getScheduleId(),
                r.getSeatNumber(), r.getFare(), r.getStatus()});
    }

    private Reservation selectedReservation(JTable table, DefaultTableModel model) {
        int row = table.getSelectedRow();
        if (row < 0) { message("Select a reservation first."); return null; }
        String id = String.valueOf(model.getValueAt(table.convertRowIndexToModel(row), 0));
        return service.findReservation(id);
    }

    private DefaultTableModel tableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private void addFormRow(JPanel panel, GridBagConstraints c, int row, String label, Component field) {
        c.gridx = 0; c.gridy = row; c.gridwidth = 1; c.weightx = 0;
        panel.add(new JLabel(label), c);
        c.gridx = 1; c.weightx = 1;
        panel.add(field, c);
    }

    private void replacePage(String name, JPanel page) {
        root.add(page, name);
        cardLayout.show(root, name);
        root.revalidate();
        root.repaint();
    }

    private void runSafely(CheckedAction action) {
        try { action.run(); }
        catch (Exception ex) { message("Operation failed: " + ex.getMessage()); }
    }

    private interface CheckedAction {
        void run() throws Exception;
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(this, text, "Railway Reservation System", JOptionPane.INFORMATION_MESSAGE);
    }
}
