import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class Habit {
    private String habitName;
    private int streakCount;
    private LocalDate lastCompletedDate;
    private List<LocalDate> completionHistory;

    public Habit(String habitName, LocalDate date) {
        this.habitName = habitName;
        this.completionHistory = new ArrayList<>();
    }

    public String getHabitName() { return habitName; }
    public List<LocalDate> getCompletionHistory() { return completionHistory; }
    public boolean isCompletedToday() {
        return lastCompletedDate != null && lastCompletedDate.equals(LocalDate.now());
    }
    public int getStreakCount() { return streakCount; }

    /** Used when loading from file — restores a saved completion date without re-running markAsDone logic. */
    public void loadCompletion(LocalDate date, int savedStreak) {
        completionHistory.add(date);
        lastCompletedDate = date;
        streakCount = savedStreak;
    }

    public String markAsDone() {
        LocalDate today = LocalDate.now();
        if (isCompletedToday()) return "⚠️ " + habitName + " is already done for today!";
        if (lastCompletedDate == null) {
            streakCount = 1;
        } else {
            long daysBetween = ChronoUnit.DAYS.between(lastCompletedDate, today);
            streakCount = (daysBetween == 1) ? streakCount + 1 : 1;
        }
        lastCompletedDate = today;
        completionHistory.add(today);
        return "✅ " + habitName + " marked as done! Streak: " + streakCount + " day(s)";
    }

    public double getCompletionPercentage() {
        if (completionHistory.isEmpty()) return 0.0;
        LocalDate earliest = completionHistory.stream().min(LocalDate::compareTo).orElse(LocalDate.now());
        long totalDays = ChronoUnit.DAYS.between(earliest, LocalDate.now()) + 1;
        return (completionHistory.size() / (double) totalDays) * 100;
    }
}