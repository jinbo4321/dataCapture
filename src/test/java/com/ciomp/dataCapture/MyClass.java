package com.ciomp.dataCapture;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;

class MyClass{
	public static void main(String[] args) {
		try {
			File file = new File("D:/test/ipsec/test.dat");
			char cbuf[]=new char[5];
			try (FileReader fr = new FileReader(file)) {
				for(int i=0;i<20;i++) {
					cbuf=new char[5];
					if(fr.read(cbuf, 0, 5)>0) {
						System.out.println(cbuf);
					}
				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}