package com.ciomp.dataCapture.ui;

import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.MediaTracker;
import java.awt.Point;
import java.awt.SystemColor;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import javax.swing.BoundedRangeModel;
import javax.swing.DefaultBoundedRangeModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JProgressBar;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicProgressBarUI;

import com.ciomp.dataCapture.randomness.Tests.ApproximateEntropyTest;
import com.ciomp.dataCapture.randomness.Tests.AutocorrelationTest;
import com.ciomp.dataCapture.randomness.Tests.BinaryDerivativeTest;
import com.ciomp.dataCapture.randomness.Tests.BinaryMatrixRankTest;
import com.ciomp.dataCapture.randomness.Tests.CumulativeTest;
import com.ciomp.dataCapture.randomness.Tests.DiscreteFourierTransformTest;
import com.ciomp.dataCapture.randomness.Tests.FrequencyTestWithinABlock;
import com.ciomp.dataCapture.randomness.Tests.LinearComplexityTest;
import com.ciomp.dataCapture.randomness.Tests.MaurersUniversalTest;
import com.ciomp.dataCapture.randomness.Tests.MonobitFrequencyTest;
import com.ciomp.dataCapture.randomness.Tests.PokerTest;
import com.ciomp.dataCapture.randomness.Tests.RunsDistributionTest;
import com.ciomp.dataCapture.randomness.Tests.RunsTest;
import com.ciomp.dataCapture.randomness.Tests.SerialTest;
import com.ciomp.dataCapture.randomness.Tests.testForTheLongestRunOfOnesInABlock;

public class RandomnessDialog extends JDialog {
	private static final long serialVersionUID = 1L;
	JFrame frame;
	public String capStatus = "0";
	private String filepath;
	private String fileDir;
	private String[] strArray;
	private JTextField textField;
	private Integer[] rs;
	Double threshold; // 显著性水平
	int testTimes; // 样本量
	int bitLen;
	String binFileName;
	int num = 0;
	int j = 1000000;
	boolean isInterrupted=false;
	TestRun testRun = new TestRun();
	
