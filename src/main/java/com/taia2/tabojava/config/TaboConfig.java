package com.taia2.tabojava.config;

public final class TaboConfig {
    public static final int TABU_TENURE = 15;
    public static final int MAX_ITERATIONS = 10000;
    public static final int NEIGHBORHOOD_SIZE = 50;

    public static final int UI_FPS = 60;
    public static final double UI_ITERATIONS_PER_SECOND = 10.0;
    public static final double UI_MIN_ITERATIONS_PER_SECOND = 1.0;
    public static final double UI_MAX_ITERATIONS_PER_SECOND = 200.0;
    public static final double UI_SEARCH_EDGES_PER_SECOND = 0.6;

    public static final int WINDOW_WIDTH = 1680;
    public static final int WINDOW_HEIGHT = 980;

    private TaboConfig() {
    }
}