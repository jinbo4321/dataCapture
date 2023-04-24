package com.ciomp.dataCapture.randomness.Tests;

import java.util.List;

import static java.lang.Math.abs;
import static java.lang.Math.sqrt;
import static org.apache.commons.math3.special.Erf.erfc;

/**
 * 自相关检测
 * */
public class AutocorrelationTest {
    public static double[] run(List<Integer> bits, int param_d) {
        if (bits.size() < 16) {
            System.out.println("AutocorrelationTest:args wrong");
            return new double[]{-1, -1};
        }
        int d = param_d;
        int n = bits.size();
        int Ad = 0;
        double V;
        double P;
        double Q;

        for (int i = 0; i < n - d; i++) {
            if (!(bits.get(i)==0) ^ !(bits.get(i + d)==0)) Ad++;
        }

        V = 2.0 * (Ad - ((n - d) / 2.0)) / sqrt(n - d);
        P = erfc(abs(V) / sqrt(2));
        Q = erfc(V / sqrt(2)) / 2;
        return new double[]{P, Q};
    }
}
