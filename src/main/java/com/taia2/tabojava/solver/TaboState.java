package com.taia2.tabojava.solver;

public final class TaboState {
    private final int[] currentRoute;
    private final double currentCost;
    private final int[] bestRoute;
    private final double bestCost;
    private final int tabuTenure;
    private final int totalIterations;
    private final int bestUpdates;
    private final int lastImprovementIteration;
    private final boolean finished;

    public TaboState(
        int[] currentRoute,
        double currentCost,
        int[] bestRoute,
        double bestCost,
        int tabuTenure,
        int totalIterations,
        int bestUpdates,
        int lastImprovementIteration,
        boolean finished
    ) {
        this.currentRoute = currentRoute;
        this.currentCost = currentCost;
        this.bestRoute = bestRoute;
        this.bestCost = bestCost;
        this.tabuTenure = tabuTenure;
        this.totalIterations = totalIterations;
        this.bestUpdates = bestUpdates;
        this.lastImprovementIteration = lastImprovementIteration;
        this.finished = finished;
    }

    public int[] currentRoute() { return currentRoute; }
    public double currentCost() { return currentCost; }
    public int[] bestRoute() { return bestRoute; }
    public double bestCost() { return bestCost; }
    public int tabuTenure() { return tabuTenure; }
    public int totalIterations() { return totalIterations; }
    public int bestUpdates() { return bestUpdates; }
    public int lastImprovementIteration() { return lastImprovementIteration; }
    public boolean finished() { return finished; }
}
