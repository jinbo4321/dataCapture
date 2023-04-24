package com.ciomp.dataCapture.randomness.Tests;

import java.util.Iterator;
import java.util.List;

import static java.lang.Math.pow;

/**
 * 序列检测
 * */
public class SerialTest {
    static double serial_test_P2;
    static double serial_test_Q2;

    public static double[] run(List<Integer> bits, int param_m) {
        if (bits.size() < 5) {
            System.out.println("SerialTest:args wrong");
            return new double[]{-1,-1};
        }
        int m = param_m;
        int[] patterns1 = new int[1 << m];
        int[] patterns2 = new int[1 << (m - 1)];
        int[] patterns3 = new int[1 << (m - 2)];
        int n = bits.size();
        double Phi1 = 0, Phi2 = 0, Phi3 = 0;
        double DPhi2, D2Phi2;
        double P1, P2;
        double Q1;
        int mask1 = (1 << m) - 1;
        int mask2 = (1 << (m - 1)) - 1;
        int mask3 = (1 << (m - 2)) - 1;
        int tmp = 0;

        for (int i = 0; i < m - 1; i++) {
            bits.add(bits.get(i));
        }

        Iterator<Integer> it = bits.iterator();

        for (int i = 0; i < m - 1; i++) {
            tmp <<= 1;
            if (!(it.next()==0)) tmp++;
        }

        for (int i = 0; i < n; i++) {
            tmp <<= 1;
            if (!(it.next()==0)) tmp++;
            patterns1[tmp & mask1]++;
            patterns2[tmp & mask2]++;
            patterns3[tmp & mask3]++;
        }

        for (int i = 0; i <= mask1; i++)
            Phi1 += pow(patterns1[i], 2.0);
        Phi1 *= (mask1 + 1);
        Phi1 /= n;
        Phi1 -= n;
        for (int i = 0; i <= mask2; i++)
            Phi2 += pow(patterns2[i], 2.0);
        Phi2 *= (mask2 + 1);
        Phi2 /= n;
        Phi2 -= n;
        for (int i = 0; i <= mask3; i++)
            Phi3 += pow(patterns3[i], 2.0);
        Phi3 *= (mask3 + 1);
        Phi3 /= n;
        Phi3 -= n;

        DPhi2 = Phi1 - Phi2;
        D2Phi2 = Phi1 - 2 * Phi2 + Phi3;

        P1 = Utils.igamc((1 << m) / 4.0, DPhi2 / 2.0);
        P2 = Utils.igamc((1 << m) / 8.0, D2Phi2 / 2.0);

        for (int i = 0; i < m - 1; i++) {
            bits.remove(bits.size() - 1);
        }
        serial_test_P2 = P2;
        serial_test_Q2 = P2;
        Q1 = P1;

        return new double[]{P1,Q1};
    }

    public static double[] run2(List<Integer> bits, int param_m) {
        return new double[]{serial_test_P2, serial_test_Q2};
    }
}
