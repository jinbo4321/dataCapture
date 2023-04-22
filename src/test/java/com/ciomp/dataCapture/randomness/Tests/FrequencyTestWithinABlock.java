package com.ciomp.dataCapture.randomness.Tests;

import java.util.Iterator;
import java.util.List;

public class FrequencyTestWithinABlock {
    public static double run(List<Integer> bits) {
        if (bits.size() == 0) {
            System.out.println("FrequencyTestWithinABlock:args wrong");
            return -1;
        }
        int m = Math.min(bits.size(), 128);
        int n = bits.size();
        int N = n / m;
        double Pi;
        double V = 0;
        double P;

        Iterator<Integer> it = bits.iterator();

        for (int i = 0; i < N; i++) {
            Pi = 0;
            for (int j = 0; j < m; j++) {
                if (!(it.next()==0)) {
                    Pi++;
                }
            }
            Pi /= m;
            V += (Pi - 0.5) * (Pi - 0.5);
        }
        V *= 4.0 * m;
        P = Utils.igamc(N / 2.0, V / 2.0);
        return P;
    }
}
