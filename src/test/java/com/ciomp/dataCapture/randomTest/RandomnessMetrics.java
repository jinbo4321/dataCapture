package com.ciomp.dataCapture.randomTest;

import java.util.Arrays;
import java.util.Map;
import java.util.Random;

public class RandomnessMetrics {

	// 1. 熵值（Entropy）
	public static double entropy(byte[] ciphertext) {
		Map<Byte, Integer> frequency = getByteFrequency(ciphertext);
		double entropy = 0;
		for (byte b : frequency.keySet()) {
			double probability = (double) frequency.get(b) / ciphertext.length;
			entropy -= probability * (Math.log(probability) / Math.log(2));
		}
		return entropy;
	}

	// 2. 重复字节率（Repeat Byte Rate）
	public static double repeatByteRate(byte[] ciphertext) {
		Map<Byte, Integer> frequency = getByteFrequency(ciphertext);
		int repeatByteCount = 0;
		for (int count : frequency.values()) {
			if (count > 1) {
				repeatByteCount += count;
			}
		}
		return (double) repeatByteCount / ciphertext.length;
	}

	// 3. 单字节频率分布（Single Byte Frequency Distribution）
	public static double singleByteFrequencyDistribution(byte[] ciphertext) {
		Map<Byte, Integer> frequency = getByteFrequency(ciphertext);
		double expectedFrequency = (double) 1 / 256;
		double chiSquared = 0;
		for (byte b : frequency.keySet()) {
			double observedFrequency = (double) frequency.get(b) / ciphertext.length;
			chiSquared += Math.pow(observedFrequency - expectedFrequency, 2) / expectedFrequency;
		}
		return chiSquared;
	}

	// 4. 二元组频率分布（Bigram Frequency Distribution）
	public static double bigramFrequencyDistribution(byte[] ciphertext) {
		Map<String, Integer> frequency = getNgramFrequency(ciphertext, 2);
		double expectedFrequency = (double) 1 / Math.pow(256, 2);
		double chiSquared = 0;
		for (String ngram : frequency.keySet()) {
			double observedFrequency = (double) frequency.get(ngram) / (ciphertext.length - 1);
			chiSquared += Math.pow(observedFrequency - expectedFrequency, 2) / expectedFrequency;
		}
		return chiSquared;
	}

	// 5. 三元组频率分布（Trigram Frequency Distribution）
	public static double trigramFrequencyDistribution(byte[] ciphertext) {
		Map<String, Integer> frequency = getNgramFrequency(ciphertext, 3);
		double expectedFrequency = (double) 1 / Math.pow(256, 3);
		double chiSquared = 0;
		for (String ngram : frequency.keySet()) {
			double observedFrequency = (double) frequency.get(ngram) / (ciphertext.length - 2);
			chiSquared += Math.pow(observedFrequency - expectedFrequency, 2) / expectedFrequency;
		}
		return chiSquared;
	}

	// 6. 四元组频率分布（Quadgram Frequency Distribution）
	public static double quadgramFrequencyDistribution(byte[] ciphertext) {
		Map<String, Integer> frequency = getNgramFrequency(ciphertext, 4);
		double expectedFrequency = (double) 1 / Math.pow(256, 4);
		double chiSquared = 0;
		for (String ngram : frequency.keySet()) {
			double observedFrequency = (double) frequency.get(ngram) / (ciphertext.length - 3);
			chiSquared += Math.pow(observedFrequency - expectedFrequency, 2) / expectedFrequency;
		}
		return chiSquared;
	}

	// 7. 五元组频率分布（Quintgram Frequency Distribution）
	public static double quintgramFrequencyDistribution(byte[] ciphertext) {
		Map<String, Integer> frequency = getNgramFrequency(ciphertext, 5);
		double expectedFrequency = (double) 1 / Math.pow(256, 5);
		double chiSquared = 0;
		for (String ngram : frequency.keySet()) {
			double observedFrequency = (double) frequency.get(ngram) / (ciphertext.length - 4);
			chiSquared += Math.pow(observedFrequency - expectedFrequency, 2) / expectedFrequency;
		}
		return chiSquared;
	}

