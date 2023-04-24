package com.ciomp.dataCapture.randomness.Tests;

import java.util.Iterator;
import java.util.List;

/**
 * 扑克检测
 * */
public class PokerTest {
    public static double[] run(List<Integer> bits, int param_m) {
        if (bits.size() < 8) {
            System.out.println("PokerTest:args wrong");
        }
        int m = param_m;
        int[] patterns = new int[1 << m];
        int n = bits.size();
        int N = n / m;
        double V = 0;
        double P;
        double Q;
        int tmp;

        Iterator<Integer> it = bits.iterator();

        for (int i = 0; i < N; i++) {
            tmp = 0;
            for (int j = 0; j < m; j++) {
                tmp <<= 1;
                if (!(it.next()==0)) tmp++;
            }
            patterns[tmp]++;
        }

        for (int i = 0; i < (1 << m); i++) {
            V += patterns[i] * patterns[i];
        }

        V *= (1 << m);
        V /= N;
        V -= N;
        P = Utils.igamc(((1 << m) - 1) >> 1, V / 2);
        Q = P;
        return new double[]{P,Q};
    }
}
