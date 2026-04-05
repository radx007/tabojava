package com.taia2.tabojava.solver;

import com.taia2.tabojava.config.TaboConfig;
import java.util.HashMap;
import java.util.Map;

public final class TaboSearch {
    private final TSPProblem problem;

    private int[] current;
    private double currentCost;
    private int[] best;
    private double bestCost;

    private Map<String, Integer> tabuList;
    private int totalIterations;
    private int bestUpdates;
    private int lastImprovementIteration;
    private boolean finished;

    public TaboSearch(TSPProblem problem) {
        this.problem = problem;
        this.tabuList = new HashMap<>();
    }

    public synchronized void reset() {
        current = problem.randomRoute();
        currentCost = problem.routeCost(current);

        best = current.clone();
        bestCost = currentCost;

        tabuList.clear();
        totalIterations = 0;
        bestUpdates = 0;
        lastImprovementIteration = -1;
        finished = false;
    }

    private String getOperationKey(int cityId1, int cityId2) {
        return Math.min(cityId1, cityId2) + "-" + Math.max(cityId1, cityId2);
    }

    public synchronized TaboState step() {
        if (current == null) {
            reset();
        }
        if (finished) {
            return getState();
        }

        int[] bestNeighbor = null;
        double bestNeighborCost = Double.MAX_VALUE;
        String bestNeighborMove = null;

        int n = current.length;

        // Generate neighborhood
        for (int k = 0; k < TaboConfig.NEIGHBORHOOD_SIZE; k++) {
            int i = 1 + problem.getRandom().nextInt(n - 1);
            int j = 1 + problem.getRandom().nextInt(n - 1);
            while (j == i && n > 2) {
                j = 1 + problem.getRandom().nextInt(n - 1);
            }

            int[] neighbor = current.clone();
            int tmp = neighbor[i];
            neighbor[i] = neighbor[j];
            neighbor[j] = tmp;

            double neighborCost = problem.routeCost(neighbor);
            String moveKey = getOperationKey(current[i], current[j]);

            boolean isTabu = tabuList.containsKey(moveKey) && tabuList.get(moveKey) > totalIterations;

            // Aspiration criterion: allow tabu move if it produces a strictly better solution than the overall best
            if (isTabu && neighborCost < bestCost) {
                isTabu = false;
            }

            if (!isTabu && neighborCost < bestNeighborCost) {
                bestNeighborCost = neighborCost;
                bestNeighbor = neighbor;
                bestNeighborMove = moveKey;
            }
        }

        if (bestNeighbor != null) {
            current = bestNeighbor;
            currentCost = bestNeighborCost;

            // Add back to tabu list
            tabuList.put(bestNeighborMove, totalIterations + TaboConfig.TABU_TENURE);

            if (currentCost < bestCost) {
                best = current.clone();
                bestCost = currentCost;
                bestUpdates++;
                lastImprovementIteration = totalIterations;
            }
        }

        totalIterations++;

        if (totalIterations >= TaboConfig.MAX_ITERATIONS) {
            finished = true;
        }

        return getState();
    }

    public synchronized TaboState runSteps(int maxSteps) {
        for (int i = 0; i < maxSteps; i++) {
            if (finished) {
                break;
            }
            step();
        }
        return getState();
    }

    public synchronized TaboState getState() {
        if (current == null) {
            reset();
        }
        return new TaboState(
            current.clone(),
            currentCost,
            best.clone(),
            bestCost,
            TaboConfig.TABU_TENURE,
            totalIterations,
            bestUpdates,
            lastImprovementIteration,
            finished
        );
    }

    public synchronized boolean isFinished() {
        return finished;
    }
}
