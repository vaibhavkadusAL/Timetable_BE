package com.amsa.timetable.dto;

import java.util.ArrayList;
import java.util.List;

public class ChatbotTestResultDto {
    private int totalTests;
    private int passedTests;
    private int failedTests;
    private double overallAccuracyPercent;
    private double intentAccuracyPercent;
    private double entityAccuracyPercent;
    private double averageLatencyMs;
    private List<TestRunItem> results = new ArrayList<>();

    public static class TestRunItem {
        private int testId;
        private String question;
        private String expectedIntent;
        private String predictedIntent;
        private boolean intentPassed;
        private boolean entityPassed;
        private boolean passed;
        private String answer;
        private long latencyMs;

        public TestRunItem() {}

        public TestRunItem(int testId, String question, String expectedIntent, String predictedIntent, boolean intentPassed, boolean entityPassed, boolean passed, String answer, long latencyMs) {
            this.testId = testId;
            this.question = question;
            this.expectedIntent = expectedIntent;
            this.predictedIntent = predictedIntent;
            this.intentPassed = intentPassed;
            this.entityPassed = entityPassed;
            this.passed = passed;
            this.answer = answer;
            this.latencyMs = latencyMs;
        }

        // Getters and Setters
        public int getTestId() { return testId; }
        public void setTestId(int testId) { this.testId = testId; }

        public String getQuestion() { return question; }
        public void setQuestion(String question) { this.question = question; }

        public String getExpectedIntent() { return expectedIntent; }
        public void setExpectedIntent(String expectedIntent) { this.expectedIntent = expectedIntent; }

        public String getPredictedIntent() { return predictedIntent; }
        public void setPredictedIntent(String predictedIntent) { this.predictedIntent = predictedIntent; }

        public boolean isIntentPassed() { return intentPassed; }
        public void setIntentPassed(boolean intentPassed) { this.intentPassed = intentPassed; }

        public boolean isEntityPassed() { return entityPassed; }
        public void setEntityPassed(boolean entityPassed) { this.entityPassed = entityPassed; }

        public boolean isPassed() { return passed; }
        public void setPassed(boolean passed) { this.passed = passed; }

        public String getAnswer() { return answer; }
        public void setAnswer(String answer) { this.answer = answer; }

        public long getLatencyMs() { return latencyMs; }
        public void setLatencyMs(long latencyMs) { this.latencyMs = latencyMs; }
    }

    public ChatbotTestResultDto() {}

    // Getters and Setters
    public int getTotalTests() { return totalTests; }
    public void setTotalTests(int totalTests) { this.totalTests = totalTests; }

    public int getPassedTests() { return passedTests; }
    public void setPassedTests(int passedTests) { this.passedTests = passedTests; }

    public int getFailedTests() { return failedTests; }
    public void setFailedTests(int failedTests) { this.failedTests = failedTests; }

    public double getOverallAccuracyPercent() { return overallAccuracyPercent; }
    public void setOverallAccuracyPercent(double overallAccuracyPercent) { this.overallAccuracyPercent = overallAccuracyPercent; }

    public double getIntentAccuracyPercent() { return intentAccuracyPercent; }
    public void setIntentAccuracyPercent(double intentAccuracyPercent) { this.intentAccuracyPercent = intentAccuracyPercent; }

    public double getEntityAccuracyPercent() { return entityAccuracyPercent; }
    public void setEntityAccuracyPercent(double entityAccuracyPercent) { this.entityAccuracyPercent = entityAccuracyPercent; }

    public double getAverageLatencyMs() { return averageLatencyMs; }
    public void setAverageLatencyMs(double averageLatencyMs) { this.averageLatencyMs = averageLatencyMs; }

    public List<TestRunItem> getResults() { return results; }
    public void setResults(List<TestRunItem> results) { this.results = results; }
}
