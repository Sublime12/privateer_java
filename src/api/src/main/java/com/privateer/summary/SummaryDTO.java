package com.privateer.summary;

import java.util.List;
import java.util.Map;

public class SummaryDTO {
    private List<Map<String, Object>> data;
    private List<Map<String, Object>> solves;
    private Integer points;
    private Integer rank;
    private List<Map<String, Object>> history;

    public SummaryDTO() {}

    public List<Map<String, Object>> getData() { return data; }
    public void setData(List<Map<String, Object>> data) { this.data = data; }

    public List<Map<String, Object>> getSolves() { return solves; }
    public void setSolves(List<Map<String, Object>> solves) { this.solves = solves; }

    public Integer getPoints() { return points; }
    public void setPoints(Integer points) { this.points = points; }

    public Integer getRank() { return rank; }
    public void setRank(Integer rank) { this.rank = rank; }

    public List<Map<String, Object>> getHistory() { return history; }
    public void setHistory(List<Map<String, Object>> history) { this.history = history; }
}
