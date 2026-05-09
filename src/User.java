import java.util.*;
import java.io.*;
import java.time.LocalDate;

public class User {
    private String name;
    private List<Habit> habits;

    public User(String name) {
        this.name = name;
        this.habits = new ArrayList<>();
    }

    public String getName() { return name; }

    public List<Habit> getHabits() { return habits; }
    public void addHabit(Habit habit) { habits.add(habit); }

    public void removeHabitByName(String name) {
        habits.removeIf(h -> h.getHabitName().equalsIgnoreCase(name));
    }

    public Habit findHabitByName(String name) {
        for (Habit h : habits)
            if (h.getHabitName().equalsIgnoreCase(name)) return h;
        return null;
    }

    // ── Persistence ──────────────────────────────────────────────────────────
    // Save format per line:  habitName|streakCount|date1,date2,...
    // (dates are the completion history, comma-separated; empty string if none)

    public void saveToFile(String path) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(path))) {
            for (Habit h : habits) {
                StringBuilder line = new StringBuilder();
                line.append(h.getHabitName()).append("|");
                line.append(h.getStreakCount()).append("|");
                List<LocalDate> hist = h.getCompletionHistory();
                for (int i = 0; i < hist.size(); i++) {
                    if (i > 0) line.append(",");
                    line.append(hist.get(i).toString());
                }
                pw.println(line);
            }
        } catch (IOException e) {
            System.err.println("Save failed: " + e.getMessage());
        }
    }

    public static User loadFromFile(String path, String userName) {
        User user = new User(userName);
        File f = new File(path);
        if (!f.exists()) return user;
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|", -1);
                if (parts.length < 3) continue;
                String habitName = parts[0];
                int streak = Integer.parseInt(parts[1]);
                Habit h = new Habit(habitName, LocalDate.now());
                if (!parts[2].isEmpty()) {
                    String[] dates = parts[2].split(",");
                    for (String d : dates)
                        h.loadCompletion(LocalDate.parse(d.trim()), streak);
                }
                user.addHabit(h);
            }
        } catch (IOException e) {
            System.err.println("Load failed: " + e.getMessage());
        }
        return user;
    }

    // ── Reports ───────────────────────────────────────────────────────────────

    public String getHabitsHistoryReport() {
        if (habits.isEmpty()) return "No habits tracked yet.";
        StringBuilder sb = new StringBuilder();
        sb.append("--- ").append(name).append("'s Habit History ---\n\n");
        for (Habit h : habits) {
            sb.append("📍 ").append(h.getHabitName()).append(":\n");
            List<LocalDate> hist = h.getCompletionHistory();
            if (hist.isEmpty()) {
                sb.append("   No completions yet.\n\n");
            } else {
                for (LocalDate d : hist)
                    sb.append("   ✓ ").append(d).append("\n");
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    public String getReminders() {
        StringBuilder sb = new StringBuilder();
        sb.append("--- Daily Reminders for ").append(name).append(" ---\n");
        boolean hasPending = false;
        for (Habit h : habits) {
            if (!h.isCompletedToday()) {
                sb.append("🔔 Don't forget: '").append(h.getHabitName()).append("'\n");
                hasPending = true;
            }
        }
        return hasPending ? sb.toString() : "All habits completed today! Great job! ✨";
    }

    public String getStatsReport() {
        if (habits.isEmpty()) return "No habits tracked yet. Start small!";
        StringBuilder report = new StringBuilder();
        report.append("📊 ").append(name).append("'s Habit Progress\n");
        report.append("------------------------------------------\n\n");
        int completedToday = 0, totalStreak = 0;
        double totalPct = 0;
        report.append("Individual Habit Stats:\n");
        for (Habit h : habits) {
            report.append(String.format("• %s\n", h.getHabitName()));
            report.append(String.format("    Streak: 🔥 %d days\n", h.getStreakCount()));
            report.append(String.format("    Status: %s\n\n", h.isCompletedToday() ? "✓ Done" : "✗ Pending"));
            if (h.isCompletedToday()) completedToday++;
            totalStreak += h.getStreakCount();
            totalPct += h.getCompletionPercentage();
        }
        report.append("📈 Overall Statistics:\n");
        report.append(String.format("  Total Habits:      %d\n", habits.size()));
        report.append(String.format("  Completed Today:   %d / %d\n", completedToday, habits.size()));
        report.append(String.format("  Combined Streak:   🔥 %d days\n", totalStreak));
        report.append(String.format("  Avg Completion:    %.1f%%\n", totalPct / habits.size()));
        return report.toString();
    }
}