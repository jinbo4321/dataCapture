package com.ciomp.dataCapture.randomness.Tests;

import java.util.ArrayList;
import java.util.List;

import static java.lang.Math.abs;
import static java.lang.Math.sqrt;
import static org.apache.commons.math3.special.Erf.erfc;

/**
 * 二元推导
 * */
public class BinaryDerivativeTest {
    public static double[] run(List<Integer> bits, int param_k) {
        if (bits.size() < 7) {
            System.out.println("BinaryDerivativeTest:args wrong");
            return new double[]{-1, -1};
        }
        int k = param_k;
        int n = bits.size();
        int S = 0;
        double V;
        double V_;
        double P;
        double Q;
        List<Integer> _bits = new ArrayList<>(bits);

        for (int i = 0; i < k; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                _bits.set(j, _bits.get(j) ^ _bits.get(j + 1));
            }
        }

        for (int i = 0; i < n - k; i++)
            if (!(bits.get(i)==0)) S++;
            else S--;
        V = abs(S) / sqrt(n - k);
        V_ = S / sqrt(n - k);
        P = erfc(V / sqrt(2));
        Q = erfc(V_ / sqrt(2)) / 2;
        return new double[]{P, Q};
    }
}
