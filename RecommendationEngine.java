import java.util.ArrayList;
import java.util.List;

/**
 * Static helper methods to compute insulin and carb recommendations.
 *
 * All calculations are simplified and for demonstration only.
 */
public class RecommendationEngine {

    /**
     * Calculates the approximate insulin units needed to move current
     * blood sugar down to target, based on the insulin sensitivity factor.
     *
     * @param current           current blood sugar (mg/dL)
     * @param target            desired blood sugar (mg/dL)
     * @param insulinSensitivity mg/dL lowered per 1 unit of insulin
     * @return estimated insulin units (non-negative)
     */
    public static double calculateInsulinDose(double current, double target, double insulinSensitivity) {
        if (insulinSensitivity <= 0) {
            return 0.0;
        }
        double difference = current - target;
        if (difference <= 0) {
            return 0.0;
        }
        return difference / insulinSensitivity;
    }

    /**
     * Calculates the approximate grams of carbs needed to move current
     * blood sugar up to target, based on carb impact factor.
     *
     * @param current    current blood sugar (mg/dL)
     * @param target     desired blood sugar (mg/dL)
     * @param carbImpact mg/dL raised per 1 gram of carbs
     * @return estimated grams of carbs (non-negative)
     */
    public static double calculateCarbGrams(double current, double target, double carbImpact) {
        if (carbImpact <= 0) {
            return 0.0;
        }
        double difference = target - current;
        if (difference <= 0) {
            return 0.0;
        }
        return difference / carbImpact;
    }

    /**
     * Returns simple, approximate food suggestions for a target grams-of-carbs amount.
     * These are rough examples, not precise nutritional data.
     */
    public static List<String> getFoodSuggestions(double grams) {
        List<String> suggestions = new ArrayList<>();

        // Very rough approximations
        double tablets = grams / 4.0;        // 1 glucose tablet ~ 4g
        double juiceServings = grams / 15.0; // 4 oz juice ~ 15g
        double candyPieces = grams / 3.0;    // 1 small piece ~ 3g

        suggestions.add(String.format("~%.1f glucose tablets (4g each)", tablets));
        suggestions.add(String.format("~%.1f small juice servings (4 oz, 15g each)", juiceServings));
        suggestions.add(String.format("~%.1f small candy pieces (~3g each)", candyPieces));

        return suggestions;
    }
}
