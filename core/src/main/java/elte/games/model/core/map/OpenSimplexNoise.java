package elte.games.model.core.map;

/**
 * OpenSimplex Noise — a patent-free alternative to Perlin/Simplex noise.

 * Original algorithm by Kurt Spencer (public domain).
 * Simplified and cleaned up for this project.

 * HOW TO USE:
 *   OpenSimplexNoise noise = new OpenSimplexNoise(seed);
 *   double value = noise.eval(x * frequency, y * frequency);
 *   // value is always between -1.0 and +1.0

 * We scale it to 0.0–1.0 in MapGenerator like this:
 *   float zeroToOne = (float)(value + 1.0) / 2.0f;
 */
public class OpenSimplexNoise {

    private static final double STRETCH_CONSTANT_2D = -0.211324865405187; // (1/sqrt(2+1)-1)/2
    private static final double SQUISH_CONSTANT_2D  =  0.366025403784439; // (sqrt(2+1)-1)/2
    private static final double NORM_CONSTANT_2D    =  47.0;

    private final short[] perm;
    private final short[] permGradIndex2D;

    private static final byte[] GRADIENTS_2D = {
        5,  2,  2,  5,
        -5,  2, -2,  5,
        5, -2,  2, -5,
        -5, -2, -2, -5,
    };

    public OpenSimplexNoise(long seed) {
        perm              = new short[256];
        permGradIndex2D   = new short[256];
        short[] source    = new short[256];
        for (short i = 0; i < 256; i++) source[i] = i;

        seed = seed * 6364136223846793005L + 1442695040888963407L;
        seed = seed * 6364136223846793005L + 1442695040888963407L;
        seed = seed * 6364136223846793005L + 1442695040888963407L;

        for (int i = 255; i >= 0; i--) {
            seed = seed * 6364136223846793005L + 1442695040888963407L;
            int r = (int)((seed + 31) % (i + 1));
            if (r < 0) r += (i + 1);
            perm[i]            = source[r];
            permGradIndex2D[i] = (short)((perm[i] % (GRADIENTS_2D.length / 2)) * 2);
            source[r]          = source[i];
        }
    }

    /** Returns a smooth value between -1.0 and 1.0 for the given (x, y) coordinate. */
    public double eval(double x, double y) {
        double stretchOffset = (x + y) * STRETCH_CONSTANT_2D;
        double xs = x + stretchOffset;
        double ys = y + stretchOffset;

        int xsb = fastFloor(xs);
        int ysb = fastFloor(ys);

        double squishOffset = (xsb + ysb) * SQUISH_CONSTANT_2D;
        double xb = xsb + squishOffset;
        double yb = ysb + squishOffset;

        double xins = xs - xsb;
        double yins = ys - ysb;
        double inSum = xins + yins;

        double dx0 = x - xb;
        double dy0 = y - yb;

        double value = 0;

        // Contribution (1,0)
        double dx1 = dx0 - 1 - SQUISH_CONSTANT_2D;
        double dy1 = dy0 - 0 - SQUISH_CONSTANT_2D;
        double attn1 = 2 - dx1 * dx1 - dy1 * dy1;
        if (attn1 > 0) {
            attn1 *= attn1;
            value += attn1 * attn1 * extrapolate(xsb + 1, ysb, dx1, dy1);
        }

        // Contribution (0,1)
        double dx2 = dx0 - 0 - SQUISH_CONSTANT_2D;
        double dy2 = dy0 - 1 - SQUISH_CONSTANT_2D;
        double attn2 = 2 - dx2 * dx2 - dy2 * dy2;
        if (attn2 > 0) {
            attn2 *= attn2;
            value += attn2 * attn2 * extrapolate(xsb, ysb + 1, dx2, dy2);
        }

        if (inSum <= 1) {
            // Inside the triangle at (0,0)
            double zins = 1 - inSum;
            if (zins > xins || zins > yins) {
                if (xins > yins) {
                    double dxExt = dx0 + 1;
                    double dyExt = dy0 - 1;
                    double attn  = 2 - dxExt * dxExt - dyExt * dyExt;
                    if (attn > 0) { attn *= attn; value += attn * attn * extrapolate(xsb - 1, ysb + 1, dxExt, dyExt); }
                } else {
                    double dxExt = dx0 - 1;
                    double dyExt = dy0 + 1;
                    double attn  = 2 - dxExt * dxExt - dyExt * dyExt;
                    if (attn > 0) { attn *= attn; value += attn * attn * extrapolate(xsb + 1, ysb - 1, dxExt, dyExt); }
                }
            } else {
                double dxExt = dx0 - 1 - 2 * SQUISH_CONSTANT_2D;
                double dyExt = dy0 - 1 - 2 * SQUISH_CONSTANT_2D;
                double attn  = 2 - dxExt * dxExt - dyExt * dyExt;
                if (attn > 0) { attn *= attn; value += attn * attn * extrapolate(xsb + 1, ysb + 1, dxExt, dyExt); }
            }

            // Contribution (0,0)
            double attn0 = 2 - dx0 * dx0 - dy0 * dy0;
            if (attn0 > 0) {
                attn0 *= attn0;
                value += attn0 * attn0 * extrapolate(xsb, ysb, dx0, dy0);
            }

        } else {
            // Inside the triangle at (1,1)
            double zins = 2 - inSum;
            if (zins < xins || zins < yins) {
                if (xins > yins) {
                    double dxExt = dx0 + 1 - 2 * SQUISH_CONSTANT_2D;
                    double dyExt = dy0 - 1 - 2 * SQUISH_CONSTANT_2D;
                    double attn  = 2 - dxExt * dxExt - dyExt * dyExt;
                    if (attn > 0) { attn *= attn; value += attn * attn * extrapolate(xsb - 1, ysb + 1, dxExt, dyExt); }
                } else {
                    double dxExt = dx0 - 1 - 2 * SQUISH_CONSTANT_2D;
                    double dyExt = dy0 + 1 - 2 * SQUISH_CONSTANT_2D;
                    double attn  = 2 - dxExt * dxExt - dyExt * dyExt;
                    if (attn > 0) { attn *= attn; value += attn * attn * extrapolate(xsb + 1, ysb - 1, dxExt, dyExt); }
                }
            } else {
                double dxExt = dx0;
                double dyExt = dy0;
                double attn  = 2 - dxExt * dxExt - dyExt * dyExt;
                if (attn > 0) { attn *= attn; value += attn * attn * extrapolate(xsb, ysb, dxExt, dyExt); }
            }

            // Contribution (1,1)
            double dx3 = dx0 - 1 - 2 * SQUISH_CONSTANT_2D;
            double dy3 = dy0 - 1 - 2 * SQUISH_CONSTANT_2D;
            double attn3 = 2 - dx3 * dx3 - dy3 * dy3;
            if (attn3 > 0) {
                attn3 *= attn3;
                value += attn3 * attn3 * extrapolate(xsb + 1, ysb + 1, dx3, dy3);
            }
        }

        return value / NORM_CONSTANT_2D;
    }

    private double extrapolate(int xsb, int ysb, double dx, double dy) {
        int index = permGradIndex2D[(perm[xsb & 0xFF] + ysb) & 0xFF];
        return GRADIENTS_2D[index] * dx + GRADIENTS_2D[index + 1] * dy;
    }

    private static int fastFloor(double x) {
        int xi = (int) x;
        return x < xi ? xi - 1 : xi;
    }
}
