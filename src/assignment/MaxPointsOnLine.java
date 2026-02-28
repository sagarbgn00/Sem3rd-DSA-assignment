package assignment;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

// Finds the maximum number of points that lie on the same straight line
public class MaxPointsOnLine {

    public static int maxPoints(int[][] points) {
        int numPoints = points.length;
        if (numPoints <= 2) return numPoints;

        int maxPoints = 1;

        // Use each point as anchor and count slopes to other points
        for (int i = 0; i < numPoints; i++) {
            Map<NormalizedSlope, Integer> slopeCountMap = new HashMap<>();
            int samePointCount = 0;
            int maxPointsCurrent = 0;

            for (int j = i + 1; j < numPoints; j++) {
                int dx = points[j][0] - points[i][0];
                int dy = points[j][1] - points[i][1];

                // Same point, count as duplicate
                if (dx == 0 && dy == 0) {
                    samePointCount++;
                    continue;
                }

                // Reduce slope to simplest fraction
                int commonDivisor = gcd(dx, dy);
                dx /= commonDivisor;
                dy /= commonDivisor;

                // Normalize direction for consistent slope keys
                if (dx < 0) { dx = -dx; dy = -dy; }
                if (dx == 0) { dy = 1; }   // vertical
                if (dy == 0) { dx = 1; }   // horizontal

                NormalizedSlope slope = new NormalizedSlope(dx, dy);
                int updatedCount = slopeCountMap.getOrDefault(slope, 0) + 1;
                slopeCountMap.put(slope, updatedCount);
                maxPointsCurrent = Math.max(maxPointsCurrent, updatedCount);
            }

            // best slope count + anchor itself + duplicates
            maxPoints = Math.max(maxPoints, maxPointsCurrent + 1 + samePointCount);
        }

        return maxPoints;
    }

    // GCD using Euclidean algorithm
    private static int gcd(int a, int b) {
        a = Math.abs(a);
        b = Math.abs(b);
        if (a == 0) return b == 0 ? 1 : b;
        while (b != 0) {
            int remainder = a % b;
            a = b;
            b = remainder;
        }
        return a == 0 ? 1 : a;
    }

    public static void main(String[] args) {
        System.out.println(maxPoints(new int[][]{{1, 1}, {2, 2}, {3, 3}}));           // expected: 3
        System.out.println(maxPoints(new int[][]{{1, 1}, {3, 2}, {5, 3}, {4, 1}, {2, 3}, {1, 4}})); // expected: 4
    }

    // Slope as a normalized reduced fraction for use as HashMap key
    private static final class NormalizedSlope {
        final int deltaX, deltaY;

        NormalizedSlope(int deltaX, int deltaY) {
            this.deltaX = deltaX;
            this.deltaY = deltaY;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof NormalizedSlope)) return false;
            NormalizedSlope that = (NormalizedSlope) other;
            return deltaX == that.deltaX && deltaY == that.deltaY;
        }

        @Override
        public int hashCode() {
            return Objects.hash(deltaX, deltaY);
        }
    }
}