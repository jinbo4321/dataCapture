package com.ciomp.dataCapture.randomness;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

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

public class ReadLine {
	static List<String> hexList = new ArrayList<>();
	static List<Integer> hexListBool = new ArrayList<>();
	static int num0=0;
	static int num1=0;
	static void read() throws IOException {
		// 文件内容：Hello World|Hello Zimug
		String readFileName = "D:/test/0316-2/0316-2.dat";
		String binFileName = "D:/test/0316-2/0316-2-bin.dat";
		String tempStr = null;
		boolean tempBool;
		int num = 0;
		FileWriter writerbin = new FileWriter(binFileName);
		try (Scanner sc = new Scanner(new FileReader(readFileName))) {
			while (sc.hasNextLine()) { // 按行读取字符串
				String line = sc.nextLine();
				String[] strArray = line.split(" ");
				for(int i=0;i<strArray.length;i++) {
					String str = strArray[i];
					tempStr = hexToBin(str);
					hexList.add(tempStr);
					writerbin.write(tempStr);
					
					String[] boolArray = tempStr.split("");
					for(int j=0;j<boolArray.length;j++) {
						if(boolArray[j].contentEquals("0")) {
							hexListBool.add(0);
							num0++;
						}
						else {
							hexListBool.add(1);
							num1++;
						}
					}
				}
			}
			writerbin.flush();
			writerbin.close();
		}
		int j = 1000000;
		for(int i=0;i<=10;i++) {
	        System.out.println(MonobitFrequencyTest.run(hexListBool.subList(i*j, (i+1)*j)));	// 单比特频率测试
	        System.out.println(FrequencyTestWithinABlock.run(hexListBool.subList(i*j, (i+1)*j), 10000)); // 块内频率测试, 频数检验（F-检验）
	        System.out.println(PokerTest.run(hexListBool.subList(i*j, (i+1)*j), 8)); // 扑克检验（P-检验）
	        System.out.println(SerialTest.run(hexListBool.subList(i*j, (i+1)*j), 5)); // 跟随性检验
	        System.out.println(SerialTest.run2(hexListBool.subList(i*j, (i+1)*j), 5)); // 跟随性检验
	        System.out.println(RunsTest.run(hexListBool.subList(i*j, (i+1)*j))); // 分布相关，概率无关, 游程检验（R-检验）
	        System.out.println(RunsDistributionTest.run(hexListBool.subList(i*j, (i+1)*j))); // 运行分布测试
	        System.out.println(LongestRunOfOnesInABlock.run(hexListBool.subList(i*j, (i+1)*j), 10000)); // 测试block中最长的运行时间
	        System.out.println(BinaryDerivativeTest.run(hexListBool.subList(i*j, (i+1)*j), 7)); // 分布相关，概率无关
	        System.out.println(AutocorrelationTest.run(hexListBool.subList(i*j, (i+1)*j), 16)); // 自相关检验
	        System.out.println(BinaryMatrixRankTest.run(hexListBool.subList(i*j, (i+1)*j))); // 二元矩阵秩检验, 分布强相关，概率弱相关
	        System.out.println(CumulativeTest.run(hexListBool.subList(i*j, (i+1)*j))); // 累积测试
	        System.out.println(ApproximateEntropyTest.run(hexListBool.subList(i*j, (i+1)*j), 5)); // 近似熵检验
	        System.out.println(LinearComplexityTest.run(hexListBool.subList(i*j, (i+1)*j), 500)); // 分布相关，概率无关
	        System.out.println(MaurersUniversalTest.run(hexListBool.subList(i*j, (i+1)*j), 7, 1280)); // Maurers Universal Test
	        System.out.println(DiscreteFourierTransformTest.run(hexListBool.subList(i*j, (i+1)*j)));	// 离散傅里叶变换检验
	        System.out.println("----------------------------------------");
		}
	}

    /**
            * 从十六进制到二进制的转换，在Java中保持8位
     * */
    private static String hexToBin (String hex){
        int i = Integer.parseInt(hex, 16);
        String bin = Integer.toBinaryString(i);
        while (bin.length()<8){
            bin="0"+bin;
        }
        return bin;
    }

	public static void main(String[] args) {
		try {
			read();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
