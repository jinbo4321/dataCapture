package com.ciomp.dataCapture.randomness;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.ciomp.dataCapture.randomness.Tests.ApproximateEntropyTest;
import com.ciomp.dataCapture.randomness.Tests.AutocorrelationTest;
import com.ciomp.dataCapture.randomness.Tests.BinaryDerivativeTest;
import com.ciomp.dataCapture.randomness.Tests.BinaryMatrixRankTest;
import com.ciomp.dataCapture.randomness.Tests.CumulativeTest;
import com.ciomp.dataCapture.randomness.Tests.DiscreteFourierTransformTest;
import com.ciomp.dataCapture.randomness.Tests.FrequencyTestWithinABlock;
import com.ciomp.dataCapture.randomness.Tests.LinearComplexityTest;
import com.ciomp.dataCapture.randomness.Tests.LongestRunOfOnesInABlock;
import com.ciomp.dataCapture.randomness.Tests.MaurersUniversalTest;
import com.ciomp.dataCapture.randomness.Tests.MonobitFrequencyTest;
import com.ciomp.dataCapture.randomness.Tests.PokerTest;
import com.ciomp.dataCapture.randomness.Tests.RunsDistributionTest;
import com.ciomp.dataCapture.randomness.Tests.RunsTest;
import com.ciomp.dataCapture.randomness.Tests.SerialTest;

public class Main {

    public static void main(String[] args) {
    	String testFileName = "D:/test/ipsec/test.dat";
    	int num0=0, num1=0;
    	try {
			FileWriter writerTest = new FileWriter(testFileName);
	        List<Integer> bits = new ArrayList<>(1500000);
	        for (int i = 0; i < 1000000; i++) {
	        	Double temp = Math.random();
	            if (temp < 0.5 && temp > 0) {
	                bits.add(1);
	                writerTest.write("1");
	                num1++;
	            } else {
	                bits.add(0);
	                writerTest.write("0");
	                num0++;
	            }
	        }
	        writerTest.flush();
	        writerTest.close();
	        System.out.println(MonobitFrequencyTest.run(bits));	// 单比特频率测试
	        System.out.println(FrequencyTestWithinABlock.run(bits,10000)); // 块内频率测试, 频数检验（F-检验）
	        System.out.println(PokerTest.run(bits,8)); // 扑克检验（P-检验）
	        System.out.println(SerialTest.run(bits,5)); // 跟随性检验
	        System.out.println(SerialTest.run2(bits,5)); // 跟随性检验
	        System.out.println(RunsTest.run(bits)); // 分布相关，概率无关, 游程检验（R-检验）
	        System.out.println(RunsDistributionTest.run(bits)); // 运行分布测试
	        System.out.println(LongestRunOfOnesInABlock.run(bits,10000)); // 测试block中最长的运行时间
	        System.out.println(BinaryDerivativeTest.run(bits,7)); // 分布相关，概率无关
	        System.out.println(AutocorrelationTest.run(bits,16)); // 自相关检验
	        System.out.println(BinaryMatrixRankTest.run(bits)); // 二元矩阵秩检验, 分布强相关，概率弱相关
	        System.out.println(CumulativeTest.run(bits)); // 累积测试
	        System.out.println(ApproximateEntropyTest.run(bits,5)); // 近似熵检验
	        System.out.println(LinearComplexityTest.run(bits,500)); // 分布相关，概率无关
	        System.out.println(MaurersUniversalTest.run(bits,7,1280)); // Maurers Universal Test
	        System.out.println(DiscreteFourierTransformTest.run(bits));	// 离散傅里叶变换检验
	        System.out.println(num1 + "  " + num0);
		} catch (IOException e) {
			e.printStackTrace();
		}
    }
    
    
    
    
    
    
    
    
    
    
    
    
    
}
