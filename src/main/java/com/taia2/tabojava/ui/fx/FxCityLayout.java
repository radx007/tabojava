package com.taia2.tabojava.ui.fx;

import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FxCityLayout {
    private record LatLon(double lat, double lon) {
    }

    private static final Map<String, LatLon> GEO = new HashMap<>();

    static {
        GEO.put("Alger", new LatLon(36.7538, 3.0588));
        GEO.put("Oran", new LatLon(35.6981, -0.6348));
        GEO.put("Constantine", new LatLon(36.3650, 6.6147));
        GEO.put("Annaba", new LatLon(36.9000, 7.7667));
        GEO.put("Blida", new LatLon(36.4700, 2.8300));
        GEO.put("Batna", new LatLon(35.5550, 6.1740));
        GEO.put("Setif", new LatLon(36.1900, 5.4100));
        GEO.put("Bejaia", new LatLon(36.7500, 5.0800));
        GEO.put("Tlemcen", new LatLon(34.8783, -1.3150));
        GEO.put("Skikda", new LatLon(36.8760, 6.9090));
        GEO.put("Biskra", new LatLon(34.8500, 5.7300));
        GEO.put("Ghardaia", new LatLon(32.4900, 3.6700));
        GEO.put("Ouargla", new LatLon(31.9500, 5.3200));
        GEO.put("El Oued", new LatLon(33.3700, 6.8600));
        GEO.put("Jijel", new LatLon(36.8200, 5.7600));
        GEO.put("Mostaganem", new LatLon(35.9300, 0.0900));
        GEO.put("Chlef", new LatLon(36.1700, 1.3300));
        GEO.put("Mascara", new LatLon(35.4000, 0.1400));
        GEO.put("Laghouat", new LatLon(33.8000, 2.8800));
        GEO.put("Tiaret", new LatLon(35.3700, 1.3200));
    }

    private FxCityLayout() {
    }

    public static List<Point2D> buildFixedPositions(List<String> cityNames, Rectangle2D mapArea) {
        List<Point2D> points = new ArrayList<>(cityNames.size());
        
        int n = cityNames.size();
        int cols = 5;
        int rows = (int) Math.ceil((double) n / cols);
        
        double padding = 80.0;
        double startX = mapArea.getMinX() + padding;
        double startY = mapArea.getMinY() + padding;
        double width = mapArea.getWidth() - 2 * padding;
        double height = mapArea.getHeight() - 2 * padding;
        
        double xStep = cols > 1 ? width / (cols - 1) : 0;
        double yStep = rows > 1 ? height / (rows - 1) : 0;
        
        for (int i = 0; i < n; i++) {
            int row = i / cols;
            int col = i % cols;
            
            double x = startX + col * xStep;
            double y = startY + row * yStep;
            points.add(new Point2D(x, y));
        }
        
        return points;
    }
}
