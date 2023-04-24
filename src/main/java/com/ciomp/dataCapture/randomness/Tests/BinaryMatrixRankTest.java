package com.ciomp.dataCapture.randomness.Tests;

import java.util.Iterator;
import java.util.List;

import static java.lang.Math.min;

/**
 * 矩阵秩检测
 * */
public class BinaryMatrixRankTest {
    public static double[] run(List<Integer> bits) {
        if (bits.size() == 0) {
            System.out.println("BinaryMatrixRankTest:args wrong");
            return new double[]{-1, -1};
        }
        int R = 32;
        int L = 32;
        int n = bits.size();
        int N = n / (R * L);
        int n_disc = n % (R * L);
        int Fm = 0, Fm1 = 0, Fr = 0;
        int[][] matrix = new int[32][32];
        double V, P, Q;

        int r;
        Iterator<Integer> it = bits.iterator();
        for (int i = 0; i < N; i++) {
            for (int j = 0; j < R; j++) {
                for (int k = 0; k < L; k++) {
                    if (!(it.next()==0)) {
                        matrix[j][k] = 1;
                    } else {
                        matrix[j][k] = 0;
                    }
                }
            }
            r = Utils.rank(matrix, R);

            if (r == min(R, L)) Fm++;
            else if (r == (min(R, L) - 1)) Fm1++;
            else Fr++;
        }
        V = ((Fm - 0.2888 * N) * (Fm - 0.2888 * N)) / (0.2888 * N) +
                ((Fm1 - 0.5776 * N) * (Fm1 - 0.5776 * N)) / ((0.5776 * N) +
                (Fr - 0.1336 * N) * (Fr - 0.1336 * N)) / (0.1336 * N);

        P = Utils.igamc(1, V / 2.0);
        Q = P;

        return new double[]{P, Q};
    }
}
