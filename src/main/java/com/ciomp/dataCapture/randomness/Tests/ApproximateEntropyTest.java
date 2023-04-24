package com.ciomp.dataCapture.randomness.Tests;

import java.util.Iterator;
import java.util.List;

import static java.lang.Math.log;

/**
 * 近似熵检测
 * */
public class ApproximateEntropyTest {
    public static double[] run(List<Integer> bits, int param_m) {
        if (bits.size() == 0) {
            System.out.println("ApproximateEntropyTest:error");
            return new double[]{-1, -1};
        }
        int m = param_m;
        int n = bits.size();
        int[] pattern;
        int mask;
        int tmp = 0;
        double Cjm;
        double phim = 0, phim1 = 0;
        double ApEn;
        double V;
        double P;
        double Q;
        Iterator<Integer> it;

        // round1
        for (int i = 0; i < m - 1; i++) {
            bits.add(bits.get(i));
        }

        pattern = new int[1 << m];
        mask = (1 << m) - 1;

        it = bits.iterator();
        for (int i = 0; i < m - 1; i++) {
            tmp <<= 1;
            if (!(it.next()==0)) tmp++;
        }
        for (int i = 0; i < n; i++) {
            tmp <<= 1;
            if (!(it.next()==0)) tmp++;
            pattern[tmp & mask]++;
        }

        for (int i = 0; i < (1 << m); i++) {
            Cjm = (double) (pattern[i]) / (double) (n);
            phim += Cjm * log(Cjm);
        }

        for (int i = 0; i < m - 1; i++) {
            bits.remove(bits.size() - 1);
        }

        // round2
        m++;
        for (int i = 0; i < m - 1; i++) {
            bits.add(bits.get(i));
        }

        pattern = new int[1 << m];
        mask = (1 << m) - 1;

        it = bits.iterator();
        for (int i = 0; i < m - 1; i++) {
            tmp <<= 1;
            if (!(it.next()==0)) tmp++;
        }
        for (int i = 0; i < n; i++) {
            tmp <<= 1;
            if (!(it.next()==0)) tmp++;
            pattern[tmp & mask]++;
        }

        for (int i = 0; i < (1 << m); i++) {
            Cjm = (double) (pattern[i]) / (double) (n);
            phim1 += Cjm * log(Cjm);
        }

        for (int i = 0; i < m - 1; i++) {
            bits.remove(bits.size() - 1);
        }

        //
        m--;
        ApEn = phim - phim1;
        V = 2.0 * n * (log(2) - ApEn);
        P = Utils.igamc((1 << m) / 2.0, V / 2.0);

        Q = P;
        
        return new double[]{P, Q};
    }
}