	private final JLabel lblNewLabel2 = new JLabel("显著性水平");
	private final JTextField textField_1 = new JTextField();
	private final JTextField textField_2 = new JTextField();
	private final JLabel lblNewLabel3 = new JLabel("样本数量");
	private final JTextField textField_3 = new JTextField();
	private final JLabel lblNewLabel4 = new JLabel("BitLen");
	private final JTextField textField_4 = new JTextField();
	private final JLabel lblNewLabel5 = new JLabel("通过数量阈值");
	private final JLabel lblNewLabel_1_1_1_1_1 = new JLabel("通过次数");
	private final JLabel lblNewLabel_t01 = new JLabel("通过数量");
	private final JTextField textField_t00 = new JTextField();
	private final JLabel lblNewLabel_t02 = new JLabel("通过数量");
	private final JTextField textField_t01 = new JTextField();
	private final JLabel lblNewLabel_t03 = new JLabel("通过数量");
	private final JTextField textField_t02 = new JTextField();
	private final JTextField textField_t03 = new JTextField();
	private final JLabel lblNewLabel_t04 = new JLabel("通过数量");
	private final JLabel lblNewLabel_t05 = new JLabel("通过数量");
	private final JTextField textField_t04 = new JTextField();
	private final JTextField textField_t05 = new JTextField();
	private final JLabel lblNewLabel_t06 = new JLabel("通过数量");
	private final JLabel lblNewLabel_t07 = new JLabel("通过数量");
	private final JTextField textField_t06 = new JTextField();
	private final JTextField textField_t07 = new JTextField();
	private final JLabel lblNewLabel_t08 = new JLabel("通过数量");
	private final JLabel lblNewLabel_t13 = new JLabel("通过数量");
	private final JTextField textField_t12 = new JTextField();
	private final JTextField textField_t13 = new JTextField();
	private final JLabel lblNewLabel_t14 = new JLabel("通过数量");
	private final JLabel lblNewLabel_t15 = new JLabel("通过数量");
	private final JTextField textField_t14 = new JTextField();
	private final JTextField textField_t15 = new JTextField();
	private final JLabel lblNewLabel_t16 = new JLabel("通过数量");
	private final JTextField textField_t11 = new JTextField();
	private final JLabel lblNewLabel_t12 = new JLabel("通过数量");
	private final JLabel lblNewLabel_t11 = new JLabel("通过数量");
	private final JTextField textField_t10 = new JTextField();
	private final JTextField textField_t09 = new JTextField();
	private final JLabel lblNewLabel_t10 = new JLabel("通过数量");
	private final JLabel lblNewLabel_t09 = new JLabel("通过数量");
	private final JTextField textField_t08 = new JTextField();
	private final JRadioButton rdbtnBlockFrequency = new JRadioButton("02 Block Frequency");
	private final JRadioButton rdbtnNewRadioButton_1_1 = new JRadioButton("04 Serial Test run1");
	private final JRadioButton rdbtnPokerTest = new JRadioButton("03 Poker Test");
	private final JRadioButton rdbtnNewRadioButton_1_1_1 = new JRadioButton("08 Longest Run In Block");
	private final JRadioButton rdbtnNewRadioButton_2_1 = new JRadioButton("07 Runs Distribution");
	private final JRadioButton rdbtnNewRadioButton_1_2 = new JRadioButton("06 Runs Test");
	private final JRadioButton rdbtnSerialTest = new JRadioButton("05 Serial Test Run2");
	private final JRadioButton rdbtnNewRadioButton_1_1_1_1 = new JRadioButton("16 Discrete Fourier Transform");
	private final JRadioButton rdbtnNewRadioButton_2_1_1 = new JRadioButton("15 Maurers Universal");
	private final JRadioButton rdbtnNewRadioButton_1_2_1 = new JRadioButton("14 Linear Complexity");
	private final JRadioButton rdbtnNewRadioButton_3_1 = new JRadioButton("13 Approximate Entropy");
	private final JRadioButton rdbtnNewRadioButton_1_1_2 = new JRadioButton("12 Cumulative Test");
	private final JRadioButton rdbtnNewRadioButton_2_2 = new JRadioButton("11 Binary Matrix Rank");
	private final JRadioButton rdbtnNewRadioButton_1_3 = new JRadioButton("10 Autocorrelation");
	private final JRadioButton rdbtnBinaryDerivative = new JRadioButton("09 Binary Derivative");
	private final JProgressBar progressBar = new JProgressBar();
	private final JButton btnNewButton_1 = new JButton("选择文件");

