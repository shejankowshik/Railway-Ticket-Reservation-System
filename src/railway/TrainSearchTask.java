package railway;

import javax.swing.SwingUtilities;
import java.util.List;
import java.util.function.Consumer;

/** Runs a train search away from Swing's event thread and returns results to the UI thread. */
public final class TrainSearchTask implements Runnable {
    private final RailwayService service;
    private final String from;
    private final String to;
    private final String date;
    private final String coachType;
    private final Consumer<List<TrainSchedule>> onSuccess;
    private final Consumer<Exception> onFailure;

    public TrainSearchTask(RailwayService service, String from, String to, String date, String coachType,
                           Consumer<List<TrainSchedule>> onSuccess, Consumer<Exception> onFailure) {
        this.service = service;
        this.from = from;
        this.to = to;
        this.date = date;
        this.coachType = coachType;
        this.onSuccess = onSuccess;
        this.onFailure = onFailure;
    }

    @Override
    public void run() {
        try {
            List<TrainSchedule> results = service.searchSchedules(from, to, date, coachType);
            SwingUtilities.invokeLater(() -> onSuccess.accept(results));
        } catch (Exception ex) {
            SwingUtilities.invokeLater(() -> onFailure.accept(ex));
        }
    }
}
