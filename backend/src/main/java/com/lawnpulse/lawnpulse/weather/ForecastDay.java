package com.lawnpulse.lawnpulse.weather;

public class ForecastDay {
    private String day;
    private String condition;
    private int highF;
    private int lowF;
    private int precipitationChance;

    public ForecastDay() {
    }

    public ForecastDay(String day, String condition, int highF, int lowF, int precipitationChance) {
        this.day = day;
        this.condition = condition;
        this.highF = highF;
        this.lowF = lowF;
        this.precipitationChance = precipitationChance;
    }

    public String getDay() {
        return day;
    }

    public void setDay(String day) {
        this.day = day;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public int getHighF() {
        return highF;
    }

    public void setHighF(int highF) {
        this.highF = highF;
    }

    public int getLowF() {
        return lowF;
    }

    public void setLowF(int lowF) {
        this.lowF = lowF;
    }

    public int getPrecipitationChance() {
        return precipitationChance;
    }

    public void setPrecipitationChance(int precipitationChance) {
        this.precipitationChance = precipitationChance;
    }
}