	// 8. 自相关性（Auto-Correlation）
	public static double autoCorrelation(byte[] ciphertext) {
		int maxShift = ciphertext.length / 2;
		double correlation = 0;
		for (int shift = 1; shift <= maxShift; shift++) {
			double sum = 0;
			for (int i = 0; i < ciphertext.length - shift; i++) {
				sum += ciphertext[i] * ciphertext[i + shift];
			}
			correlation += (sum / (ciphertext.length - shift));
		}
		return correlation / maxShift;
	}

	// 9. 块频率分布（Block Frequency Distribution）
	public static double blockFrequencyDistribution(byte[] ciphertext, int blockLength) {
		int numBlocks = ciphertext.length / blockLength;
		double chiSquared = 0;
		for (int i = 0; i < numBlocks; i++) {
			byte[] block = getBlock(ciphertext, i, blockLength);
			Map<Byte, Integer> frequency = getByteFrequency(block);
			double expectedFrequency = (double) blockLength / 256;
			double blockChiSquared = 0;
			for (byte b : frequency.keySet()) {
				double observedFrequency = (double) frequency.get(b) / blockLength;
				blockChiSquared += Math.pow(observedFrequency - expectedFrequency, 2) / expectedFrequency;
			}
			chiSquared += blockChiSquared;
		}
		return chiSquared;
	}

	// 10. 块内字节平衡（Block Internal Byte Balance）
	public static double blockInternalByteBalance(byte[] ciphertext) {
		int block_size = 16; // 假设块大小为16字节
		int num_blocks = ciphertext.length / block_size;
		double total_balance = 0;

		for (int i = 0; i < num_blocks; i++) {
			int[] byte_count = new int[256];
			byte[] block = Arrays.copyOfRange(ciphertext, i * block_size, (i + 1) * block_size);

			for (byte b : block) {
				byte_count[b & 0xFF]++;
			}

			double balance = 0;
			for (int j = 0; j < 256; j++) {
				double proportion = (double) byte_count[j] / block_size;
				balance += proportion * proportion;
			}

			total_balance += balance;
		}

		return total_balance / num_blocks;
	}

	// 11. 字节对齐性（Byte Alignment）
	public static double byteAlignment(byte[] ciphertext) {
		int block_size = 16; // 假设块大小为16字节
		int num_blocks = ciphertext.length / block_size;
		double total_alignment = 0;

		for (int i = 0; i < num_blocks; i++) {
			byte[] block = Arrays.copyOfRange(ciphertext, i * block_size, (i + 1) * block_size);

			double alignment = 0;
			for (int j = 0; j < block_size - 1; j++) {
				alignment += (block[j] ^ block[j + 1]);
			}

			total_alignment += alignment;
		}

		return total_alignment / (num_blocks * (block_size - 1));
	}

	// 12. 字节间关联性（Byte Pair Correlation）
	public static double bytePairCorrelation(byte[] ciphertext) {
		int block_size = 16; // 假设块大小为16字节
		int num_blocks = ciphertext.length / block_size;
		double total_correlation = 0;

		for (int i = 0; i < num_blocks; i++) {
			byte[] block = Arrays.copyOfRange(ciphertext, i * block_size, (i + 1) * block_size);

			double correlation = 0;
			for (int j = 0; j < block_size - 1; j++) {
				correlation += (block[j] & block[j + 1]);
			}

			total_correlation += correlation;
		}

		return total_correlation / (num_blocks * (block_size - 1));
	}

	// 13. 矩阵积测试（Matrix Product Test）
	public static boolean matrixProductTest(byte[] ciphertext) {
		int block_size = 16; // 假设块大小为16字节
		int num_blocks = ciphertext.length / block_size;
		int num_matrices = 64; // 假设使用64个矩阵
		int matrix_size = 32; // 假设每个矩阵为32x32

		// 生成随机矩阵
		byte[][][] matrices = new byte[num_matrices][matrix_size][matrix_size];
		for (int i = 0; i < num_matrices; i++) {
			Random random = new Random();
			for (int j = 0; j < matrix_size; j++) {
				for (int k = 0; k < matrix_size; k++) {
					matrices[i][j][k] = (byte) random.nextInt();
				}
			}
		}

		// 计算矩阵积
		byte[] product = new byte[num_matrices];
		for (int i = 0; i < num_blocks; i++) {
			byte[] block = Arrays.copyOfRange(ciphertext, i * block_size, (i + 1) * block_size);

			for (int j = 0; j < num_matrices; j++) {
				int sum = 0;
				for (int k = 0; k < block_size; k++) {
					sum += (block[k] & matrices[j][k % matrix_size][k / matrix_size]);
				}
				product[j] = (byte) sum;
			}

			// 判断矩阵积是否为0
			boolean is_zero = true;
			for (byte b : product) {
				if (b != 0) {
					is_zero = false;
					break;
				}
			}

			if (is_zero) {
				return false;
			}
		}

		return true;
	}

