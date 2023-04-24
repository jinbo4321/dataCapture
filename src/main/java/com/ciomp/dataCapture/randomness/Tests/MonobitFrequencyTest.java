package com.ciomp.dataCapture.randomness.Tests;

import java.util.List;

import static java.lang.Math.abs;
import static java.lang.Math.sqrt;
import static org.apache.commons.math3.special.Erf.erfc;

/**
 * 单比特频数检测
 * */
public class MonobitFrequencyTest {
    public static double[] run(List<Integer> bits) {
        if (bits.size() == 0) {
            System.out.println("MonobitFrequencyTest:arg wrong");
            return new double[]{-1,-1};
        }
        int n = bits.size();
        int S = 0;
        double V;
        double V_;
        double P;
        double Q;
        for (Integer bit : bits) {
            if (!(bit==0)) {
                S++;
            } else {
                S--;
            }
        }
        V = abs(S) / sqrt(n);
        V_ = S / sqrt(n);
        P = erfc(V / sqrt(2));
        Q = erfc(V_ / sqrt(2)) / 2;
        return new double[]{P,Q};
    }
}