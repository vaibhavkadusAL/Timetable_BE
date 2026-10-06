package com.amsa.timetable.dto;

import java.util.List;

public class MarketResearchDto {
    private List<InstitutionProfile> targetInstitutions;
    private List<CompetitorAnalysis> competitorComparison;
    private RoiSummary roiSummary;
    private List<String> pitchTalkingPoints;

    public static class InstitutionProfile {
        private String id;
        private String name;
        private String type; // "Engineering College", "University Department", "Autonomous Junior College", "Arts & Science College"
        private String city;
        private int studentStrength;
        private int facultyCount;
        private int classrooms;
        private int laboratories;
        private String currentProcess; // "Excel Spreadsheets", "Manual Board", "Outdated Desktop App"
        private String painPoints;
        private String keyDecisionMaker;
        private String estimatedDealValue;

        public InstitutionProfile() {}

        public InstitutionProfile(String id, String name, String type, String city, int studentStrength, int facultyCount, int classrooms, int laboratories, String currentProcess, String painPoints, String keyDecisionMaker, String estimatedDealValue) {
            this.id = id;
            this.name = name;
            this.type = type;
            this.city = city;
            this.studentStrength = studentStrength;
            this.facultyCount = facultyCount;
            this.classrooms = classrooms;
            this.laboratories = laboratories;
            this.currentProcess = currentProcess;
            this.painPoints = painPoints;
            this.keyDecisionMaker = keyDecisionMaker;
            this.estimatedDealValue = estimatedDealValue;
        }

        // Getters and Setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }
        public int getStudentStrength() { return studentStrength; }
        public void setStudentStrength(int studentStrength) { this.studentStrength = studentStrength; }
        public int getFacultyCount() { return facultyCount; }
        public void setFacultyCount(int facultyCount) { this.facultyCount = facultyCount; }
        public int getClassrooms() { return classrooms; }
        public void setClassrooms(int classrooms) { this.classrooms = classrooms; }
        public int getLaboratories() { return laboratories; }
        public void setLaboratories(int laboratories) { this.laboratories = laboratories; }
        public String getCurrentProcess() { return currentProcess; }
        public void setCurrentProcess(String currentProcess) { this.currentProcess = currentProcess; }
        public String getPainPoints() { return painPoints; }
        public void setPainPoints(String painPoints) { this.painPoints = painPoints; }
        public String getKeyDecisionMaker() { return keyDecisionMaker; }
        public void setKeyDecisionMaker(String keyDecisionMaker) { this.keyDecisionMaker = keyDecisionMaker; }
        public String getEstimatedDealValue() { return estimatedDealValue; }
        public void setEstimatedDealValue(String estimatedDealValue) { this.estimatedDealValue = estimatedDealValue; }
    }

    public static class CompetitorAnalysis {
        private String solutionName;
        private String solutionType;
        private String approximatePricing;
        private String keyStrengths;
        private String keyGaps;
        private String ourAdvantage;

        public CompetitorAnalysis() {}

        public CompetitorAnalysis(String solutionName, String solutionType, String approximatePricing, String keyStrengths, String keyGaps, String ourAdvantage) {
            this.solutionName = solutionName;
            this.solutionType = solutionType;
            this.approximatePricing = approximatePricing;
            this.keyStrengths = keyStrengths;
            this.keyGaps = keyGaps;
            this.ourAdvantage = ourAdvantage;
        }

        public String getSolutionName() { return solutionName; }
        public void setSolutionName(String solutionName) { this.solutionName = solutionName; }
        public String getSolutionType() { return solutionType; }
        public void setSolutionType(String solutionType) { this.solutionType = solutionType; }
        public String getApproximatePricing() { return approximatePricing; }
        public void setApproximatePricing(String approximatePricing) { this.approximatePricing = approximatePricing; }
        public String getKeyStrengths() { return keyStrengths; }
        public void setKeyStrengths(String keyStrengths) { this.keyStrengths = keyStrengths; }
        public String getKeyGaps() { return keyGaps; }
        public void setKeyGaps(String keyGaps) { this.keyGaps = keyGaps; }
        public String getOurAdvantage() { return ourAdvantage; }
        public void setOurAdvantage(String ourAdvantage) { this.ourAdvantage = ourAdvantage; }
    }

    public static class RoiSummary {
        private String manualHoursPerSemester;
        private String systemTimeMinutes;
        private String clashReductionRate;
        private String facultySatisfactionIncrease;
        private String annualCostSavings;

        public RoiSummary() {}

        public RoiSummary(String manualHoursPerSemester, String systemTimeMinutes, String clashReductionRate, String facultySatisfactionIncrease, String annualCostSavings) {
            this.manualHoursPerSemester = manualHoursPerSemester;
            this.systemTimeMinutes = systemTimeMinutes;
            this.clashReductionRate = clashReductionRate;
            this.facultySatisfactionIncrease = facultySatisfactionIncrease;
            this.annualCostSavings = annualCostSavings;
        }

        public String getManualHoursPerSemester() { return manualHoursPerSemester; }
        public void setManualHoursPerSemester(String manualHoursPerSemester) { this.manualHoursPerSemester = manualHoursPerSemester; }
        public String getSystemTimeMinutes() { return systemTimeMinutes; }
        public void setSystemTimeMinutes(String systemTimeMinutes) { this.systemTimeMinutes = systemTimeMinutes; }
        public String getClashReductionRate() { return clashReductionRate; }
        public void setClashReductionRate(String clashReductionRate) { this.clashReductionRate = clashReductionRate; }
        public String getFacultySatisfactionIncrease() { return facultySatisfactionIncrease; }
        public void setFacultySatisfactionIncrease(String facultySatisfactionIncrease) { this.facultySatisfactionIncrease = facultySatisfactionIncrease; }
        public String getAnnualCostSavings() { return annualCostSavings; }
        public void setAnnualCostSavings(String annualCostSavings) { this.annualCostSavings = annualCostSavings; }
    }

    public MarketResearchDto() {}

    public List<InstitutionProfile> getTargetInstitutions() { return targetInstitutions; }
    public void setTargetInstitutions(List<InstitutionProfile> targetInstitutions) { this.targetInstitutions = targetInstitutions; }
    public List<CompetitorAnalysis> getCompetitorComparison() { return competitorComparison; }
    public void setCompetitorComparison(List<CompetitorAnalysis> competitorComparison) { this.competitorComparison = competitorComparison; }
    public RoiSummary getRoiSummary() { return roiSummary; }
    public void setRoiSummary(RoiSummary roiSummary) { this.roiSummary = roiSummary; }
    public List<String> getPitchTalkingPoints() { return pitchTalkingPoints; }
    public void setPitchTalkingPoints(List<String> pitchTalkingPoints) { this.pitchTalkingPoints = pitchTalkingPoints; }
}
