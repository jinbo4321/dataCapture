package com.ciomp.dataCapture.randomTest;

public class ApproximateEntropyTest {
  @SuppressWarnings("unused")
private static final int BLOCK_SIZE = 10; // 分块大小
  @SuppressWarnings("unused")
private static final double ALPHA = 0.01; // 显著性水平

  public static void main(String[] args) {
      // 假设密文已经被读入到 byte[] ciphertext 中
              //  假设密文已经被读入到 byte[] ciphertext 中。
//  BLOCK_SIZE 定义了分块大小，ALPHA 定义了显著性水平。
//  countPattern() 方法用于统计指定长度的模式出现的

	  byte[] ciphertext = null;
	  String pubk = "04F6E0C3345AE42B51E0";
	  ciphertext = pubk.getBytes();
	  
      int n = ciphertext.length;
      int maxBlockSize = Math.min(7, n / 2); // 最大分块大小
      double[] apen = new double[maxBlockSize]; // 存储近似熵

      for (int i = 1; i <= maxBlockSize; i++) {
          int count1 = countPattern(ciphertext, i);
          int count2 = countPattern(ciphertext, i + 1);
          double apen_i = Math.log((double)count1 / count2);
          apen_i /= Math.log(2);
          apen[i - 1] = apen_i;
      }

      double statistic = 0;
      for (int i = 0; i < maxBlockSize; i++) {
          statistic += apen[i];
      }
      statistic /= maxBlockSize;

      // 计算临界值
      double threshold;
      if (n >= 387840) {
          threshold = 0.0027;
      } else if (n >= 10304) {
          threshold = 0.0037;
      } else if (n >= 2821) {
          threshold = 0.0052;
      } else {
          threshold = 0.01;
      }

      // 进行假设检验
      if (statistic >= threshold) {
          System.out.println("The ciphertext is not random.");
      } else {
          System.out.println("The ciphertext is random.");
      }
  }

  // 统计指定长度的模式出现的次数
  private static int countPattern(byte[] data, int m) {
      int[] count = new int[1 << (8 * m)];
      byte[] pattern = new byte[m];

      // 统计每个模式出现的次数
      for (int i = 0; i < data.length - m + 1; i++) {
          System.arraycopy(data, i, pattern, 0, m);
          int index = toInt(pattern);
          count[index]++;
      }

      // 统计有多少种不同的模式出现过
      int r = 0;
      for (int i = 0; i < count.length; i++) {
          if (count[i] > 0) {
              r++;
          }
      }

      return r;
  }

  // 将一个字节数组转换为一个整数
  private static int toInt(byte[] data) {
      int value = 0;
      for (int i = 0; i < data.length; i++) {
          value = (value << 8) | (data[i] & 0xFF);
      }
      return value;
  }
}

