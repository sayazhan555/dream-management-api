package com.dreamapi.models;
import java.util.Map;
/**
 * Interface for objects that can provide analytics
 */
public interface Analyzable {


    /**
     * Returns analytics data as key-value pairs
     * @return Map containing analytics results
     */

    Map <String, Object> getAnalytics();

    /**
     * Gets a summary of the analysis
     * @return analysis summary string
     */
    String getAnalysisSummary();
}
