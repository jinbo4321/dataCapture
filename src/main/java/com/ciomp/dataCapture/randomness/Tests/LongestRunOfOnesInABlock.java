package com.ciomp.dataCapture.randomness.Tests;

import java.util.Iterator;
import java.util.List;

import static java.lang.Math.max;

/**
 * 块内最大游程检测
 * */
public class LongestRunOfOnesInABlock {
    static double[] pi;

    public static double[] run(List<Integer> bits, int param_m) {
        if (bits.size() < 10000) {
            System.out.println("testForTheLongestRunOfOnesInABlock:args wrong");
            return new double[]{-1, -1};
        }
        int m = param_m;
        int K = 6;	// 初始化为6
        if(m == 8) {
        	K = 3;
        	pi = new double[]{0.2148, 0.3672, 0.2305, 0.1875};
        } else if(m == 128) {
        	K = 5;
        	pi = new double[]{0.1174, 0.2430, 0.2494, 0.1752, 0.1027, 0.1124};
        } else if(m == 10000) {
        	K = 6;
        	pi = new double[]{0.086632, 0.208201, 0.248419, 0.193913, 0.121458, 0.068011, 0.073366};
        }
        
        int n = bits.size();
        int N = n / m;
        int n_disc = n % m;
        double[] v = new double[K+1];
        double V = 0;
        double P;
        double Q;

        int lr1, mlr1;
        Iterator<Integer> it = bits.iterator();
        for (int i = 0; i < N; i++) {
            lr1 = 0;
            mlr1 = 0;
            for (int j = 0; j < m; j++) {
                if (!(it.next()==0)) {
                    lr1++;
                    mlr1 = max(mlr1, lr1);
                } else {
                    lr1 = 0;
                }
            }
            if(m == 8) {
                if (mlr1 <= 1) 
                	v[0]++;
                if (mlr1 >= 4) 
                	v[K]++;
                if (1 < mlr1 && mlr1 < 4) 
                	v[mlr1 - 1]++;
            } else if(m == 128) {
                if (mlr1 <= 4) 
                	v[0]++;
                if (mlr1 >= 9) 
                	v[K]++;
                if (4 < mlr1 && mlr1 < 9) 
                	v[mlr1 - 4]++;
            } else if(m == 10000) {
                if (mlr1 <= 10) 
                	v[0]++;
                if (mlr1 >= 16) 
                	v[K]++;
                if (10 < mlr1 && mlr1 < 16) 
                	v[mlr1 - 10]++;
            } else {
                if (mlr1 <= 10) 
                	v[0]++;
                if (mlr1 >= 16) 
                	v[K]++;
	            if (10 < mlr1 && mlr1 < 16) 
	            	v[mlr1 - 10]++;
                }
        }

        for (int i = 0; i < K+1; i++) {
            V += Math.pow((v[i] - N * pi[i]), 2) / (N * pi[i]);
        }
        P = Utils.igamc(K / 2.0, V / 2.0);
        Q = P;
        return new double[]{P, Q};
    }
}
