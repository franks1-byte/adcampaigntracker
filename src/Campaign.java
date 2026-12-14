/**
 * One advertising campaign and its performance numbers.
 */
public class Campaign {
    private final String name;
    private final String platform;
    private double budget;      // planned spend in pesos
    private double spent;       // actual spend so far
    private long impressions;   // times the ad was shown
    private long clicks;        // times the ad was clicked
    private long orders;        // purchases that came from the ad
    private double revenue;     // money earned from those purchases

    public Campaign(String name, String platform, double budget) {
        this.name = name;
        this.platform = platform;
        this.budget = budget;
    }

    /** Adds one day (or batch) of results to the campaign. */
    public void addResults(double spend, long impressions, long clicks, long orders, double revenue) {
        if (spend < 0 || impressions < 0 || clicks < 0 || orders < 0 || revenue < 0) {
            throw new IllegalArgumentException("Values cannot be negative.");
        }
        if (clicks > this.impressions + impressions) {
            throw new IllegalArgumentException("Clicks cannot be more than impressions.");
        }
        this.spent += spend;
        this.impressions += impressions;
        this.clicks += clicks;
        this.orders += orders;
        this.revenue += revenue;
    }

    /** Click-through rate, as a percent. */
    public double ctr() { return impressions == 0 ? 0 : 100.0 * clicks / impressions; }

    /** Cost per click. */
    public double cpc() { return clicks == 0 ? 0 : spent / clicks; }

    /** Conversion rate (orders per click), as a percent. */
    public double conversionRate() { return clicks == 0 ? 0 : 100.0 * orders / clicks; }

    /** Cost per order (customer acquisition cost). */
    public double costPerOrder() { return orders == 0 ? 0 : spent / orders; }

    /** Return on ad spend: pesos earned for every peso spent. */
    public double roas() { return spent == 0 ? 0 : revenue / spent; }

    /** Profit from the ad = revenue - spend. */
    public double profit() { return revenue - spent; }

    /** Percent of budget already used. */
    public double budgetUsed() { return budget == 0 ? 0 : 100.0 * spent / budget; }

    /** A simple rating based on ROAS. */
    public String grade() {
        double r = roas();
        if (spent == 0) return "No data";
        if (r >= 4) return "Excellent";
        if (r >= 2) return "Good";
        if (r >= 1) return "Break-even";
        return "Losing money";
    }

    public String getName() { return name; }
    public String getPlatform() { return platform; }
    public double getBudget() { return budget; }
    public double getSpent() { return spent; }
    public long getImpressions() { return impressions; }
    public long getClicks() { return clicks; }
    public long getOrders() { return orders; }
    public double getRevenue() { return revenue; }

    /** One line for saving to a CSV file. */
    public String toCsv() {
        return String.join(",", name.replace(",", " "), platform.replace(",", " "),
                String.valueOf(budget), String.valueOf(spent), String.valueOf(impressions),
                String.valueOf(clicks), String.valueOf(orders), String.valueOf(revenue));
    }

    /** Rebuilds a campaign from one CSV line. */
    public static Campaign fromCsv(String line) {
        String[] p = line.split(",");
        if (p.length != 8) throw new IllegalArgumentException("Bad CSV line: " + line);
        Campaign c = new Campaign(p[0], p[1], Double.parseDouble(p[2]));
        c.spent = Double.parseDouble(p[3]);
        c.impressions = Long.parseLong(p[4]);
        c.clicks = Long.parseLong(p[5]);
        c.orders = Long.parseLong(p[6]);
        c.revenue = Double.parseDouble(p[7]);
        return c;
    }
}
