package com.taia2.tabojava.solver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class TSPProblem {
    private final List<String> cities;
    private final int[][] matrix;
    private final int n;
    private final Random random;

    public TSPProblem(List<String> cities, int[][] matrix) {
        this.cities = List.copyOf(cities);
        this.matrix = matrix;
        this.n = cities.size();
        this.random = new Random();
    }

    public List<String> getCities() {
        return cities;
    }

    public int size() {
        return n;
    }

    public int[] randomRoute() {
        List<Integer> base = new ArrayList<>(Math.max(0, n - 1));
        for (int i = 1; i < n; i++) {
            base.add(i);
        }
        Collections.shuffle(base, random);

        int[] route = new int[n];
        if (n == 0) {
            return route;
        }

        route[0] = 0;
        for (int i = 1; i < n; i++) {
            route[i] = base.get(i - 1);
        }
        return route;
    }

    public double routeCost(int[] route) {
        double total = 0.0;
        for (int i = 0; i < n; i++) {
            int from = route[i];
            int to = route[(i + 1) % n];
            total += matrix[from][to];
        }
        return total;
    }

    public int distanceBetween(int fromCityIndex, int toCityIndex) {
        return matrix[fromCityIndex][toCityIndex];
    }

    public int[] generateNeighbor(int[] route) {
        int[] next = route.clone();
        if (n <= 2) {
            return next;
        }

        // Keep city 0 fixed at index 0 so all tours start from city 0.
        int i = 1 + random.nextInt(n - 1);
        int j = 1 + random.nextInt(n - 1);
        while (j == i) {
            j = 1 + random.nextInt(n - 1);
        }

        int tmp = next[i];
        next[i] = next[j];
        next[j] = tmp;
        return next;
    }

    public Random getRandom() {
        return random;
    }
}
