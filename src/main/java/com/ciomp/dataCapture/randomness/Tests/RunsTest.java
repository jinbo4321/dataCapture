package com.ciomp.dataCapture.randomness.Tests;

import java.util.List;

import static java.lang.Math.abs;
import static java.lang.Math.sqrt;
import static org.apache.commons.math3.special.Erf.erfc;

/**
 * 游程总数
 * */
public class RunsTest {
    public static double[] run(List<Integer> bits) {
        if (bits.size() == 0) {
            System.out.println("RunsTest:args wrong");
            return new double[]{-1, -1};
        }
        int n = bits.size();
        double Pi = 0;
        double V;
        double V_;
        int V_obs = 1;
        double P;
        double Q;

        for (int i = 0; i < n - 1; i++) {
            if (bits.get(i) != bits.get(i + 1)) V_obs++;
            if (!(bits.get(i)==0)) Pi++;
        }
        if (!(bits.get(n - 1)==0)) Pi++;
        Pi /= n;
        V = abs(V_obs - 2.0 * n * Pi * (1.0 - Pi)) / (2.0 * sqrt(n) * Pi * (1.0 - Pi));
        V_ = (V_obs - 2.0 * n * Pi * (1.0 - Pi)) / (2.0 * sqrt(n) * Pi * (1.0 - Pi));
        P = erfc(V / sqrt(2));
        Q = erfc(V_ / sqrt(2)) / 2;
        return new double[]{P, Q};
    }
}
