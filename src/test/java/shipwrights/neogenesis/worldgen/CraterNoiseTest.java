package shipwrights.neogenesis.worldgen;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CraterNoiseTest {

    @Test
    void craterNoiseMatchesReferenceAcrossCellBoundaries() {
        CraterNoiseSampler.NeighborhoodCache cache = new CraterNoiseSampler.NeighborhoodCache();
        int[] coordinates = {-97, -49, -48, -47, -1, 0, 1, 47, 48, 49, 97};

        for (int x : coordinates) {
            for (int z : coordinates) {
                assertEquals(referenceCrater(x, z, 24.0), CraterNoiseSampler.sample(x, z, 24.0, cache), 0.0);
            }
        }
    }

    @Test
    void multiCraterNoiseMatchesSumOfReferenceScales() {
        double[] scales = {24.0, 64.0, 192.0, 456.0};
        CraterNoiseSampler.NeighborhoodCache[] caches = new CraterNoiseSampler.NeighborhoodCache[scales.length];
        for (int i = 0; i < caches.length; i++) {
            caches[i] = new CraterNoiseSampler.NeighborhoodCache();
        }
        int[] coordinates = {-913, -97, -1, 0, 1, 97, 913};

        for (int x : coordinates) {
            for (int z : coordinates) {
                double expected = 0.0;
                for (double scale : scales) {
                    expected += referenceCrater(x, z, scale);
                }

                assertEquals(expected, CraterNoiseSampler.sampleMultiple(x, z, scales, caches), 0.0);
            }
        }
    }

    private static double referenceCrater(int x, int z, double scale) {
        double frequency = 0.5;
        double scaledX = frequency * x / scale;
        double scaledZ = frequency * z / scale;
        int cellX = (int) Math.floor(scaledX);
        int cellZ = (int) Math.floor(scaledZ);
        double minDistance = Double.MAX_VALUE;

        for (int offsetX = -1; offsetX <= 1; offsetX++) {
            for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                int neighborX = cellX + offsetX;
                int neighborZ = cellZ + offsetZ;
                long seed = hashCell(neighborX, neighborZ);
                double randomX = neighborX + lcgRandom(seed);
                double randomZ = neighborZ + lcgRandom(seed + 1);
                double sizeVariation = 0.7 + lcgRandom(seed + 2) * 0.6;
                double dx = (scaledX - randomX) / sizeVariation;
                double dz = (scaledZ - randomZ) / sizeVariation;
                minDistance = Math.min(minDistance, dx * dx + dz * dz);
            }
        }

        double crater = 12.0 * minDistance / (frequency * frequency);
        return scale / 1280.0 * (crater - 0.5) / Math.max(1.0, crater * crater * crater);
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