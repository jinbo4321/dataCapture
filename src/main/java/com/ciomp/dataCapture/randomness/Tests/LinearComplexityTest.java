package com.ciomp.dataCapture.randomness.Tests;

import java.util.Iterator;
import java.util.List;

import static java.lang.Math.pow;

/**
 * 线性复杂度检测
 * */
public class LinearComplexityTest {
    public static double[] run(List<Integer> bits, int param_m) {
        if (bits.size() == 0) {
            System.out.println("LinearComplexityTest:args wrong");
            return new double[]{-1, -1};
        }
        int m = param_m;

        int n = bits.size();
        int N = n / m;

        double[] v = {0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0};
        double[] pi = {0.010417, 0.03125, 0.12500, 0.5000, 0.25000, 0.06250, 0.020833};
        double V = 0.0;
        double P;
        double Q;

        Integer[] arr;
        int complexity;
        double T, miu;
        arr = new Integer[m];
        miu = m / 2.0 + (9.0 + (m % 2 == 0 ? 1.0 : -1.0)) / 36.0 - (m / 3.0 + 2.0 / 9.0) / pow(2.0, m);
        Iterator<Integer> it = bits.iterator();
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < m; j++) {
                arr[j] = it.next();
            }
            complexity = Utils.linearComplexity(arr, m);
            T = (m % 2 == 0 ? 1.0 : -1.0) * (complexity - miu) + 2.0 / 9.0;
            if (T <= -2.5) v[0]++;
            else if (T <= -1.5) v[1]++;
            else if (T <= -0.5) v[2]++;
            else if (T <= 0.5) v[3]++;
            else if (T <= 1.5) v[4]++;
            else if (T <= 2.5) v[5]++;
            else v[6]++;
        }

        for (int i = 0; i < 7; i++) {
            V += pow(v[i] - N * pi[i], 2.0) / (N * pi[i]);
        }
        P = Utils.igamc(3.0, V / 2.0);
        
        Q = P;

        return new double[]{P, Q};
    }
}
