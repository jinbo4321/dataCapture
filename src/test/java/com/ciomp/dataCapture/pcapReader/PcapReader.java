package com.ciomp.dataCapture.pcapReader;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.List;

public class PcapReader {
	public static void main(String[] args) throws IOException {

		File file = new File("D:/test/ipsec.pcap");
		InputStream is = new FileInputStream(file);
		Pcap pcap = PcapParser.unpack(is);
		is.close();

		byte[] t = pcap.getData().get(0).getContent();
		// System.out.println(StrConverter.toStrHexString_join(t));

		byte[] data = Arrays.copyOfRange(t, 42, t.length);
		// System.out.println(StrConverter.toStrHexString_join(data));
		// 创建文件，用于写入日志
		file = new File("20220825-13-54-09_151.log");
		OutputStream os = new FileOutputStream(file);
		// 获取pcap文件中的数据
		List<PcapData> pcapdata = pcap.getData();
		int sum = 0;
		// 逐行解析数据内容，解析成十六进制格式
		for (int i = 0; i < pcapdata.size(); i++) {
			// 计算解析到的行数
			sum += 1;
			// 其中第36+37两位数据，这两位数据为发送目标端口
			byte[] pdata = pcapdata.get(i).getContent();
			byte[] port = Arrays.copyOfRange(pdata, 36, 38);
			// 将发送目标端口进行格式转换，由十六进制转为十进制int型
			int i_port = Integer.parseInt(StrConverter.toStrHexString_join(port), 16);
			// 匹配发送目标端口为11111的数据包
			if (i_port == 11111) {
				// 其中第42到结尾的数据，这些为数据包里面的接收端接收的主体数据
				byte[] cdata = Arrays.copyOfRange(pdata, 42, pdata.length);
				// 将抓包里面的数据内容，以十六进制方格式写入文件
				String hexData = StrConverter.toStrHexString_join(cdata);
				try {
					os.write(("第" + String.valueOf(sum) + "行数据：\n").getBytes());
					os.write(hexData.getBytes());
				} catch (IOException e) {
					// TODO Auto-generated catch block
					System.out.println("数据写入错误，行数为：" + sum);
				}
				os.write("\n\n".getBytes());
			}

		}
		os.close();
		System.out.println("日志写入完毕，写入总数为：" + sum);
	}

}
