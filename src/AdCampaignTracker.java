import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

/**
 * Ad Campaign Tracker — a console app for small businesses that run
 * Facebook, TikTok, Google or Shopee ads. Track spend and results,
 * then see which campaign actually makes money.
 *
 * Author: John Francis
 */
public class AdCampaignTracker {
    private static final Path DATA_FILE = Path.of("campaigns.csv");
    private final List<Campaign> campaigns = new ArrayList<>();
    private final Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        new AdCampaignTracker().run();
    }

    private void run() {
        load();
        System.out.println("==========================================");
        System.out.println("        AD CAMPAIGN TRACKER  v1.0");
        System.out.println("==========================================");
        while (true) {
            System.out.println();
            System.out.println("[1] Add campaign        [2] Log results");
            System.out.println("[3] Show report         [4] Best campaign");
            System.out.println("[5] Budget advice       [6] Load sample data");
            System.out.println("[0] Save and exit");
            int choice = readInt("Choose: ", 0, 6);
            switch (choice) {
                case 1 -> addCampaign();
                case 2 -> logResults();
                case 3 -> report();
                case 4 -> best();
                case 5 -> advice();
                case 6 -> loadSample();
                case 0 -> { save(); System.out.println("Saved to " + DATA_FILE + ". Bye!"); return; }
                default -> { }
            }
        }
    }

    // ---------------- Menu actions ----------------

    private void addCampaign() {
        String name = readLine("Campaign name: ");
        String platform = readLine("Platform (Facebook/TikTok/Google/Shopee/etc.): ");
        double budget = readDouble("Budget (PHP): ");
        campaigns.add(new Campaign(name, platform, budget));
        System.out.println("Added \"" + name + "\".");
    }

    private void logResults() {
        Campaign c = pickCampaign();
        if (c == null) return;
        double spend = readDouble("Amount spent (PHP): ");
        long imp = readLong("Impressions: ");
        long clicks = readLong("Clicks: ");
        long orders = readLong("Orders: ");
        double revenue = readDouble("Revenue from orders (PHP): ");
        try {
            c.addResults(spend, imp, clicks, orders, revenue);
            System.out.println("Results logged for " + c.getName() + ".");
        } catch (IllegalArgumentException e) {
            System.out.println("Not saved: " + e.getMessage());
        }
    }

    private void report() {
        if (campaigns.isEmpty()) { System.out.println("No campaigns yet. Try option 6 for sample data."); return; }
        String fmt = "%-22s %-9s %10s %7s %8s %7s %7s %12s  %s%n";
        System.out.printf(fmt, "Campaign", "Platform", "Spent", "CTR%", "CPC PHP", "Conv%", "ROAS", "Profit", "Grade");
        System.out.println("-".repeat(100));
        double totalSpent = 0, totalRevenue = 0;
        for (Campaign c : campaigns) {
            System.out.printf(fmt, cut(c.getName(), 22), cut(c.getPlatform(), 9),
                    peso(c.getSpent()), String.format("%.2f", c.ctr()), String.format("%.2f", c.cpc()),
                    String.format("%.1f", c.conversionRate()), String.format("%.2fx", c.roas()),
                    peso(c.profit()), c.grade());
            totalSpent += c.getSpent();
            totalRevenue += c.getRevenue();
        }
        System.out.println("-".repeat(100));
        System.out.printf("TOTAL spent %s | revenue %s | profit %s | overall ROAS %.2fx%n",
                peso(totalSpent), peso(totalRevenue), peso(totalRevenue - totalSpent),
                totalSpent == 0 ? 0 : totalRevenue / totalSpent);
    }

    private void best() {
        campaigns.stream()
                .filter(c -> c.getSpent() > 0)
                .max(Comparator.comparingDouble(Campaign::roas))
                .ifPresentOrElse(
                        c -> System.out.printf("Best: %s on %s - every PHP 1 spent earned PHP %.2f (profit %s).%n",
                                c.getName(), c.getPlatform(), c.roas(), peso(c.profit())),
                        () -> System.out.println("No campaign has results yet."));
    }

    /** Simple rule-based advice: move budget from losing ads to winning ads. */
    private void advice() {
        if (campaigns.isEmpty()) { System.out.println("No campaigns yet."); return; }
        for (Campaign c : campaigns) {
            String tip;
            if (c.getSpent() == 0) tip = "Start running it to collect data.";
            else if (c.roas() >= 3) tip = "Scale up: raise budget by about 20%.";
            else if (c.roas() >= 1) tip = "Keep it, but test a new image or headline.";
            else if (c.ctr() < 1) tip = "Pause: people aren't clicking. Redo the creative.";
            else tip = "Pause: clicks don't turn into orders. Check price or landing page.";
            if (c.budgetUsed() > 90) tip += " (Budget almost used up: " + String.format("%.0f%%", c.budgetUsed()) + ")";
            System.out.printf("- %s: %s%n", c.getName(), tip);
        }
    }

    private void loadSample() {
        Campaign a = new Campaign("Holiday Coffee Promo", "Facebook", 5000);
        a.addResults(3200, 48000, 1150, 96, 14400);
        Campaign b = new Campaign("Ube Pandesal Reels", "TikTok", 4000);
        b.addResults(2600, 91000, 2730, 140, 6300);
        Campaign c = new Campaign("Coffee Beans Search", "Google", 3000);
        c.addResults(2900, 12500, 310, 12, 2280);
        Campaign d = new Campaign("12.12 Flash Sale", "Shopee", 2000);
        d.addResults(1500, 30000, 900, 75, 9750);
        campaigns.addAll(List.of(a, b, c, d));
        System.out.println("Loaded 4 sample campaigns. Choose 3 to see the report.");
    }

    // ---------------- Save / load ----------------

    private void load() {
        if (!Files.exists(DATA_FILE)) return;
        try {
            for (String line : Files.readAllLines(DATA_FILE)) {
                if (!line.isBlank() && !line.startsWith("name,")) campaigns.add(Campaign.fromCsv(line));
            }
            System.out.println("Loaded " + campaigns.size() + " campaign(s) from " + DATA_FILE);
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Could not read " + DATA_FILE + ": " + e.getMessage());
        }
    }

    private void save() {
        List<String> lines = new ArrayList<>();
        lines.add("name,platform,budget,spent,impressions,clicks,orders,revenue");
        for (Campaign c : campaigns) lines.add(c.toCsv());
        try {
            Files.write(DATA_FILE, lines);
        } catch (IOException e) {
            System.out.println("Could not save: " + e.getMessage());
        }
    }

    // ---------------- Input helpers ----------------

    private Campaign pickCampaign() {
        if (campaigns.isEmpty()) { System.out.println("Add a campaign first."); return null; }
        for (int i = 0; i < campaigns.size(); i++) {
            System.out.printf("[%d] %s (%s)%n", i + 1, campaigns.get(i).getName(), campaigns.get(i).getPlatform());
        }
        return campaigns.get(readInt("Which campaign? ", 1, campaigns.size()) - 1);
    }

    private String readLine(String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!in.hasNextLine()) System.exit(0);
            String s = in.nextLine().trim();
            if (!s.isEmpty()) return s;
        }
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                int v = Integer.parseInt(readLine(prompt));
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a number from " + min + " to " + max + ".");
        }
    }

    private long readLong(String prompt) {
        while (true) {
            try {
                long v = Long.parseLong(readLine(prompt).replace(",", ""));
                if (v >= 0) return v;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a whole number, 0 or more.");
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            try {
                double v = Double.parseDouble(readLine(prompt).replace(",", ""));
                if (v >= 0) return v;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a number, 0 or more.");
        }
    }

    private static String peso(double v) {
        return (v < 0 ? "-" : "") + "PHP " + String.format("%,.0f", Math.abs(v));
    }

    private static String cut(String s, int n) {
        return s.length() <= n ? s : s.substring(0, n - 3) + "...";
    }
}
