import java.util.*;

class MealRating {
    String user;
    String day;
    String meal;
    int rating;
    String feedback;
    int sentimentScore;
    int hygieneScore;
    double fqi;

    MealRating(String user, String day, String meal, int rating, String feedback,
            int sScore, int hScore, double fqi) {
        this.user = user;
        this.day = day;
        this.meal = meal;
        this.rating = rating;
        this.feedback = feedback;
        this.sentimentScore = sScore;
        this.hygieneScore = hScore;
        this.fqi = fqi;
    }
}

public class MessFoodRatingSystem {

    private static final List<MealRating> ratings = new ArrayList<>();

    // Map: user -> Set of "day_meal"
    private static final Map<String, Set<String>> userTracker = new HashMap<>();

    // ---------------- SAFE INPUTS ----------------

    private static int safeInt(Scanner sc, String msg, int min, int max) {
        while (true) {
            try {
                System.out.print(msg);
                int v = sc.nextInt();
                sc.nextLine();
                if (v < min || v > max) {
                    System.out.println("⚠ Enter between " + min + " and " + max);
                    continue;
                }
                return v;
            } catch (Exception e) {
                System.out.println("❌ Invalid number!");
                sc.nextLine();
            }
        }
    }

    private static String safeString(Scanner sc, String msg, List<String> valid) {
        while (true) {
            System.out.print(msg);
            String v = sc.nextLine().trim().toLowerCase();
            if (valid.contains(v))
                return v;
            System.out.println("⚠ Invalid input! Try again.");
        }
    }

    // ---------------- SENTIMENT ----------------

    private static int analyzeSentiment(String f) {
        f = f.toLowerCase();
        int score = 0;

        String[] positive = { "good", "tasty", "fresh", "excellent", "amazing", "great" };
        String[] negative = { "bad", "oily", "salty", "worst", "awful", "cold" };

        for (String p : positive)
            if (f.contains(p))
                score += 2;
        for (String n : negative)
            if (f.contains(n))
                score -= 2;

        return score;
    }

    // ---------------- HYGIENE ----------------

    private static int hygieneScore(String f) {
        f = f.toLowerCase();
        int score = 5;

        if (f.contains("oily"))
            score -= 2;
        if (f.contains("salty"))
            score -= 1;
        if (f.contains("dirty"))
            score -= 3;
        if (f.contains("unhygienic"))
            score -= 3;

        return Math.max(score, 1);
    }

    // ---------------- FQI SCORE ----------------

    private static double calculateFQI(int rating, int sentiment, int hygiene) {
        return (rating * 0.6) + (sentiment * 0.3) + (hygiene * 0.1);
    }

    // ---------------- MOVING AVERAGE ----------------

    private static double movingAverage(String meal) {
        List<Integer> r = new ArrayList<>();
        for (MealRating m : ratings)
            if (m.meal.equalsIgnoreCase(meal))
                r.add(m.rating);

        int n = r.size();
        if (n < 3)
            return (n == 0 ? 0 : r.stream().mapToInt(Integer::intValue).average().orElse(0));

        return (r.get(n - 1) + r.get(n - 2) + r.get(n - 3)) / 3.0;
    }

    // ---------------- COMPLAINT DETECTION ----------------

    private static boolean isComplaint(String feedback) {
        String f = feedback.toLowerCase();
        String[] complaints = { "bad", "oily", "salty", "uncooked", "cold", "worst" };
        for (String c : complaints)
            if (f.contains(c))
                return true;
        return false;
    }

    // ---------------- DUPLICATE REVIEW FIXED ----------------

    private static boolean isDuplicate(String user, String day, String meal) {
        userTracker.putIfAbsent(user, new HashSet<>());
        String key = day + "_" + meal;
        return userTracker.get(user).contains(key);
    }

    private static void markReviewed(String user, String day, String meal) {
        userTracker.putIfAbsent(user, new HashSet<>());
        userTracker.get(user).add(day + "_" + meal);
    }

    // ---------------- OUTLIER DETECTION ----------------

    private static boolean isOutlier(String user, int rating) {
        long count = ratings.stream().filter(r -> r.user.equals(user)).count();
        return (count > 5 && (rating == 1 || rating == 5));
    }

    // ---------------- WEEKLY TRENDS ----------------

    private static void weeklyTrends() {
        Map<String, List<Integer>> dayRatings = new HashMap<>();

        for (MealRating m : ratings) {
            dayRatings.putIfAbsent(m.day, new ArrayList<>());
            dayRatings.get(m.day).add(m.rating);
        }

        System.out.println("\n📊 WEEKLY TRENDS");
        for (String day : dayRatings.keySet()) {
            double avg = dayRatings.get(day).stream().mapToInt(i -> i).average().orElse(0);
            System.out.println("➡ " + day + ": " + avg);
        }
    }

