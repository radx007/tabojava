package com.taia2.tabojava.ui.fx;

import com.taia2.tabojava.config.TaboConfig;
import com.taia2.tabojava.model.ProblemData;
import com.taia2.tabojava.solver.TaboState;
import com.taia2.tabojava.solver.TaboSearch;
import com.taia2.tabojava.solver.TSPProblem;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.Slider;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public final class TaboSearchFxApp extends Application {
    private static final Logger LOG = LoggerFactory.getLogger(TaboSearchFxApp.class);

    @Override
    public void start(Stage stage) {
        TSPProblem problem = new TSPProblem(ProblemData.CITIES, ProblemData.DISTANCE_MATRIX);
        TaboSearch solver = new TaboSearch(problem);
        solver.reset();

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #141922;");

        Canvas canvas = new Canvas();
        canvas.widthProperty().bind(root.widthProperty().subtract(420));
        canvas.heightProperty().bind(root.heightProperty());

        VBox sidePanel = buildSidePanel();
        root.setCenter(canvas);
        root.setRight(sidePanel);

        Scene scene = new Scene(root, TaboConfig.WINDOW_WIDTH, TaboConfig.WINDOW_HEIGHT);

        stage.setTitle("TSP Tabu Search - Real-Time UI");
        stage.setScene(scene);

        UIState uiState = new UIState();
        uiState.iterationsPerSecond = TaboConfig.UI_ITERATIONS_PER_SECOND;

        Slider speedSlider = (Slider) sidePanel.lookup("#solverSpeedSlider");
        Label speedValue = (Label) sidePanel.lookup("#solverSpeedValue");
        CheckBox showCurrentRouteCheck = (CheckBox) sidePanel.lookup("#showCurrentRouteCheck");
        CheckBox showLabelsCheck = (CheckBox) sidePanel.lookup("#showLabelsCheck");
        Label statusLabel = (Label) sidePanel.lookup("#statusLabel");
        Label tempLabel = (Label) sidePanel.lookup("#tempLabel");
        Label bestCostLabel = (Label) sidePanel.lookup("#bestCostLabel");
        Label currentCostLabel = (Label) sidePanel.lookup("#currentCostLabel");
        Label iterLabel = (Label) sidePanel.lookup("#iterLabel");
        Label stepLabel = (Label) sidePanel.lookup("#stepLabel");
        Label updatesLabel = (Label) sidePanel.lookup("#updatesLabel");
        Label selectedDistanceLabel = (Label) sidePanel.lookup("#selectedDistanceLabel");
        Label matrixHintLabel = (Label) sidePanel.lookup("#matrixHintLabel");
        Label bestRouteLiveLabel = (Label) sidePanel.lookup("#bestRouteLiveLabel");

        speedSlider.setMin(TaboConfig.UI_MIN_ITERATIONS_PER_SECOND);
        speedSlider.setMax(TaboConfig.UI_MAX_ITERATIONS_PER_SECOND);
        speedSlider.setValue(TaboConfig.UI_ITERATIONS_PER_SECOND);
        speedSlider.valueProperty().addListener((obs, oldV, newV) -> {
            uiState.iterationsPerSecond = newV.doubleValue();
            speedValue.setText(String.format("Solver speed: %.2f iter/s", uiState.iterationsPerSecond));
        });
        speedValue.setText(String.format("Solver speed: %.2f iter/s", uiState.iterationsPerSecond));

        showCurrentRouteCheck.selectedProperty().addListener((obs, oldV, newV) -> uiState.showCurrentRoute = newV);
        showLabelsCheck.selectedProperty().addListener((obs, oldV, newV) -> uiState.showCityLabels = newV);

        canvas.setFocusTraversable(true);
        canvas.setOnMouseClicked(e -> {
            int nearest = findNearestCity(uiState.cityPositions, e.getX(), e.getY(), 14.0);
            if (nearest >= 0) {
                if (uiState.selectedFrom < 0) {
                    uiState.selectedFrom = nearest;
                    uiState.selectedTo = -1;
                } else if (uiState.selectedTo < 0) {
                    uiState.selectedTo = nearest;
                } else {
                    uiState.selectedFrom = nearest;
                    uiState.selectedTo = -1;
                }
            }
        });

        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.SPACE) {
                uiState.paused = !uiState.paused;
            } else if (e.getCode() == KeyCode.R) {
                solver.reset();
                uiState.iterationBudget = 0.0;
                uiState.paused = false;
            } else if (e.getCode() == KeyCode.C) {
                uiState.showCurrentRoute = !uiState.showCurrentRoute;
                showCurrentRouteCheck.setSelected(uiState.showCurrentRoute);
            } else if (e.getCode() == KeyCode.L) {
                uiState.showCityLabels = !uiState.showCityLabels;
                showLabelsCheck.setSelected(uiState.showCityLabels);
            } else if (e.getCode() == KeyCode.UP) {
                speedSlider.setValue(Math.min(speedSlider.getValue() * 1.5, speedSlider.getMax()));
            } else if (e.getCode() == KeyCode.DOWN) {
                speedSlider.setValue(Math.max(speedSlider.getValue() / 1.5, speedSlider.getMin()));
            }
        });

        AnimationTimer timer = new AnimationTimer() {
            private long lastNanos = 0L;

            @Override
            public void handle(long now) {
                if (lastNanos == 0L) {
                    lastNanos = now;
                    return;
                }
                double dt = (now - lastNanos) / 1_000_000_000.0;
                lastNanos = now;

                if (!uiState.paused && !solver.isFinished()) {
                    uiState.iterationBudget += uiState.iterationsPerSecond * dt;
                    int stepCount = (int) uiState.iterationBudget;
                    if (stepCount > 0) {
                        solver.runSteps(stepCount);
                        uiState.iterationBudget -= stepCount;
                    }
                }

                TaboState state = solver.getState();
                drawFrame(canvas.getGraphicsContext2D(), canvas.getWidth(), canvas.getHeight(), problem, state, uiState);

                int cityCount = Math.max(1, state.currentRoute().length);
                int saSteps = state.totalIterations();
                int tourIterations = saSteps / cityCount;

                statusLabel.setText("Status: " + (uiState.paused ? "Paused" : (state.finished() ? "Completed" : "Running")));
                tempLabel.setText("Tabu Tenure: " + state.tabuTenure());
                bestCostLabel.setText(String.format("Best cost: %.2f", state.bestCost()));
                currentCostLabel.setText(String.format("Current cost: %.2f", state.currentCost()));
                iterLabel.setText("Iterations (full tours): " + tourIterations);
                stepLabel.setText("Total Iterations: " + saSteps);
                if (state.bestUpdates() == 0) {
                    updatesLabel.setText("Best updates: 0 (last at -)");
                } else {
                    int lastStep = state.lastImprovementIteration();
                    int lastTour = lastStep < 0 ? -1 : (lastStep / cityCount);
                    updatesLabel.setText("Best updates: " + state.bestUpdates() + " (last at tour " + lastTour + ", step " + lastStep + ")");
                }

                if (uiState.selectedFrom >= 0 && uiState.selectedTo >= 0) {
                    int d = problem.distanceBetween(uiState.selectedFrom, uiState.selectedTo);
                    selectedDistanceLabel.setText(
                        "distance[" + uiState.selectedFrom + "][" + uiState.selectedTo + "] = " + d
                    );
                    matrixHintLabel.setText("Row i -> source city index i, Column j -> target city index j");
                } else if (uiState.selectedFrom >= 0) {
                    selectedDistanceLabel.setText("Selected from city index: " + uiState.selectedFrom + " (pick target city)");
                    matrixHintLabel.setText("Click a second city to inspect distance[i][j]");
                } else {
                    selectedDistanceLabel.setText("Click city i then city j to inspect distance[i][j]");
                    matrixHintLabel.setText("Matrix meaning: row i = source city, column j = destination city");
                }

                bestRouteLiveLabel.setText("Best route: " + formatRoute(problem, state.bestRoute()));
            }
        };

        stage.setOnCloseRequest(evt -> {
            timer.stop();
            TaboState state = solver.getState();
            StringBuilder sb = new StringBuilder("Best route: ");
            for (int i = 0; i < state.bestRoute().length; i++) {
                int idx = state.bestRoute()[i];
                sb.append(problem.getCities().get(idx)).append(" -> ");
            }
            if (state.bestRoute().length > 0) {
                sb.append(problem.getCities().get(state.bestRoute()[0]));
            }
            LOG.info(sb.toString());
            LOG.info("Total distance: {}", state.bestCost());
        });

        stage.show();
        canvas.requestFocus();
        timer.start();
    }

    private VBox buildSidePanel() {
        VBox side = new VBox(8);
        side.setPadding(new Insets(14));
        side.setPrefWidth(420);
        side.setStyle("-fx-background-color: #10141C;");

        Label title = new Label("Tabu Search");
        title.setTextFill(Color.web("#EEF2F8"));
        title.setFont(Font.font("Consolas", 22));

        Label statusL = keyValueLabel("Status", "Running", "statusLabel");
        Label tempL = keyValueLabel("Tabu Tenure", "0", "tempLabel");
        Label bestCostL = keyValueLabel("Best cost", "0", "bestCostLabel");
        Label currentCostL = keyValueLabel("Current cost", "0", "currentCostLabel");
        Label iterL = keyValueLabel("Iterations (full tours)", "0", "iterLabel");
        Label stepL = keyValueLabel("Total Iterations", "0", "stepLabel");
        Label updatesL = keyValueLabel("Best updates", "0", "updatesLabel");

        Label sliderTitle = new Label("Solver speed (iter/s)");
        sliderTitle.setTextFill(Color.web("#DCE8F8"));
        sliderTitle.setFont(Font.font("Consolas", 14));

        Slider speedSlider = new Slider();
        speedSlider.setId("solverSpeedSlider");

        Label speedValue = new Label("0");
        speedValue.setId("solverSpeedValue");
        speedValue.setTextFill(Color.web("#B3C9E1"));
        speedValue.setFont(Font.font("Consolas", 13));

        CheckBox showCurrent = new CheckBox("Show current route (purple)");
        showCurrent.setId("showCurrentRouteCheck");
        styleCheck(showCurrent);

        CheckBox showLabels = new CheckBox("Show city names");
        showLabels.setId("showLabelsCheck");
        styleCheck(showLabels);

        Label matrixTitle = new Label("Distance Matrix Inspector");
        matrixTitle.setTextFill(Color.web("#E2EEFC"));
        matrixTitle.setFont(Font.font("Consolas", 16));

        Label selectedDistance = new Label();
        selectedDistance.setId("selectedDistanceLabel");
        selectedDistance.setWrapText(true);
        selectedDistance.setTextFill(Color.web("#CFE3FA"));
        selectedDistance.setFont(Font.font("Consolas", 13));

        Label matrixHint = new Label();
        matrixHint.setId("matrixHintLabel");
        matrixHint.setWrapText(true);
        matrixHint.setTextFill(Color.web("#9EB6D1"));
        matrixHint.setFont(Font.font("Consolas", 12));

        Label bestRouteLive = new Label();
        bestRouteLive.setId("bestRouteLiveLabel");
        bestRouteLive.setWrapText(true);
        bestRouteLive.setTextFill(Color.web("#CFE3FA"));
        bestRouteLive.setFont(Font.font("Consolas", 12));
        bestRouteLive.setText("Best route: -");

        Label legend = new Label(
            "Legend\n"
                + "Gray links: fixed city graph\n"
                + "Orange: best route so far\n"
                + "Purple: current explored route\n"
                + "Green: active move"
        );
        legend.setTextFill(Color.web("#C9DDF2"));
        legend.setFont(Font.font("Consolas", 12));

        Label controls = new Label(
            "Controls\n"
                + "SPACE pause/resume\n"
                + "R restart\n"
                + "C toggle current route\n"
                + "L toggle labels\n"
                + "UP/DOWN solver speed"
        );
        controls.setTextFill(Color.web("#B9D1EB"));
        controls.setFont(Font.font("Consolas", 12));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        side.getChildren().addAll(
            title,
            new Separator(),
            statusL, tempL, bestCostL, currentCostL, iterL, stepL, updatesL,
            new Separator(),
            sliderTitle, speedSlider, speedValue,
            showCurrent,
            showLabels,
            new Separator(),
            matrixTitle,
            selectedDistance,
            matrixHint,
            bestRouteLive,
            spacer,
            legend,
            controls
        );
        return side;
    }

    private Label keyValueLabel(String key, String value, String valueId) {
        Label label = new Label(key + ": " + value);
        label.setTextFill(Color.web("#C7DAEE"));
        label.setFont(Font.font("Consolas", 13));
        label.setId(valueId);
        return label;
    }

    private void styleCheck(CheckBox c) {
        c.setTextFill(Color.web("#CFE1F3"));
        c.setFont(Font.font("Consolas", 13));
    }

    private String formatRoute(TSPProblem problem, int[] route) {
        if (route == null || route.length == 0) {
            return "-";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < route.length; i++) {
            int cityIndex = route[i];
            sb.append(problem.getCities().get(cityIndex));
            sb.append(" -> ");
        }
        sb.append(problem.getCities().get(route[0]));
        return sb.toString();
    }

    private int findNearestCity(List<Point2D> points, double x, double y, double maxDist) {
        int nearest = -1;
        double best = maxDist;
        for (int i = 0; i < points.size(); i++) {
            Point2D p = points.get(i);
            double d = p.distance(x, y);
            if (d <= best) {
                best = d;
                nearest = i;
            }
        }
        return nearest;
    }

    private void drawFrame(GraphicsContext gc, double w, double h, TSPProblem problem, TaboState state, UIState uiState) {
        gc.setFill(Color.web("#141922"));
        gc.fillRect(0, 0, w, h);

        double mapX = 16;
        double mapY = 16;
        double mapW = Math.max(10, w - 32);
        double mapH = Math.max(10, h - 32);

        gc.setFill(Color.web("#17212E"));
        gc.fillRoundRect(mapX, mapY, mapW, mapH, 16, 16);

        gc.setStroke(Color.web("#5A687D"));
        gc.setLineWidth(2);
        gc.strokeRoundRect(mapX, mapY, mapW, mapH, 16, 16);

        Rectangle2D inner = new Rectangle2D(mapX + 34, mapY + 34, Math.max(10, mapW - 68), Math.max(10, mapH - 68));
        uiState.cityPositions = FxCityLayout.buildFixedPositions(problem.getCities(), inner);

        drawFixedLinks(gc, uiState.cityPositions, Color.web("#314154"));
        drawSelectedDistanceLink(gc, uiState, Color.web("#7FD7FF"));

        if (uiState.showCurrentRoute) {
            drawRoute(gc, uiState.cityPositions, state.currentRoute(), Color.web("#BA55FF"), 2.0);
        }
        if (state.totalIterations() >= Math.max(1, state.currentRoute().length)) {
            drawRoute(gc, uiState.cityPositions, state.bestRoute(), Color.web("#FF7A00"), 3.0);
        }
        drawActiveSearch(gc, uiState, state, problem);
        drawCities(gc, uiState.cityPositions, problem.getCities(), uiState.showCityLabels, uiState.selectedFrom, uiState.selectedTo);
    }

    private void drawFixedLinks(GraphicsContext gc, List<Point2D> pts, Color color) {
        gc.setStroke(color);
        gc.setLineWidth(1.0);
        for (int i = 0; i < pts.size(); i++) {
            for (int j = i + 1; j < pts.size(); j++) {
                Point2D a = pts.get(i);
                Point2D b = pts.get(j);
                gc.strokeLine(a.getX(), a.getY(), b.getX(), b.getY());
            }
        }
    }

    private void drawSelectedDistanceLink(GraphicsContext gc, UIState uiState, Color color) {
        if (uiState.selectedFrom < 0 || uiState.selectedTo < 0) {
            return;
        }
        Point2D a = uiState.cityPositions.get(uiState.selectedFrom);
        Point2D b = uiState.cityPositions.get(uiState.selectedTo);
        gc.setStroke(color);
        gc.setLineWidth(3.5);
        gc.strokeLine(a.getX(), a.getY(), b.getX(), b.getY());
    }

    private void drawRoute(GraphicsContext gc, List<Point2D> pts, int[] route, Color color, double width) {
        if (route == null || route.length < 2) {
            return;
        }
        gc.setStroke(color);
        gc.setLineWidth(width);
        for (int i = 0; i < route.length; i++) {
            Point2D a = pts.get(route[i]);
            Point2D b = pts.get(route[(i + 1) % route.length]);
            gc.strokeLine(a.getX(), a.getY(), b.getX(), b.getY());
        }
    }

    private void drawActiveSearch(GraphicsContext gc, UIState uiState, TaboState state, TSPProblem problem) {
        int[] route = state.currentRoute();
        if (route == null || route.length == 0) {
            return;
        }

        int edgeIndex = state.totalIterations() % route.length;

        int cityA = route[edgeIndex];
        int cityB = route[(edgeIndex + 1) % route.length];
        Point2D a = uiState.cityPositions.get(cityA);
        Point2D b = uiState.cityPositions.get(cityB);

        gc.setStroke(Color.web("#56FF7E"));
        gc.setLineWidth(5.0);
        gc.strokeLine(a.getX(), a.getY(), b.getX(), b.getY());

        gc.setFill(Color.web("#09E873"));
        gc.fillOval(a.getX() - 11, a.getY() - 11, 22, 22);
        gc.setFill(Color.web("#DCF8FF"));
        gc.fillOval(a.getX() - 5, a.getY() - 5, 10, 10);

        gc.setFill(Color.web("#E1FAE8"));
        gc.setFont(Font.font("Consolas", 14));
        int cityCount = Math.max(1, route.length);
        int tourIterations = state.totalIterations() / cityCount;
        gc.fillText(
            "Tour iteration " + tourIterations + " | SA step " + state.totalIterations() + " | Search node: "
                + problem.getCities().get(cityA) + " -> " + problem.getCities().get(cityB),
            28,
            Math.max(32, gc.getCanvas().getHeight() - 24)
        );
    }

    private void drawCities(
        GraphicsContext gc,
        List<Point2D> points,
        List<String> cities,
        boolean showLabels,
        int selectedFrom,
        int selectedTo
    ) {
        for (int i = 0; i < points.size(); i++) {
            Point2D p = points.get(i);

            Color fill = Color.web("#ECF4FA");
            if (i == selectedFrom) {
                fill = Color.web("#7FD7FF");
            } else if (i == selectedTo) {
                fill = Color.web("#FFD17F");
            }

            gc.setFill(fill);
            gc.fillOval(p.getX() - 8, p.getY() - 8, 16, 16);

            gc.setFill(Color.web("#1E2C3E"));
            gc.setFont(Font.font("Consolas", 12));
            gc.fillText(String.valueOf(i), p.getX() - 3, p.getY() + 4);

            if (showLabels) {
                gc.setFill(Color.web("#A8B4C4"));
                gc.fillText(cities.get(i), p.getX() + 11, p.getY() - 8);
            }
        }
    }

    private static final class UIState {
        boolean paused;
        boolean showCurrentRoute;
        boolean showCityLabels;
        int selectedFrom = -1;
        int selectedTo = -1;

        double iterationsPerSecond;
        double iterationBudget;

        List<Point2D> cityPositions = new ArrayList<>();
    }
}
