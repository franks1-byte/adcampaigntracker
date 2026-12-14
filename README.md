# Ad Campaign Tracker (Java)

A console app for small businesses that run Facebook, TikTok, Google or Shopee ads. You log how much each ad costs and what it earns, and the app shows which campaigns actually make money.

**Type:** Commerce ads · Java (Java 17 or newer)

## What it calculates
| Metric | Meaning |
|---|---|
| CTR | Click-through rate: clicks ÷ impressions |
| CPC | Cost per click |
| Conversion | Orders ÷ clicks |
| ROAS | Return on ad spend: revenue ÷ spend |
| Profit | Revenue − spend |

It also gives each campaign a grade (Excellent / Good / Break-even / Losing money) and simple budget advice: scale it up, test new creatives, or pause it.

## Run it
**IntelliJ IDEA:** open the folder, mark `src` as the Sources Root, then run `AdCampaignTracker.main()`.

**Terminal:**
```bash
javac -d out src/*.java
java -cp out AdCampaignTracker
```
Choose option `6` to load sample data, then `3` to see the report. Your data is saved to `campaigns.csv` when you exit.

## Files
- `src/Campaign.java`: one campaign, its metrics and saving to CSV
- `src/AdCampaignTracker.java`: menu, report, advice and checks on what you type

---
Made by John Francis.