    // ---------------- MEAL OF THE WEEK ----------------

    private static void mealOfWeek() {
        Map<String, List<Integer>> mealRatings = new HashMap<>();

        for (MealRating m : ratings) {
            mealRatings.putIfAbsent(m.meal, new ArrayList<>());
            mealRatings.get(m.meal).add(m.rating);
        }

        String bestMeal = "";
        double bestAvg = -1;

        for (String meal : mealRatings.keySet()) {
            double avg = mealRatings.get(meal).stream().mapToInt(i -> i).average().orElse(0);
            if (avg > bestAvg) {
                bestAvg = avg;
                bestMeal = meal;
            }
        }

        System.out.println("\n🏆 Meal of The Week: " + bestMeal + " (" + bestAvg + ")");
    }

    // ---------------- KEYWORD EXTRACTION ----------------

    private static void extractKeywords() {
        Map<String, Integer> pos = new HashMap<>();
        Map<String, Integer> neg = new HashMap<>();

        String[] positive = { "good", "tasty", "fresh", "excellent", "amazing", "great" };
        String[] negative = { "bad", "oily", "salty", "worst", "awful", "cold" };

        for (MealRating m : ratings) {
            String f = m.feedback.toLowerCase();
            for (String p : positive)
                if (f.contains(p))
                    pos.put(p, pos.getOrDefault(p, 0) + 1);
            for (String n : negative)
                if (f.contains(n))
                    neg.put(n, neg.getOrDefault(n, 0) + 1);
        }

        System.out.println("\n👍 Positive Keywords: " + pos);
        System.out.println("👎 Negative Keywords: " + neg);
    }

    // ---------------- IMPROVEMENT SUGGESTIONS ----------------

    private static void improvementSuggestions(String feedback) {
        String f = feedback.toLowerCase();
        System.out.println("\n💡 Suggestions:");

        if (f.contains("oily"))
            System.out.println("➡ Reduce oil in food.");
        if (f.contains("salty"))
            System.out.println("➡ Reduce salt.");
        if (f.contains("cold"))
            System.out.println("➡ Serve hotter food.");
        if (f.contains("small") || f.contains("less"))
            System.out.println("➡ Increase quantity.");
        if (f.contains("spicy"))
            System.out.println("➡ Reduce spice.");

        System.out.println("➡ Add more fresh items.");
    }

    // ---------------- WEEKLY REPORT ----------------

    private static void weeklyReport() {
        System.out.println("\n📘 ========== WEEKLY REPORT ==========");
        weeklyTrends();
        mealOfWeek();
        extractKeywords();
        System.out.println("=====================================");
    }

    // ---------------- MAIN ----------------

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.println("\n=========== Mess Food Rating System (AI + Analytics) ===========");

        while (true) {

            System.out.print("\nEnter your name: ");
            String user = sc.nextLine().trim();

            String day = safeString(sc, "Enter Day (mon-sun): ",
                    Arrays.asList("mon", "tue", "wed", "thu", "fri", "sat", "sun"));

            String meal = safeString(sc, "Meal (breakfast/lunch/dinner): ",
                    Arrays.asList("breakfast", "lunch", "dinner"));

            // FIXED DUPLICATE CHECK
            if (isDuplicate(user, day, meal)) {
                System.out.println("⚠ You already rated " + meal + " on " + day + "!");
                continue;
            }

            int rating = safeInt(sc, "Rating (1–5): ", 1, 5);

            if (isOutlier(user, rating)) {
                System.out.println("⚠ Outlier rating ignored!");
                continue;
            }

            

            System.out.println("\nFeedback Options:");
            System.out.println("  👍 Positive: good, tasty, fresh, excellent, amazing, great");
            System.out.println("  👎 Negative: bad, oily, salty, worst, awful, cold");
            System.out.print("Enter Feedback: ");

            String feedback = sc.nextLine();

            int sentiment = analyzeSentiment(feedback);
            int hygiene = hygieneScore(feedback);
            double fqi = calculateFQI(rating, sentiment, hygiene);

            ratings.add(new MealRating(user, day, meal, rating, feedback, sentiment, hygiene, fqi));
            markReviewed(user, day, meal);

            double movAvg = movingAverage(meal);

            System.out.println("\n⭐ Moving Average: " + movAvg);
            System.out.println("💬 Sentiment Score: " + sentiment);
            System.out.println("🧼 Hygiene Score: " + hygiene);
            System.out.println("🍽 FQI Score: " + fqi);
            System.out.println("⚠ Complaint: " + isComplaint(feedback));

            improvementSuggestions(feedback);

            System.out.print("\nAdd more? (yes/no): ");
            if (!sc.nextLine().equalsIgnoreCase("yes"))
                break;
        }

        weeklyReport();
        System.out.println("\n🔒 Program Closed.");
    }
}