	// 14. 线性复杂度测试（Linear Complexity Test）
	public static boolean linearComplexityTest(byte[] ciphertext) {
		int block_size = 16; // 假设块大小为16字节
		int num_blocks = ciphertext.length / block_size;
		int sequence_size = block_size * num_blocks;
		int[] sequence = new int[sequence_size];
		int[] b = new int[sequence_size + 1];
		int[] c = new int[sequence_size + 1];
		int[] t = new int[sequence_size + 1];
		int[] u = new int[sequence_size + 1];
		int L = 0;
		int m = 32; // 假设LFSR的最大长度为32

		// 转换为01序列
		for (int i = 0; i < sequence_size; i++) {
			sequence[i] = ciphertext[i] & 0x01;
		}

		b[0] = 1;
		c[0] = 1;

		for (int n = 0; n < sequence_size; n++) {
			int d = 0;
			for (int i = 0; i <= L; i++) {
				d ^= c[i] & sequence[n - i];
			}

			if (d == 1) {
				System.arraycopy(c, 0, t, 0, L + 1);
				int new_L = n - L;

				for (int i = 0; i <= u.length - 1; i++) {
					u[i] = 0;
				}

				for (int i = 0; i <= L; i++) {
					u[i + new_L] ^= c[i];
				}

				for (int i = 0; i <= b.length - 1; i++) {
					b[i] = c[i];
				}

				for (int i = 0; i <= t.length - 1; i++) {
					c[i] = (c[i] ^ (b[i] & u[i]));
				}

				L = new_L;
			} else {
				System.arraycopy(c, 0, t, 0, L + 1);
				L = L;
			}
		}

		// 判断线性复杂度是否足够大
		if (L >= m) {
			return true;
		} else {
			return false;
		}
	}

	// 15.独立性测试（Independence Test）
	public static boolean independenceTest(byte[] ciphertext) {
		int block_size = 16; // 假设块大小为16字节
		int num_blocks = ciphertext.length / block_size;
		int num_bits = block_size * 8;
		int num_samples = 100000; // 假设取100000个样本
		double mean = num_bits / 2.0;
		double variance = num_bits * (1.0 / 12.0);
		double std_dev = Math.sqrt(variance);

		// 计算样本的频率
		int[] samples = new int[num_samples];
		for (int i = 0; i < num_samples; i++) {
			int index1 = (int) (Math.random() * num_blocks);
			int index2 = (int) (Math.random() * num_blocks);
			byte b1 = ciphertext[index1 * block_size + (int) (Math.random() * block_size)];
			byte b2 = ciphertext[index2 * block_size + (int) (Math.random() * block_size)];
			int count = 0;
			for (int j = 0; j < 8; j++) {
				if (((b1 >>> j) & 0x01) == ((b2 >>> j) & 0x01)) {
					count++;
				}
			}
			samples[i] = count;
		}

		// 计算样本的均值和标准差
		double sample_mean = 0.0;
		for (int i = 0; i < num_samples; i++) {
			sample_mean += samples[i];
		}
		sample_mean /= num_samples;

		double sample_std_dev = 0.0;
		for (int i = 0; i < num_samples; i++) {
			sample_std_dev += Math.pow(samples[i] - sample_mean, 2);
		}
		sample_std_dev /= num_samples;
		sample_std_dev = Math.sqrt(sample_std_dev);

		// 计算z-score
		double z_score = Math.abs(sample_mean - mean) / std_dev;

		// 判断样本是否足够随机
		if (z_score < 1.96 && sample_std_dev > 0.01 * mean) {
			return true;
		} else {
			return false;
		}
	}
	
	public static Map<Byte, Integer> getByteFrequency(byte[] ciphertext) {
		return null;
	}
	
	public static Map<String, Integer> getNgramFrequency(byte[] ciphertext, int n) {
		return null;
	}

	private static byte[] getBlock(byte[] ciphertext, int i, int blockLength) {
		return null;
	}
}