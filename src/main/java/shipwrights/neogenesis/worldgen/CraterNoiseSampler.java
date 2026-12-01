package shipwrights.neogenesis.worldgen;

import static java.lang.Math.max;

final class CraterNoiseSampler {

    private CraterNoiseSampler() {}

    static double sample(int x, int z, double scale, NeighborhoodCache cache) {
        return sample(x, z, scale, cache, true);
    }

    static double sampleMulti(int x, int z, double scale, NeighborhoodCache cache) {
        return sample(x, z, scale, cache, false);
    }

    static double sampleMultiple(int x, int z, double[] scales, NeighborhoodCache[] caches) {
        double total = 0.0;
        for (int i = 0; i < scales.length; i++) {
            total += sampleMulti(x, z, scales[i], caches[i]);
        }
        return total;
    }

    private static double sample(int x, int z, double scale, NeighborhoodCache cache, boolean useMathMin) {
        double frequency = 0.5;
        double scaledX = frequency * x / scale;
        double scaledZ = frequency * z / scale;
        int cellX = (int) Math.floor(scaledX);
        int cellZ = (int) Math.floor(scaledZ);
        cache.prepare(cellX, cellZ);

        double minDistance = Double.MAX_VALUE;
        for (int i = 0; i < cache.randomX.length; i++) {
            double dx = (scaledX - cache.randomX[i]) / cache.sizeVariation[i];
            double dz = (scaledZ - cache.randomZ[i]) / cache.sizeVariation[i];
            double distance = dx * dx + dz * dz;
            if (useMathMin) {
                minDistance = Math.min(minDistance, distance);
            } else if (distance < minDistance) {
                minDistance = distance;
            }
        }

        double crater = 12.0 * minDistance / (frequency * frequency);
        return scale / 1280.0 * (crater - 0.5) / max(1.0, crater * crater * crater);
    }

    static final class NeighborhoodCache {
        private final double[] randomX = new double[9];
        private final double[] randomZ = new double[9];
        private final double[] sizeVariation = new double[9];
        private int cellX;
        private int cellZ;
        private boolean initialized;

        private void prepare(int cellX, int cellZ) {
            if (this.initialized && this.cellX == cellX && this.cellZ == cellZ) {
                return;
            }

            this.cellX = cellX;
            this.cellZ = cellZ;
            this.initialized = true;

            int index = 0;
            for (int offsetX = -1; offsetX <= 1; offsetX++) {
                for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                    int neighborX = cellX + offsetX;
                    int neighborZ = cellZ + offsetZ;
                    long seed = hashCell(neighborX, neighborZ);
                    this.randomX[index] = neighborX + lcgRandom(seed);
                    this.randomZ[index] = neighborZ + lcgRandom(seed + 1);
                    this.sizeVariation[index] = 0.7 + lcgRandom(seed + 2) * 0.6;
                    index++;
                }
            }
        }

        private static long hashCell(int x, int z) {
            long hash = x * 374761393L + z * 668265263L;
            hash = (hash ^ (hash >> 13)) * 1274126177L;
            return hash ^ (hash >> 16);
        }

        private static double lcgRandom(long seed) {
            seed = (seed * 1103515245L + 12345L) & 0x7FFFFFFFL;
            return (double) seed / (double) 0x7FFFFFFFL;
        }
    }
}