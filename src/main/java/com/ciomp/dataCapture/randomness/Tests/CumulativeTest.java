package com.ciomp.dataCapture.randomness.Tests;

import java.util.List;

import static java.lang.Math.*;

/**
 * 累加和检测
 * */
public class CumulativeTest {
    public static double[] run(List<Integer> bits) {
        if (bits.size() == 0) {
            System.out.println("CumulativeTest:args wrong");
            return new double[]{-1, -1};
        }
        int n = bits.size();
        int S = 0;
        int Z = 0;
        double P = 1.0;
        double Q;
        for (int i = 0; i < n; i++) {
            if (!(bits.get(i)==0)) S++;
            else S--;
            Z = max(Z, abs(S));
        }

        for (int i = ((-n / Z) + 1) / 4; i <= ((n / Z) - 1) / 4; i++) {
            P -= Utils.normal_CDF((4 * i + 1) * Z / sqrt(n)) - Utils.normal_CDF((4 * i - 1) * Z / sqrt(n));
        }
        for (int i = ((-n / Z) - 3) / 4; i <= ((n / Z) - 1) / 4; i++) {
            P += Utils.normal_CDF((4 * i + 3) * Z / sqrt(n)) - Utils.normal_CDF((4 * i + 1) * Z / sqrt(n));
        }
        
        Q = P;
        
        return new double[]{P, Q};
    }
}