	public RandomnessDialog(JFrame frame, String filepath, String fileDir) {
		setAlwaysOnTop(true);
		textField_1.setText("0.01");
		textField_1.setBounds(82, 53, 94, 21);
		textField_1.setColumns(10);
		this.filepath = filepath;
		this.fileDir = fileDir;
		setTitle("随机性检测");
		setForeground(new Color(0, 0, 0));
		Image icon = getImage();
		setIconImage(icon); // 设置程序图标
		setFont(new Font("Georgia", Font.BOLD, 14));
		getContentPane().setBackground(new Color(235, 237, 239));
		setBackground(SystemColor.info);
		getContentPane().setPreferredSize(new Dimension(100, 800));
		this.frame = frame;
		try {
			jbInit();
		} catch (Exception e) {
			e.printStackTrace();
		}
		// 设置运行位置，使对话框居中
		this.setResizable(false);
		this.setVisible(true);
		setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				setAlwaysOnTop(false);
				int option = JOptionPane.showConfirmDialog(null, "是否完全退出传输？", "系统提示", JOptionPane.YES_NO_OPTION,
						JOptionPane.QUESTION_MESSAGE);
				if (option == JOptionPane.YES_OPTION) {
					if(!testRun.isInterrupted()) {
						testRun.interrupt();
						isInterrupted = true;
						dispose();
					}
				}
				else
					setAlwaysOnTop(true);
			}
		});
	}

	private void jbInit() throws Exception {
		this.setSize(new Dimension(477, 687));

		Point point;// 记录父窗体在屏幕的坐标
		point = frame.getLocation();// 获得主窗体在屏幕的坐标
		this.setLocation(point.x + frame.getWidth() / 2 - this.getWidth() / 2,
				point.y + frame.getHeight() / 2 - this.getHeight() / 2);
		;
		
		Container contentPane = getContentPane();
		getContentPane().setLayout(null);
		
		JLabel lblNewLabel1 = new JLabel("检测文件");
		lblNewLabel1.setBounds(10, 23, 75, 15);
		getContentPane().add(lblNewLabel1);
		
		textField = new JTextField();
		textField.setBackground(new Color(150, 150, 150));
		textField.setEditable(false);
		textField.setBounds(82, 18, 241, 25);
		getContentPane().add(textField);
		textField.setColumns(10);
		textField.setText(filepath);
		lblNewLabel2.setBounds(10, 56, 65, 15);
		
		getContentPane().add(lblNewLabel2);
		
		getContentPane().add(textField_1);
		textField_2.setText("1000");
		textField_2.setColumns(10);
		textField_2.setBounds(309, 53, 94, 21);
		
		getContentPane().add(textField_2);
		lblNewLabel3.setBounds(224, 56, 65, 15);
		
		getContentPane().add(lblNewLabel3);
		textField_3.setText("1000000");
		textField_3.setColumns(10);
		textField_3.setBounds(82, 81, 94, 21);
		
		getContentPane().add(textField_3);
		lblNewLabel4.setBounds(10, 84, 65, 15);
		
		getContentPane().add(lblNewLabel4);
		textField_4.setText("981");
		textField_4.setEditable(false);
		textField_4.setColumns(10);
		textField_4.setBounds(309, 81, 94, 21);
		
		getContentPane().add(textField_4);
		lblNewLabel5.setBounds(224, 87, 75, 15);
		
		getContentPane().add(lblNewLabel5);
		
		JRadioButton rdbtnNewRadioButton = new JRadioButton("01 Monobit Frequency");
		rdbtnNewRadioButton.setBounds(6, 132, 150, 23);
		getContentPane().add(rdbtnNewRadioButton);
		lblNewLabel_1_1_1_1_1.setBorder(new LineBorder(new Color(0, 0, 0)));
		lblNewLabel_1_1_1_1_1.setBounds(224, 117, 65, 15);
		
		getContentPane().add(lblNewLabel_1_1_1_1_1);
		lblNewLabel_t01.setBounds(224, 135, 65, 15);
		
		getContentPane().add(lblNewLabel_t01);
		textField_t00.setEditable(false);
		textField_t00.setColumns(10);
		textField_t00.setBounds(296, 132, 94, 21);
		
		getContentPane().add(textField_t00);
		lblNewLabel_t02.setBounds(224, 159, 65, 15);
		
		getContentPane().add(lblNewLabel_t02);
		textField_t01.setEditable(false);
		textField_t01.setColumns(10);
		textField_t01.setBounds(296, 156, 94, 21);
		
		getContentPane().add(textField_t01);
		lblNewLabel_t03.setBounds(224, 184, 65, 15);
		
		getContentPane().add(lblNewLabel_t03);
		textField_t02.setEditable(false);
		textField_t02.setColumns(10);
		textField_t02.setBounds(296, 181, 94, 21);
		
		getContentPane().add(textField_t02);
		textField_t03.setEditable(false);
		textField_t03.setColumns(10);
		textField_t03.setBounds(296, 205, 94, 21);
		
		getContentPane().add(textField_t03);
		lblNewLabel_t04.setBounds(224, 208, 65, 15);
		
		getContentPane().add(lblNewLabel_t04);
		lblNewLabel_t05.setBounds(224, 233, 65, 15);
		
		getContentPane().add(lblNewLabel_t05);
		textField_t04.setEditable(false);
		textField_t04.setColumns(10);
		textField_t04.setBounds(296, 230, 94, 21);
		
		getContentPane().add(textField_t04);
		textField_t05.setEditable(false);
		textField_t05.setColumns(10);
		textField_t05.setBounds(296, 254, 94, 21);
		
		getContentPane().add(textField_t05);
		lblNewLabel_t06.setBounds(224, 257, 65, 15);
		
		getContentPane().add(lblNewLabel_t06);
		lblNewLabel_t07.setBounds(224, 282, 65, 15);
		
		getContentPane().add(lblNewLabel_t07);
		textField_t06.setEditable(false);
		textField_t06.setColumns(10);
		textField_t06.setBounds(296, 279, 94, 21);
		
		getContentPane().add(textField_t06);
		textField_t07.setEditable(false);
		textField_t07.setColumns(10);
		textField_t07.setBounds(296, 303, 94, 21);
		
		getContentPane().add(textField_t07);
		lblNewLabel_t08.setBounds(224, 306, 65, 15);
		
		getContentPane().add(lblNewLabel_t08);
		lblNewLabel_t13.setBounds(224, 431, 65, 15);
		
		getContentPane().add(lblNewLabel_t13);
		textField_t12.setEditable(false);
		textField_t12.setColumns(10);
		textField_t12.setBounds(296, 428, 94, 21);
		
		getContentPane().add(textField_t12);
		textField_t13.setEditable(false);
		textField_t13.setColumns(10);
		textField_t13.setBounds(296, 452, 94, 21);
		
		getContentPane().add(textField_t13);
		lblNewLabel_t14.setBounds(224, 455, 65, 15);
		
		getContentPane().add(lblNewLabel_t14);
		lblNewLabel_t15.setBounds(224, 480, 65, 15);
		
		getContentPane().add(lblNewLabel_t15);
		textField_t14.setEditable(false);
		textField_t14.setColumns(10);
		textField_t14.setBounds(296, 477, 94, 21);
		
		getContentPane().add(textField_t14);
		textField_t15.setEditable(false);
		textField_t15.setColumns(10);
		textField_t15.setBounds(296, 501, 94, 21);
		
		getContentPane().add(textField_t15);
		lblNewLabel_t16.setBounds(224, 504, 65, 15);
		
		getContentPane().add(lblNewLabel_t16);
		textField_t11.setEditable(false);
		textField_t11.setColumns(10);
		textField_t11.setBounds(296, 403, 94, 21);
		
		getContentPane().add(textField_t11);
		lblNewLabel_t12.setBounds(224, 406, 65, 15);
		
		getContentPane().add(lblNewLabel_t12);
		lblNewLabel_t11.setBounds(224, 382, 65, 15);
		
		getContentPane().add(lblNewLabel_t11);
		textField_t10.setEditable(false);
		textField_t10.setColumns(10);
		textField_t10.setBounds(296, 379, 94, 21);
		
		getContentPane().add(textField_t10);
		textField_t09.setEditable(false);
		textField_t09.setColumns(10);
		textField_t09.setBounds(296, 354, 94, 21);
		
		getContentPane().add(textField_t09);
		lblNewLabel_t10.setBounds(224, 357, 65, 15);
		
		getContentPane().add(lblNewLabel_t10);
		lblNewLabel_t09.setBounds(224, 333, 65, 15);
		
		getContentPane().add(lblNewLabel_t09);
		textField_t08.setEditable(false);
		textField_t08.setColumns(10);
		textField_t08.setBounds(296, 330, 94, 21);
		
		getContentPane().add(textField_t08);
		rdbtnBlockFrequency.setBounds(6, 155, 150, 23);
		
		getContentPane().add(rdbtnBlockFrequency);
		rdbtnNewRadioButton_1_1.setBounds(6, 203, 150, 23);
		
		getContentPane().add(rdbtnNewRadioButton_1_1);
		rdbtnPokerTest.setBounds(6, 180, 121, 23);
		
		getContentPane().add(rdbtnPokerTest);
		rdbtnNewRadioButton_1_1_1.setBounds(6, 299, 163, 23);
		
		getContentPane().add(rdbtnNewRadioButton_1_1_1);
		rdbtnNewRadioButton_2_1.setBounds(6, 276, 150, 23);
		
		getContentPane().add(rdbtnNewRadioButton_2_1);
		rdbtnNewRadioButton_1_2.setBounds(6, 251, 97, 23);
		
		getContentPane().add(rdbtnNewRadioButton_1_2);
		rdbtnSerialTest.setBounds(6, 228, 139, 23);
		
		getContentPane().add(rdbtnSerialTest);
		rdbtnNewRadioButton_1_1_1_1.setBounds(6, 496, 212, 23);
		
		getContentPane().add(rdbtnNewRadioButton_1_1_1_1);
		rdbtnNewRadioButton_2_1_1.setBounds(6, 473, 150, 23);
		
		getContentPane().add(rdbtnNewRadioButton_2_1_1);
		rdbtnNewRadioButton_1_2_1.setBounds(6, 448, 150, 23);
		
		getContentPane().add(rdbtnNewRadioButton_1_2_1);
		rdbtnNewRadioButton_3_1.setBounds(6, 425, 163, 23);
		
		getContentPane().add(rdbtnNewRadioButton_3_1);
		rdbtnNewRadioButton_1_1_2.setBounds(6, 400, 139, 23);
		
		getContentPane().add(rdbtnNewRadioButton_1_1_2);
		rdbtnNewRadioButton_2_2.setBounds(6, 377, 156, 23);
		
		getContentPane().add(rdbtnNewRadioButton_2_2);
		rdbtnNewRadioButton_1_3.setBounds(6, 352, 139, 23);
		
		getContentPane().add(rdbtnNewRadioButton_1_3);
		rdbtnBinaryDerivative.setBounds(6, 329, 150, 23);
		
		getContentPane().add(rdbtnBinaryDerivative);
		
		BoundedRangeModel model = new DefaultBoundedRangeModel();
		progressBar.setModel(model);
	    progressBar.setStringPainted(true);
	    progressBar.setForeground(Color.BLUE);
	    progressBar.setBounds(9, 568, 381, 20);
	    progressBar.setBackground(Color.CYAN.brighter());
	    progressBar.setUI(new BasicProgressBarUI() {
	      @Override protected Color getSelectionForeground() {
	        return Color.PINK;
	      }
	      @Override protected Color getSelectionBackground() {
	        return Color.BLUE;
	      }
	    });
	    getContentPane().add(progressBar);
		
		JButton btnNewButton = new JButton("开始检测");
		btnNewButton.setBounds(10, 535, 93, 23);
		getContentPane().add(btnNewButton);
		btnNewButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				isInterrupted = false;
				testRun = new TestRun();
				new TestRun().start();
			}
		});

		btnNewButton_1.setBounds(331, 19, 93, 23);
		getContentPane().add(btnNewButton_1);
		btnNewButton_1.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// 选择文件
				setAlwaysOnTop(false);
				JFileChooser fileChooser = new JFileChooser();
				fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
				fileChooser.getActionMap().get("viewTypeDetails").actionPerformed(null); // viewTypeDetails 展示列表详细
				if (fileChooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
					setAlwaysOnTop(true);
					filepath = fileChooser.getSelectedFile().getAbsolutePath();	// 获取文件路径
					fileDir = fileChooser.getSelectedFile().getParent();	// 获取文件名
				}
			}
		});
		
		JButton btnNewButton_2 = new JButton("停止");
		btnNewButton_2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				isInterrupted = true;
				progressBar.setString("停止！");
			}
		});
		btnNewButton_2.setBackground(new Color(0xAE_FF_32_00, true));
		btnNewButton_2.setBounds(114, 535, 93, 23);
		getContentPane().add(btnNewButton_2);
	}
	
	/**
	 * 通过给定的文件名获得图像
	 */
	Image getImage() {
		URL url = getClass().getResource("/resources/icons/randomness.png");
		Image image = Toolkit.getDefaultToolkit().getImage(url);
		MediaTracker mediatracker = new MediaTracker(this);
		try {
			mediatracker.addImage(image, 0); // 向此媒体跟踪器正在跟踪的图像列表添加一个图像。
			mediatracker.waitForID(0); // 开始加载由此媒体跟踪器跟踪且具有指定标识符的所有图像。
		} catch (InterruptedException _ex) {
			image = null; // 该异常是被打断异常,具体可以参照线程,一旦数据传输过程中断,则会对其进行捕捉
		}
		if (mediatracker.isErrorID(0)) { // 检查由此媒体跟踪器跟踪且具有指定标识符的所有图像的错误状态。若发生错误,则会造成图片消失
			image = null;
		}

		return image;
	}

    /**
            * 从十六进制到二进制的转换，在Java中保持8位
     * */
    private String hexToBin (String hex){
        int i = Integer.parseInt(hex, 16);
        String bin = Integer.toBinaryString(i);
        while (bin.length()<8){
            bin="0"+bin;
        }
        return bin;
    }
    
    public class TestRun extends Thread{
    	@Override
    	public void run(){
			threshold = Double.valueOf(textField_1.getText());	// 显著水平
			binFileName = fileDir + "\\bin.dat";	// 二进制文件路径
			testTimes = Integer.valueOf(textField_2.getText());	// 检验次数  样本数量
			bitLen = Integer.valueOf(textField_3.getText());	// Bitlen
			rs = new Integer[]{0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0};

			System.out.println(threshold);
			System.out.println(binFileName);
			System.out.println(testTimes);
			System.out.println(bitLen);
			
    		progressBar.setMinimum(0);
			progressBar.setMaximum(testTimes*16);
			progressBar.setString("开始检测...");
			
			try (Scanner sc = new Scanner(new FileReader(filepath))) {
				FileWriter writerbin = new FileWriter(binFileName);
				while (!isInterrupted && sc.hasNextLine()) { // 按行读取字符串
					String line = sc.nextLine();
					strArray = line.split(" ");
					for(int i=0;i<strArray.length;i++) {
						String str = strArray[i];
						String tempStr = hexToBin(str);
						writerbin.write(tempStr);
					}
					strArray = null;
					writerbin.flush();
				}
				writerbin.close();
			} catch (IOException e1) {
				e1.printStackTrace();
			}
			double[] rsd = new double[16];
			File file = new File(binFileName);
			
			try (FileReader fr = new FileReader(file)) {
				for(int i=0;i<testTimes;i++) {
					List<Integer> ibuf = new ArrayList<>();
					if(!isInterrupted) {
						char[] cbuf = new char[bitLen];
						if(fr.read(cbuf, 0, bitLen)>0) {
							 for(int j = 0;j<bitLen;j++) {
									char temp_char = cbuf[j];
									// 把字符转换成数字方法二
									ibuf.add(temp_char-'0');
								}
						}
				        rsd[0] = MonobitFrequencyTest.run(ibuf);
				        rsd[1] = FrequencyTestWithinABlock.run(ibuf);
				        rsd[2] = PokerTest.run(ibuf);
				        rsd[3] = SerialTest.run(ibuf);
				        rsd[4] = SerialTest.run2(ibuf);
				        rsd[5] = RunsTest.run(ibuf);
				        rsd[6] = RunsDistributionTest.run(ibuf);
				        rsd[7] = testForTheLongestRunOfOnesInABlock.run(ibuf);
				        rsd[8] = BinaryDerivativeTest.run(ibuf);
				        rsd[9] = AutocorrelationTest.run(ibuf);
				        rsd[10] = BinaryMatrixRankTest.run(ibuf);
				        rsd[11] = CumulativeTest.run(ibuf);
				        rsd[12] = ApproximateEntropyTest.run(ibuf);
				        rsd[13] = LinearComplexityTest.run(ibuf);
				        rsd[14] = MaurersUniversalTest.run(ibuf);
				        rsd[15] = DiscreteFourierTransformTest.run(ibuf);
						ibuf.clear();
				        for (int k=0;k<16;k++) {
				        	System.out.println(rsd[k]);
				        	if(rsd[k] >= threshold) {
								rs[k]++;
				        	}
							progressBar.setString("");
				        	progressBar.setValue(i*16+k+1);
				        }
				        System.out.println("----------------------------------------");
					}
					else
						break;
				}
			} catch (IOException e) {
				e.printStackTrace();
			}
			progressBar.setString("检测完成！");
			textField_t00.setText(String.valueOf(rs[0]));
			textField_t01.setText(String.valueOf(rs[1]));
			textField_t02.setText(String.valueOf(rs[2]));
			textField_t03.setText(String.valueOf(rs[3]));
			textField_t04.setText(String.valueOf(rs[4]));
			textField_t05.setText(String.valueOf(rs[5]));
			textField_t06.setText(String.valueOf(rs[6]));
			textField_t07.setText(String.valueOf(rs[7]));
			textField_t08.setText(String.valueOf(rs[8]));
			textField_t09.setText(String.valueOf(rs[9]));
			textField_t10.setText(String.valueOf(rs[10]));
			textField_t11.setText(String.valueOf(rs[11]));
			textField_t12.setText(String.valueOf(rs[12]));
			textField_t13.setText(String.valueOf(rs[13]));
			textField_t14.setText(String.valueOf(rs[14]));
			textField_t15.setText(String.valueOf(rs[15]));
    	}
    }
}
