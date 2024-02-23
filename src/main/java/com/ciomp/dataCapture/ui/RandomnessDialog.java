package com.ciomp.dataCapture.ui;

import static java.lang.Math.pow;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Point;
import java.awt.Shape;
import java.awt.SystemColor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.FontRenderContext;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

import javax.swing.BoundedRangeModel;
import javax.swing.DefaultBoundedRangeModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JProgressBar;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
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
import com.ciomp.dataCapture.randomness.Tests.LongestRunOfOnesInABlock;
import com.ciomp.dataCapture.randomness.Tests.MaurersUniversalTest;
import com.ciomp.dataCapture.randomness.Tests.MonobitFrequencyTest;
import com.ciomp.dataCapture.randomness.Tests.PokerTest;
import com.ciomp.dataCapture.randomness.Tests.RunsDistributionTest;
import com.ciomp.dataCapture.randomness.Tests.RunsTest;
import com.ciomp.dataCapture.randomness.Tests.SerialTest;
import com.ciomp.dataCapture.randomness.Tests.Utils;

public class RandomnessDialog extends JDialog {
	private static final long serialVersionUID = 1L;
	JFrame frame;
	public String capStatus = "0";
	private String filepath;
	private String fileDir;
	private String[] strArray;
	private JTextField textField;
	private Integer[][] rs;
	Double threshold; // 显著性水平
	Double threshold_T; // 显著性水平T
	int sampleCount; // 样本量
	int bitLen;
	int k_even;
	int num = 0;
	int j = 1000000;
	boolean isInterrupted = false;
	TestRun testRun = new TestRun();

	private final JLabel lblNewLabel2 = new JLabel("显著性水平");
	private final JTextField textField_1 = new JTextField();
	private final JTextField textField_2 = new JTextField();
	private final JLabel lblNewLabel3 = new JLabel("样本数量");
	private final JTextField textField_3 = new JTextField();
	private final JLabel lblNewLabel4 = new JLabel("BitLen");
	private final JTextField textField_4 = new JTextField();
	private final JLabel lblNewLabel5 = new JLabel("通过数量阈值");
	private final JLabel lblNewLabel_1_1_1_1_1 = new JLabel("P通过次数");
	private final JLabel lblNewLabel_t01 = new JLabel("通过数量");
	private final JTextField textField_t01 = new JTextField();
	private final JLabel lblNewLabel_t02 = new JLabel("通过数量");
	private final JTextField textField_t02 = new JTextField();
	private final JLabel lblNewLabel_t03 = new JLabel("通过数量");
	private final JTextField textField_t03 = new JTextField();
	private final JTextField textField_t04 = new JTextField();
	private final JLabel lblNewLabel_t04 = new JLabel("通过数量");
	private final JLabel lblNewLabel_t05 = new JLabel("通过数量");
	private final JTextField textField_t05 = new JTextField();
	private final JTextField textField_t06 = new JTextField();
	private final JLabel lblNewLabel_t06 = new JLabel("通过数量");
	private final JLabel lblNewLabel_t07 = new JLabel("通过数量");
	private final JTextField textField_t07 = new JTextField();
	private final JTextField textField_t08 = new JTextField();
	private final JLabel lblNewLabel_t08 = new JLabel("通过数量");
	private final JLabel lblNewLabel_t13 = new JLabel("通过数量");
	private final JTextField textField_t13 = new JTextField();
	private final JTextField textField_t14 = new JTextField();
	private final JLabel lblNewLabel_t14 = new JLabel("通过数量");
	private final JLabel lblNewLabel_t15 = new JLabel("通过数量");
	private final JTextField textField_t15 = new JTextField();
	private final JTextField textField_t16 = new JTextField();
	private final JLabel lblNewLabel_t16 = new JLabel("通过数量");
	private final JTextField textField_t12 = new JTextField();
	private final JLabel lblNewLabel_t12 = new JLabel("通过数量");
	private final JLabel lblNewLabel_t11 = new JLabel("通过数量");
	private final JTextField textField_t11 = new JTextField();
	private final JTextField textField_t10 = new JTextField();
	private final JLabel lblNewLabel_t10 = new JLabel("通过数量");
	private final JLabel lblNewLabel_t09 = new JLabel("通过数量");
	private final JTextField textField_t09 = new JTextField();
	private final JRadioButton rdbtnMonobitFrequency = new JRadioButton("01 Monobit Frequency");
	private final JRadioButton rdbtnBlockFrequency = new JRadioButton("02 Block Frequency");
	private final JRadioButton rdbtnSerialTestRun1 = new JRadioButton("04 Serial Test Run1");
	private final JRadioButton rdbtnPokerTest = new JRadioButton("03 Poker Test");
	private final JRadioButton rdbtnLongestRunInBlock = new JRadioButton("08 Longest Run In Block");
	private final JRadioButton rdbtnRunsDistribution = new JRadioButton("07 Runs Distribution");
	private final JRadioButton rdbtnRunsTest = new JRadioButton("06 Runs Test");
	private final JRadioButton rdbtnSerialTestRun2 = new JRadioButton("05 Serial Test Run2");
	private final JRadioButton rdbtnDiscreteFourierTransform = new JRadioButton("16 Discrete Fourier Transform");
	private final JRadioButton rdbtnMaurersUniversal = new JRadioButton("15 Maurers Universal");
	private final JRadioButton rdbtnLinearComplexity = new JRadioButton("14 Linear Complexity");
	private final JRadioButton rdbtnApproximateEntropy = new JRadioButton("13 Approximate Entropy");
	private final JRadioButton rdbtnCumulativeTest = new JRadioButton("12 Cumulative Test");
	private final JRadioButton rdbtnBinaryMatrixRank = new JRadioButton("11 Binary Matrix Rank");
	private final JRadioButton rdbtnAutocorrelation = new JRadioButton("10 Autocorrelation");
	private final JRadioButton rdbtnBinaryDerivative = new JRadioButton("09 Binary Derivative");
	private final JProgressBar progressBar = new JProgressBar();
	private final JButton fileChooseButton = new JButton("选择文件");

	private JButton stopButton;
	private JButton startButton;
	private MyRoundRectButton closeButton;
	private JTextField textField_5;
	private final JLabel lblNewLabel5_1 = new JLabel("均匀子区间");
	private final JTextField textField_6 = new JTextField();
	private final JLabel lblNewLabel_even = new JLabel("Q样本分布均匀性");
	private final JTextField textField_tt01 = new JTextField();
	private final JTextField textField_tt02 = new JTextField();
	private final JTextField textField_tt03 = new JTextField();
	private final JTextField textField_tt04 = new JTextField();
	private final JTextField textField_tt05 = new JTextField();
	private final JTextField textField_tt06 = new JTextField();
	private final JTextField textField_tt07 = new JTextField();
	private final JTextField textField_tt08 = new JTextField();
	private final JTextField textField_tt09 = new JTextField();
	private final JTextField textField_tt10 = new JTextField();
	private final JTextField textField_tt11 = new JTextField();
	private final JTextField textField_tt12 = new JTextField();
	private final JTextField textField_tt13 = new JTextField();
	private final JTextField textField_tt14 = new JTextField();
	private final JTextField textField_tt15 = new JTextField();
	private final JTextField textField_tt16 = new JTextField();
	private final JTextField textField_ttt01 = new JTextField();
	private final JTextField textField_ttt02 = new JTextField();
	private final JTextField textField_ttt03 = new JTextField();
	private final JTextField textField_ttt04 = new JTextField();
	private final JTextField textField_ttt05 = new JTextField();
	private final JTextField textField_ttt06 = new JTextField();
	private final JTextField textField_ttt07 = new JTextField();
	private final JTextField textField_ttt08 = new JTextField();
	private final JTextField textField_ttt09 = new JTextField();
	private final JTextField textField_ttt10 = new JTextField();
	private final JTextField textField_ttt11 = new JTextField();
	private final JTextField textField_ttt12 = new JTextField();
	private final JTextField textField_ttt13 = new JTextField();
	private final JTextField textField_ttt14 = new JTextField();
	private final JTextField textField_ttt15 = new JTextField();
	private final JTextField textField_ttt16 = new JTextField();
	private final JLabel labelPValue = new JLabel("P_T值");
	private final JLabel labelEvenResult = new JLabel("检测结果");
	private final JLabel labelPassCount = new JLabel("P值通过次数");
	private final JLabel testParam = new JLabel("检测参数");
	private final JTextField textField_param00 = new JTextField();
	private final JTextField textField_param01 = new JTextField();
	private final JTextField textField_param02 = new JTextField();
	private final JTextField textField_param03 = new JTextField();
	private final JTextField textField_param04 = new JTextField();
	private final JTextField textField_param05 = new JTextField();
	private final JTextField textField_param06 = new JTextField();
	private final JTextField textField_param07 = new JTextField();
	private final JTextField textField_param08 = new JTextField();
	private final JTextField textField_param09 = new JTextField();
	private final JTextField textField_param10 = new JTextField();
	private final JLabel lblNewLabel__param00 = new JLabel("m");
	private final JLabel lblNewLabel__param01 = new JLabel("m");
	private final JLabel lblNewLabel__param03 = new JLabel("m");
	private final JLabel lblNewLabel__param02 = new JLabel("m");
	private final JLabel lblNewLabel__param04 = new JLabel("m");
	private final JLabel lblNewLabel__param05 = new JLabel("k");
	private final JLabel lblNewLabel__param06 = new JLabel("d");
	private final JLabel lblNewLabel__param09 = new JLabel("L");
	private final JLabel lblNewLabel__param07 = new JLabel("m");
	private final JLabel lblNewLabel__param08 = new JLabel("m");
	private final JLabel lblNewLabel__param10 = new JLabel("Q");

	private JComboBox<String> sampleLenComboBox;
	private final JLabel lblNewLabel_mean_pass = new JLabel("（密文强度）平均通过率X");
	private JTextField textField_p_pass;
	private final JTextField textField_q_pass = new JTextField();
	private final JTextField textField_mean_pass = new JTextField();
	private final JLabel lblNewLabel_p_pass_1 = new JLabel("P值通过项数 / P值检测项数");
	private final JLabel lblNewLabel_q_pass_1 = new JLabel("Q值通过项数 / Q值检测项数");
	private final JLabel lblNewLabel_mean_pass_1 = new JLabel("(P值通过率 + Q值通过率)/2");
	private final JLabel lblNewLabel_result = new JLabel("");

	public RandomnessDialog(JFrame frame, String filepath, String fileDir) {
		super(frame, true);
		setType(Type.POPUP);
		setUndecorated(true);
		textField_1.setText("0.01");
		textField_1.setBounds(92, 53, 94, 21);
		textField_1.setColumns(10);
		this.filepath = filepath;
		this.fileDir = fileDir;
		setTitle("随机性检测");
		setForeground(new Color(0, 0, 0));
		setFont(new Font("Georgia", Font.BOLD, 14));
		getContentPane().setBackground(new Color(192, 192, 192));
		setBackground(SystemColor.info);
		getContentPane().setPreferredSize(new Dimension(100, 800));
		this.frame = frame;
		try {
			jbInit();
		} catch (Exception e) {
			e.printStackTrace();
		}
		this.setVisible(true);
	}

	private void jbInit() throws Exception {
		this.setSize(new Dimension(620, 672));
		
		testRun.interrupt();

		Point point;// 记录父窗体在屏幕的坐标
		point = frame.getLocation();// 获得主窗体在屏幕的坐标
		this.setLocation(point.x + frame.getWidth() / 2 - this.getWidth() / 2,
				point.y + frame.getHeight() / 2 - this.getHeight() / 2);

		getContentPane().setLayout(null);

		JLabel lblNewLabel1 = new JLabel("检测文件");
		lblNewLabel1.setBounds(10, 23, 65, 15);
		getContentPane().add(lblNewLabel1);

		textField = new JTextField();
		textField.setBackground(new Color(220, 220, 220));
		textField.setEditable(false);
		textField.setBounds(62, 18, 261, 25);
		getContentPane().add(textField);
		textField.setColumns(10);
		textField.setText(filepath);
		lblNewLabel2.setBounds(10, 56, 75, 15);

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
		textField_3.setBounds(92, 81, 94, 21);

		getContentPane().add(textField_3);
		lblNewLabel4.setBounds(10, 84, 65, 15);

		getContentPane().add(lblNewLabel4);
		textField_4.setText("981");
		textField_4.setEditable(false);
		textField_4.setColumns(10);
		textField_4.setBounds(309, 81, 94, 21);

		getContentPane().add(textField_4);
		lblNewLabel5.setBounds(224, 84, 75, 15);

		getContentPane().add(lblNewLabel5);

		rdbtnMonobitFrequency.setOpaque(false);
		rdbtnMonobitFrequency.setBounds(6, 175, 212, 23);
		getContentPane().add(rdbtnMonobitFrequency);
		lblNewLabel_1_1_1_1_1.setForeground(Color.RED);
		lblNewLabel_1_1_1_1_1.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel_1_1_1_1_1.setBorder(new LineBorder(new Color(0, 0, 0)));
		lblNewLabel_1_1_1_1_1.setBounds(244, 144, 117, 25);

		getContentPane().add(lblNewLabel_1_1_1_1_1);
		lblNewLabel_t01.setBounds(244, 179, 65, 15);

		getContentPane().add(lblNewLabel_t01);
		textField_t01.setEditable(false);
		textField_t01.setColumns(10);
		textField_t01.setBounds(309, 175, 52, 21);

		getContentPane().add(textField_t01);
		lblNewLabel_t02.setBounds(244, 204, 65, 15);

		getContentPane().add(lblNewLabel_t02);
		textField_t02.setEditable(false);
		textField_t02.setColumns(10);
		textField_t02.setBounds(309, 201, 52, 21);

		getContentPane().add(textField_t02);
		lblNewLabel_t03.setBounds(244, 229, 65, 15);

		getContentPane().add(lblNewLabel_t03);
		textField_t03.setEditable(false);
		textField_t03.setColumns(10);
		textField_t03.setBounds(309, 226, 52, 21);

		getContentPane().add(textField_t03);
		textField_t04.setEditable(false);
		textField_t04.setColumns(10);
		textField_t04.setBounds(309, 251, 52, 21);

		getContentPane().add(textField_t04);
		lblNewLabel_t04.setBounds(244, 254, 65, 15);

		getContentPane().add(lblNewLabel_t04);
		lblNewLabel_t05.setBounds(244, 278, 65, 15);

		getContentPane().add(lblNewLabel_t05);
		textField_t05.setEditable(false);
		textField_t05.setColumns(10);
		textField_t05.setBounds(309, 275, 52, 21);

		getContentPane().add(textField_t05);
		textField_t06.setEditable(false);
		textField_t06.setColumns(10);
		textField_t06.setBounds(309, 299, 52, 21);

		getContentPane().add(textField_t06);
		lblNewLabel_t06.setBounds(244, 302, 65, 15);

		getContentPane().add(lblNewLabel_t06);
		lblNewLabel_t07.setBounds(244, 326, 65, 15);

		getContentPane().add(lblNewLabel_t07);
		textField_t07.setEditable(false);
		textField_t07.setColumns(10);
		textField_t07.setBounds(309, 323, 52, 21);

		getContentPane().add(textField_t07);
		textField_t08.setEditable(false);
		textField_t08.setColumns(10);
		textField_t08.setBounds(309, 347, 52, 21);

		getContentPane().add(textField_t08);
		lblNewLabel_t08.setBounds(244, 350, 65, 15);

		getContentPane().add(lblNewLabel_t08);
		lblNewLabel_t13.setBounds(244, 474, 65, 15);

		getContentPane().add(lblNewLabel_t13);
		textField_t13.setEditable(false);
		textField_t13.setColumns(10);
		textField_t13.setBounds(309, 471, 52, 21);

		getContentPane().add(textField_t13);
		textField_t14.setEditable(false);
		textField_t14.setColumns(10);
		textField_t14.setBounds(309, 495, 52, 21);

		getContentPane().add(textField_t14);
		lblNewLabel_t14.setBounds(244, 498, 65, 15);

		getContentPane().add(lblNewLabel_t14);
		lblNewLabel_t15.setBounds(244, 523, 65, 15);

		getContentPane().add(lblNewLabel_t15);
		textField_t15.setEditable(false);
		textField_t15.setColumns(10);
		textField_t15.setBounds(309, 520, 52, 21);

		getContentPane().add(textField_t15);
		textField_t16.setEditable(false);
		textField_t16.setColumns(10);
		textField_t16.setBounds(309, 544, 52, 21);

		getContentPane().add(textField_t16);
		lblNewLabel_t16.setBounds(244, 547, 65, 15);

		getContentPane().add(lblNewLabel_t16);
		textField_t12.setEditable(false);
		textField_t12.setColumns(10);
		textField_t12.setBounds(309, 446, 52, 21);

		getContentPane().add(textField_t12);
		lblNewLabel_t12.setBounds(244, 449, 65, 15);

		getContentPane().add(lblNewLabel_t12);
		lblNewLabel_t11.setBounds(244, 425, 65, 15);

		getContentPane().add(lblNewLabel_t11);
		textField_t11.setEditable(false);
		textField_t11.setColumns(10);
		textField_t11.setBounds(309, 422, 52, 21);

		getContentPane().add(textField_t11);
		textField_t10.setEditable(false);
		textField_t10.setColumns(10);
		textField_t10.setBounds(309, 397, 52, 21);

		getContentPane().add(textField_t10);
		lblNewLabel_t10.setBounds(244, 400, 65, 15);

		getContentPane().add(lblNewLabel_t10);
		lblNewLabel_t09.setBounds(244, 375, 65, 15);

		getContentPane().add(lblNewLabel_t09);
		textField_t09.setEditable(false);
		textField_t09.setColumns(10);
		textField_t09.setBounds(309, 372, 52, 21);

		getContentPane().add(textField_t09);
		rdbtnBlockFrequency.setOpaque(false);
		rdbtnBlockFrequency.setBounds(6, 200, 212, 23);

		getContentPane().add(rdbtnBlockFrequency);
		rdbtnSerialTestRun1.setOpaque(false);
		rdbtnSerialTestRun1.setBounds(6, 249, 212, 23);

		getContentPane().add(rdbtnSerialTestRun1);
		rdbtnPokerTest.setOpaque(false);
		rdbtnPokerTest.setBounds(6, 225, 212, 23);

		getContentPane().add(rdbtnPokerTest);
		rdbtnLongestRunInBlock.setOpaque(false);
		rdbtnLongestRunInBlock.setBounds(6, 346, 212, 23);

		getContentPane().add(rdbtnLongestRunInBlock);
		rdbtnRunsDistribution.setOpaque(false);
		rdbtnRunsDistribution.setBounds(6, 320, 212, 23);

		getContentPane().add(rdbtnRunsDistribution);
		rdbtnRunsTest.setOpaque(false);
		rdbtnRunsTest.setBounds(6, 296, 212, 23);

		getContentPane().add(rdbtnRunsTest);
		rdbtnSerialTestRun2.setOpaque(false);
		rdbtnSerialTestRun2.setBounds(6, 273, 212, 23);

		getContentPane().add(rdbtnSerialTestRun2);
		rdbtnDiscreteFourierTransform.setOpaque(false);
		rdbtnDiscreteFourierTransform.setBounds(6, 543, 212, 23);

		getContentPane().add(rdbtnDiscreteFourierTransform);
		rdbtnMaurersUniversal.setOpaque(false);
		rdbtnMaurersUniversal.setBounds(6, 519, 212, 23);

		getContentPane().add(rdbtnMaurersUniversal);
		rdbtnLinearComplexity.setOpaque(false);
		rdbtnLinearComplexity.setBounds(6, 494, 212, 23);

		getContentPane().add(rdbtnLinearComplexity);
		rdbtnApproximateEntropy.setOpaque(false);
		rdbtnApproximateEntropy.setBounds(6, 470, 212, 23);

		getContentPane().add(rdbtnApproximateEntropy);
		rdbtnCumulativeTest.setOpaque(false);
		rdbtnCumulativeTest.setBounds(6, 445, 212, 23);

		getContentPane().add(rdbtnCumulativeTest);
		rdbtnBinaryMatrixRank.setOpaque(false);
		rdbtnBinaryMatrixRank.setBounds(6, 421, 212, 23);

		getContentPane().add(rdbtnBinaryMatrixRank);
		rdbtnAutocorrelation.setOpaque(false);
		rdbtnAutocorrelation.setBounds(6, 396, 212, 23);

		getContentPane().add(rdbtnAutocorrelation);
		rdbtnBinaryDerivative.setOpaque(false);
		rdbtnBinaryDerivative.setBounds(6, 371, 212, 23);

		getContentPane().add(rdbtnBinaryDerivative);

		BoundedRangeModel model = new DefaultBoundedRangeModel();
		progressBar.setBorder(new LineBorder(Color.ORANGE));
		progressBar.setModel(model);
		progressBar.setStringPainted(true);
		progressBar.setForeground(Color.BLUE);
		progressBar.setBounds(10, 620, 208, 20);
		progressBar.setBackground(Color.CYAN.brighter());
		progressBar.setUI(new BasicProgressBarUI() {
			@Override
			protected Color getSelectionForeground() {
				return Color.PINK;
			}

			@Override
			protected Color getSelectionBackground() {
				return Color.BLUE;
			}
		});
		getContentPane().add(progressBar);

		startButton = new JButton("开始检测");
		startButton.setBounds(10, 593, 93, 23);
		getContentPane().add(startButton);
		startButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				progressBar.setValue(0);
				isInterrupted = false;
				testRun = new TestRun();
				new TestRun().start();
			}
		});

		fileChooseButton.setBounds(331, 19, 93, 23);
		getContentPane().add(fileChooseButton);
		fileChooseButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				// 选择文件
				JFileChooser fileChooser = new JFileChooser();
				fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
				fileChooser.getActionMap().get("viewTypeDetails").actionPerformed(null); // viewTypeDetails 展示列表详细
				if (fileChooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
					filepath = fileChooser.getSelectedFile().getAbsolutePath(); // 获取文件路径
					fileDir = fileChooser.getSelectedFile().getParent(); // 获取文件名
					textField.setText(filepath);
				}
			}
		});

		stopButton = new JButton("停止");
		stopButton.setBounds(125, 593, 93, 23);
		getContentPane().add(stopButton);
		stopButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				isInterrupted = true;
				testRun.interrupt();
				progressBar.setString("停止！");
				progressBar.setValue(0);
				startButton.setEnabled(true);
			}
		});

		closeButton = new MyRoundRectButton("",
				new ImageIcon(new ImageIcon(
						Objects.requireNonNull(this.getClass().getResource("/resources/icons/randomness_close.png")))
								.getImage()));
		closeButton.setBounds(590, 0, 30, 30);
		closeButton.setOpaque(false);
		closeButton.setToolTipText("关闭");
		getContentPane().add(closeButton);

		JLabel lblt = new JLabel("显著性水平_T");
		lblt.setBounds(10, 112, 93, 15);
		getContentPane().add(lblt);

		textField_5 = new JTextField();
		textField_5.setText("0.0001");
		textField_5.setColumns(10);
		textField_5.setBounds(92, 109, 94, 21);
		getContentPane().add(textField_5);
		lblNewLabel5_1.setBounds(224, 112, 75, 15);

		getContentPane().add(lblNewLabel5_1);
		textField_6.setText("10");
		textField_6.setColumns(10);
		textField_6.setBounds(309, 109, 94, 21);

		getContentPane().add(textField_6);
		lblNewLabel_even.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel_even.setForeground(Color.RED);
		lblNewLabel_even.setBorder(new LineBorder(new Color(0, 0, 0)));
		lblNewLabel_even.setBounds(381, 144, 109, 25);

		getContentPane().add(lblNewLabel_even);
		textField_tt01.setEditable(false);
		textField_tt01.setColumns(10);
		textField_tt01.setBounds(381, 175, 52, 21);

		getContentPane().add(textField_tt01);
		textField_tt02.setEditable(false);
		textField_tt02.setColumns(10);
		textField_tt02.setBounds(381, 201, 52, 21);

		getContentPane().add(textField_tt02);
		textField_tt03.setEditable(false);
		textField_tt03.setColumns(10);
		textField_tt03.setBounds(381, 226, 52, 21);

		getContentPane().add(textField_tt03);
		textField_tt04.setEditable(false);
		textField_tt04.setColumns(10);
		textField_tt04.setBounds(381, 251, 52, 21);

		getContentPane().add(textField_tt04);
		textField_tt05.setEditable(false);
		textField_tt05.setColumns(10);
		textField_tt05.setBounds(381, 275, 52, 21);

		getContentPane().add(textField_tt05);
		textField_tt06.setEditable(false);
		textField_tt06.setColumns(10);
		textField_tt06.setBounds(381, 299, 52, 21);

		getContentPane().add(textField_tt06);
		textField_tt07.setEditable(false);
		textField_tt07.setColumns(10);
		textField_tt07.setBounds(381, 323, 52, 21);

		getContentPane().add(textField_tt07);
		textField_tt08.setEditable(false);
		textField_tt08.setColumns(10);
		textField_tt08.setBounds(381, 347, 52, 21);

		getContentPane().add(textField_tt08);
		textField_tt09.setEditable(false);
		textField_tt09.setColumns(10);
		textField_tt09.setBounds(381, 372, 52, 21);

		getContentPane().add(textField_tt09);
		textField_tt10.setEditable(false);
		textField_tt10.setColumns(10);
		textField_tt10.setBounds(381, 397, 52, 21);

		getContentPane().add(textField_tt10);
		textField_tt11.setEditable(false);
		textField_tt11.setColumns(10);
		textField_tt11.setBounds(381, 422, 52, 21);

		getContentPane().add(textField_tt11);
		textField_tt12.setEditable(false);
		textField_tt12.setColumns(10);
		textField_tt12.setBounds(381, 446, 52, 21);

		getContentPane().add(textField_tt12);
		textField_tt13.setEditable(false);
		textField_tt13.setColumns(10);
		textField_tt13.setBounds(381, 471, 52, 21);

		getContentPane().add(textField_tt13);
		textField_tt14.setEditable(false);
		textField_tt14.setColumns(10);
		textField_tt14.setBounds(381, 495, 52, 21);

		getContentPane().add(textField_tt14);
		textField_tt15.setEditable(false);
		textField_tt15.setColumns(10);
		textField_tt15.setBounds(381, 520, 52, 21);

		getContentPane().add(textField_tt15);
		textField_tt16.setEditable(false);
		textField_tt16.setColumns(10);
		textField_tt16.setBounds(381, 544, 52, 21);

		getContentPane().add(textField_tt16);
		textField_ttt01.setEditable(false);
		textField_ttt01.setColumns(10);
		textField_ttt01.setBounds(438, 175, 52, 21);

		getContentPane().add(textField_ttt01);
		textField_ttt02.setEditable(false);
		textField_ttt02.setColumns(10);
		textField_ttt02.setBounds(438, 201, 52, 21);

		getContentPane().add(textField_ttt02);
		textField_ttt03.setEditable(false);
		textField_ttt03.setColumns(10);
		textField_ttt03.setBounds(438, 226, 52, 21);

		getContentPane().add(textField_ttt03);
		textField_ttt04.setEditable(false);
		textField_ttt04.setColumns(10);
		textField_ttt04.setBounds(438, 251, 52, 21);

		getContentPane().add(textField_ttt04);
		textField_ttt05.setEditable(false);
		textField_ttt05.setColumns(10);
		textField_ttt05.setBounds(438, 275, 52, 21);

		getContentPane().add(textField_ttt05);
		textField_ttt06.setEditable(false);
		textField_ttt06.setColumns(10);
		textField_ttt06.setBounds(438, 299, 52, 21);

		getContentPane().add(textField_ttt06);
		textField_ttt07.setEditable(false);
		textField_ttt07.setColumns(10);
		textField_ttt07.setBounds(438, 323, 52, 21);

		getContentPane().add(textField_ttt07);
		textField_ttt08.setEditable(false);
		textField_ttt08.setColumns(10);
		textField_ttt08.setBounds(438, 347, 52, 21);

		getContentPane().add(textField_ttt08);
		textField_ttt09.setEditable(false);
		textField_ttt09.setColumns(10);
		textField_ttt09.setBounds(438, 372, 52, 21);

		getContentPane().add(textField_ttt09);
		textField_ttt10.setEditable(false);
		textField_ttt10.setColumns(10);
		textField_ttt10.setBounds(438, 397, 52, 21);

		getContentPane().add(textField_ttt10);
		textField_ttt11.setEditable(false);
		textField_ttt11.setColumns(10);
		textField_ttt11.setBounds(438, 422, 52, 21);

		getContentPane().add(textField_ttt11);
		textField_ttt12.setEditable(false);
		textField_ttt12.setColumns(10);
		textField_ttt12.setBounds(438, 446, 52, 21);

		getContentPane().add(textField_ttt12);
		textField_ttt13.setEditable(false);
		textField_ttt13.setColumns(10);
		textField_ttt13.setBounds(438, 471, 52, 21);

		getContentPane().add(textField_ttt13);
		textField_ttt14.setEditable(false);
		textField_ttt14.setColumns(10);
		textField_ttt14.setBounds(438, 495, 52, 21);

		getContentPane().add(textField_ttt14);
		textField_ttt15.setEditable(false);
		textField_ttt15.setColumns(10);
		textField_ttt15.setBounds(438, 520, 52, 21);

		getContentPane().add(textField_ttt15);
		textField_ttt16.setEditable(false);
		textField_ttt16.setColumns(10);
		textField_ttt16.setBounds(438, 544, 52, 21);

		getContentPane().add(textField_ttt16);
		labelPValue.setHorizontalAlignment(SwingConstants.CENTER);
		labelPValue.setForeground(Color.BLUE);
		labelPValue.setBorder(null);
		labelPValue.setBounds(381, 566, 52, 25);

		getContentPane().add(labelPValue);
		labelEvenResult.setHorizontalAlignment(SwingConstants.CENTER);
		labelEvenResult.setForeground(Color.BLUE);
		labelEvenResult.setBorder(null);
		labelEvenResult.setBounds(438, 566, 52, 25);

		getContentPane().add(labelEvenResult);
		labelPassCount.setHorizontalAlignment(SwingConstants.CENTER);
		labelPassCount.setForeground(Color.BLUE);
		labelPassCount.setBorder(null);
		labelPassCount.setBounds(298, 566, 75, 25);

		getContentPane().add(labelPassCount);
		testParam.setHorizontalAlignment(SwingConstants.CENTER);
		testParam.setForeground(Color.RED);
		testParam.setBorder(new LineBorder(new Color(0, 0, 0)));
		testParam.setBounds(506, 144, 100, 25);

		getContentPane().add(testParam);
		textField_param00.setText("10000");
		textField_param00.setColumns(10);
		textField_param00.setBounds(506, 201, 39, 21);

		getContentPane().add(textField_param00);
		textField_param01.setText("8");
		textField_param01.setColumns(10);
		textField_param01.setBounds(506, 226, 39, 21);

		getContentPane().add(textField_param01);
		textField_param02.setText("5");
		textField_param02.setColumns(10);
		textField_param02.setBounds(506, 251, 39, 21);

		getContentPane().add(textField_param02);
		textField_param03.setText("5");
		textField_param03.setColumns(10);
		textField_param03.setBounds(506, 275, 39, 21);

		getContentPane().add(textField_param03);
		textField_param04.setText("10000");
		textField_param04.setColumns(10);
		textField_param04.setBounds(506, 347, 39, 21);

		getContentPane().add(textField_param04);
		textField_param05.setText("7");
		textField_param05.setColumns(10);
		textField_param05.setBounds(506, 372, 39, 21);

		getContentPane().add(textField_param05);
		textField_param06.setText("16");
		textField_param06.setColumns(10);
		textField_param06.setBounds(506, 397, 39, 21);

		getContentPane().add(textField_param06);
		textField_param07.setText("5");
		textField_param07.setColumns(10);
		textField_param07.setBounds(506, 471, 39, 21);

		getContentPane().add(textField_param07);
		textField_param08.setText("500");
		textField_param08.setColumns(10);
		textField_param08.setBounds(506, 495, 39, 21);

		getContentPane().add(textField_param08);
		textField_param09.setText("7");
		textField_param09.setColumns(10);
		textField_param09.setBounds(506, 520, 39, 21);

		getContentPane().add(textField_param09);
		textField_param10.setText("1280");
		textField_param10.setColumns(10);
		textField_param10.setBounds(567, 520, 39, 21);

		getContentPane().add(textField_param10);
		lblNewLabel__param00.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel__param00.setBounds(489, 204, 23, 15);

		getContentPane().add(lblNewLabel__param00);
		lblNewLabel__param01.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel__param01.setBounds(489, 229, 23, 15);

		getContentPane().add(lblNewLabel__param01);
		lblNewLabel__param03.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel__param03.setBounds(489, 278, 23, 15);

		getContentPane().add(lblNewLabel__param03);
		lblNewLabel__param02.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel__param02.setBounds(489, 253, 23, 15);

		getContentPane().add(lblNewLabel__param02);
		lblNewLabel__param04.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel__param04.setBounds(489, 350, 23, 15);

		getContentPane().add(lblNewLabel__param04);
		lblNewLabel__param05.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel__param05.setBounds(489, 375, 23, 15);

		getContentPane().add(lblNewLabel__param05);
		lblNewLabel__param06.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel__param06.setBounds(489, 400, 23, 15);

		getContentPane().add(lblNewLabel__param06);
		lblNewLabel__param09.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel__param09.setBounds(489, 524, 23, 15);

		getContentPane().add(lblNewLabel__param09);
		lblNewLabel__param07.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel__param07.setBounds(489, 474, 23, 15);

		getContentPane().add(lblNewLabel__param07);
		lblNewLabel__param08.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel__param08.setBounds(489, 499, 23, 15);

		getContentPane().add(lblNewLabel__param08);
		lblNewLabel__param10.setHorizontalAlignment(SwingConstants.CENTER);
		lblNewLabel__param10.setBounds(544, 523, 23, 15);

		getContentPane().add(lblNewLabel__param10);
		closeButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				if (!testRun.isInterrupted()) {
					int option = JOptionPane.showConfirmDialog(null, "是否退出？", "系统提示", JOptionPane.YES_NO_OPTION,
							JOptionPane.QUESTION_MESSAGE);
					if (option == JOptionPane.YES_OPTION) {
						testRun.interrupt();
						isInterrupted = true;
						dispose();
					}
				}else {
					dispose();
				}
			}
		});

		rdbtnMonobitFrequency.setSelected(true);
		rdbtnBlockFrequency.setSelected(true);
		rdbtnPokerTest.setSelected(true);
		rdbtnSerialTestRun1.setSelected(true);
		rdbtnSerialTestRun2.setSelected(true);
		rdbtnRunsTest.setSelected(true);
		rdbtnRunsDistribution.setSelected(true);
		rdbtnLongestRunInBlock.setSelected(true);
		rdbtnBinaryDerivative.setSelected(true);
		rdbtnAutocorrelation.setSelected(true);
		rdbtnBinaryMatrixRank.setSelected(true);
		rdbtnCumulativeTest.setSelected(true);
		rdbtnApproximateEntropy.setSelected(true);
		rdbtnLinearComplexity.setSelected(true);
		rdbtnMaurersUniversal.setSelected(true);
		rdbtnDiscreteFourierTransform.setSelected(true);

		JLabel lblNewLabeTestSet = new JLabel("检测设置");
		lblNewLabeTestSet.setHorizontalAlignment(SwingConstants.RIGHT);
		lblNewLabeTestSet.setBounds(10, 149, 65, 15);
		getContentPane().add(lblNewLabeTestSet);

		sampleLenComboBox = new JComboBox<String>();
		sampleLenComboBox.setBounds(78, 147, 140, 20);
		sampleLenComboBox.setPreferredSize(new Dimension(34, 23));
		sampleLenComboBox.setSelectedIndex(-1);
		sampleLenComboBox.setBorder(null);
		sampleLenComboBox.setEditable(true);
		sampleLenComboBox.addItem("20 000比特");
		sampleLenComboBox.addItem("1 000 000比特");
		sampleLenComboBox.addItem("100 000 000比特");
		sampleLenComboBox.setSelectedIndex(1);;
		getContentPane().add(sampleLenComboBox);
		
		JLabel lblNewLabel_p_pass = new JLabel("P 值通过率");
		lblNewLabel_p_pass.setFont(new Font("黑体", Font.BOLD, 12));
		lblNewLabel_p_pass.setHorizontalAlignment(SwingConstants.RIGHT);
		lblNewLabel_p_pass.setForeground(new Color(0, 139, 139));
		lblNewLabel_p_pass.setBorder(null);
		lblNewLabel_p_pass.setBounds(220, 594, 109, 20);
		getContentPane().add(lblNewLabel_p_pass);
		lblNewLabel_p_pass.addMouseListener(new MouseAdapter() {
	    	private JFrame frame;
	    	private FontRenderContext FRC = new FontRenderContext(null, true, true);
	    	private Font FONT = new Font(Font.SERIF, Font.BOLD, 50);
			@Override
			public void mousePressed(MouseEvent e) {
		          frame = new JFrame();
		          frame.setUndecorated(true);
		          frame.setAlwaysOnTop(true);
		          frame.setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);
		          frame.getContentPane().setBackground(Color.BLACK);
		          frame.pack();
		          String str = "P值通过率 = P值通过项数 / P值检测数";
		          TextLayout tl = new TextLayout(str, FONT, FRC);
		          Rectangle2D b = tl.getBounds();
		          Shape shape = tl.getOutline(AffineTransform.getTranslateInstance(-b.getX(), -b.getY()));
		          frame.setBounds(shape.getBounds());
		          frame.setShape(shape); // JDK 1.7.0
		          frame.setLocationRelativeTo(lblNewLabel_p_pass.getRootPane());
		          frame.setVisible(true);
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				frame.dispose();
			}
		});
		
		JLabel lblNewLabel_q_pass = new JLabel("Q 值通过率");
		lblNewLabel_q_pass.setFont(new Font("黑体", Font.BOLD, 12));
		lblNewLabel_q_pass.setHorizontalAlignment(SwingConstants.RIGHT);
		lblNewLabel_q_pass.setForeground(new Color(0, 139, 139));
		lblNewLabel_q_pass.setBorder(null);
		lblNewLabel_q_pass.setBounds(220, 620, 109, 20);
		getContentPane().add(lblNewLabel_q_pass);
		lblNewLabel_q_pass.addMouseListener(new MouseAdapter() {
	    	private JFrame frame;
	    	private FontRenderContext FRC = new FontRenderContext(null, true, true);
	    	private Font FONT = new Font(Font.SERIF, Font.BOLD, 50);
			@Override
			public void mousePressed(MouseEvent e) {
		          frame = new JFrame();
		          frame.setUndecorated(true);
		          frame.setAlwaysOnTop(true);
		          frame.setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);
		          frame.getContentPane().setBackground(Color.BLACK);
		          frame.pack();
		          String str = "Q分布均匀性通过率 = Q值通过项数 / 值检测项数";
		          TextLayout tl = new TextLayout(str, FONT, FRC);
		          Rectangle2D b = tl.getBounds();
		          Shape shape = tl.getOutline(AffineTransform.getTranslateInstance(-b.getX(), -b.getY()));
		          frame.setBounds(shape.getBounds());
		          frame.setShape(shape); // JDK 1.7.0
		          frame.setLocationRelativeTo(lblNewLabel_p_pass.getRootPane());
		          frame.setVisible(true);
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				frame.dispose();
			}
		});
		lblNewLabel_mean_pass.setToolTipText("<html><body>高强度： 平均通过率 ≥ 85%<br>中等强度： 85 ≥ 平均通过率 ≥ 70%<br>低强度： 70% ≥ 平均通过率</body></html>");
		lblNewLabel_mean_pass.setFont(new Font("黑体", Font.BOLD, 12));
		lblNewLabel_mean_pass.setHorizontalAlignment(SwingConstants.RIGHT);
		lblNewLabel_mean_pass.setForeground(new Color(0, 139, 139));
		lblNewLabel_mean_pass.setBorder(null);
		lblNewLabel_mean_pass.setBounds(180, 645, 150, 20);
		getContentPane().add(lblNewLabel_mean_pass);
		lblNewLabel_mean_pass.addMouseListener(new MouseAdapter() {
	    	private JFrame frame;
	    	private FontRenderContext FRC = new FontRenderContext(null, true, true);
	    	private Font FONT = new Font(Font.SERIF, Font.BOLD, 50);
			@Override
			public void mousePressed(MouseEvent e) {
		          frame = new JFrame();
		          frame.setUndecorated(true);
		          frame.setAlwaysOnTop(true);
		          frame.setDefaultCloseOperation(WindowConstants.HIDE_ON_CLOSE);
		          frame.getContentPane().setBackground(Color.BLACK);
		          frame.pack();
		          String str = "平均通过率X = (P值通过率 + Q分布均性通过率)/2";
		          TextLayout tl = new TextLayout(str, FONT, FRC);
		          Rectangle2D b = tl.getBounds();
		          Shape shape = tl.getOutline(AffineTransform.getTranslateInstance(-b.getX(), -b.getY()));
		          frame.setBounds(shape.getBounds());
		          frame.setShape(shape); // JDK 1.7.0
		          frame.setLocationRelativeTo(lblNewLabel_p_pass.getRootPane());
		          frame.setVisible(true);
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				frame.dispose();
			}
		});
		
		textField_p_pass = new JTextField();
		textField_p_pass.setEditable(false);
		textField_p_pass.setColumns(10);
		textField_p_pass.setBounds(331, 593, 85, 21);
		getContentPane().add(textField_p_pass);
		textField_q_pass.setEditable(false);
		textField_q_pass.setColumns(10);
		textField_q_pass.setBounds(331, 619, 85, 21);
		
		getContentPane().add(textField_q_pass);
		textField_mean_pass.setToolTipText("<html><body>高强度： 平均通过率 ≥ 85%<br>中等强度： 85 ≥ 平均通过率 ≥ 70%<br>低强度： 70% ≥ 平均通过率</body></html>");
		textField_mean_pass.setEditable(false);
		textField_mean_pass.setColumns(10);
		textField_mean_pass.setBounds(332, 644, 84, 21);
		getContentPane().add(textField_mean_pass);
		
		lblNewLabel_p_pass_1.setHorizontalAlignment(SwingConstants.LEFT);
		lblNewLabel_p_pass_1.setForeground(new Color(0, 0, 0));
		lblNewLabel_p_pass_1.setFont(new Font("黑体", Font.PLAIN, 10));
		lblNewLabel_p_pass_1.setBorder(null);
		lblNewLabel_p_pass_1.setBounds(425, 593, 140, 20);
		
		getContentPane().add(lblNewLabel_p_pass_1);
		lblNewLabel_q_pass_1.setHorizontalAlignment(SwingConstants.LEFT);
		lblNewLabel_q_pass_1.setForeground(new Color(0, 0, 0));
		lblNewLabel_q_pass_1.setFont(new Font("黑体", Font.PLAIN, 10));
		lblNewLabel_q_pass_1.setBorder(null);
		lblNewLabel_q_pass_1.setBounds(425, 619, 140, 20);
		
		getContentPane().add(lblNewLabel_q_pass_1);
		lblNewLabel_mean_pass_1.setToolTipText("<html><body>高强度： 平均通过率 ≥ 85%<br>中等强度： 85 ≥ 平均通过率 ≥ 70%<br>低强度： 70% ≥ 平均通过率</body></html>");
		lblNewLabel_mean_pass_1.setHorizontalAlignment(SwingConstants.LEFT);
		lblNewLabel_mean_pass_1.setForeground(new Color(0, 0, 0));
		lblNewLabel_mean_pass_1.setFont(new Font("黑体", Font.PLAIN, 10));
		lblNewLabel_mean_pass_1.setBorder(null);
		lblNewLabel_mean_pass_1.setBounds(420, 645, 140, 20);
		
		getContentPane().add(lblNewLabel_mean_pass_1);
		lblNewLabel_result.setForeground(Color.RED);
		lblNewLabel_result.setFont(new Font("宋体", Font.BOLD, 16));
		lblNewLabel_result.setToolTipText("结果");
		lblNewLabel_result.setBounds(551, 639, 55, 30);
		
		getContentPane().add(lblNewLabel_result);
		sampleLenComboBox.addItemListener(e -> {
			if (e.getStateChange() == ItemEvent.SELECTED) {
				if (e.getItem().toString().equals("20 000比特")) {
					textField_3.setText("20000");
					rdbtnBinaryMatrixRank.setSelected(false);
					rdbtnLinearComplexity.setSelected(false);
					rdbtnMaurersUniversal.setSelected(false);
					textField_param00.setText("1000");
					textField_param01.setText("4");	// 4  8
					textField_param02.setText("3");	// 3  5
					textField_param03.setText("3");
					textField_param04.setText("128");
					textField_param05.setText("3");
					textField_param06.setText("8");
					textField_param07.setText("2");
				} else if (e.getItem().toString().equals("1 000 000比特")) {
					textField_3.setText("1000000");
					rdbtnBinaryMatrixRank.setSelected(true);
					rdbtnLinearComplexity.setSelected(true);
					rdbtnMaurersUniversal.setSelected(true);
					textField_param00.setText("10000");
					textField_param01.setText("4");
					textField_param02.setText("3");
					textField_param03.setText("3");
					textField_param04.setText("10000");
					textField_param05.setText("3");
					textField_param06.setText("1");
					textField_param07.setText("2");
					textField_param08.setText("500");
					textField_param09.setText("7");
					textField_param10.setText("1280");
				} else if (e.getItem().toString().equals("100 000 000比特")) {
					textField_3.setText("100000000");
					rdbtnBinaryMatrixRank.setSelected(true);
					rdbtnLinearComplexity.setSelected(true);
					rdbtnMaurersUniversal.setSelected(true);
					textField_param00.setText("100000");
					textField_param01.setText("4");
					textField_param02.setText("3");
					textField_param03.setText("3");
					textField_param04.setText("10000");
					textField_param05.setText("3");
					textField_param06.setText("2");
					textField_param07.setText("5");
					textField_param08.setText("5000");
					textField_param09.setText("7");
					textField_param10.setText("1280");
				}
			}
		});
	}

	/**
	 * 从十六进制到二进制的转换，在Java中保持8位
	 */
	private String hexToBin(String hex) {
		int i = Integer.parseInt(hex, 16);
		String bin = Integer.toBinaryString(i);
		while (bin.length() < 8) {
			bin = "0" + bin;
		}
		return bin;
	}

	public class TestRun extends Thread {
		@Override
		public void run() {
			startButton.setEnabled(false);
			stopButton.setEnabled(true);

			textField_p_pass.setText("");
			textField_q_pass.setText("");
			textField_mean_pass.setText("");
			lblNewLabel_result.setText("");

			threshold = Double.valueOf(textField_1.getText()); // 显著水平 a
			threshold_T = Double.valueOf(textField_5.getText()); // 显著水平 a_T
			String binFileName = fileDir + "\\bin.dat"; // 二进制文件路径
			String resultFileName = fileDir + "\\result.dat"; // 二进制文件路径
			sampleCount = Integer.valueOf(textField_2.getText()); // 检验次数 样本数量
			bitLen = Integer.valueOf(textField_3.getText()); // Bitlen
			rs = new Integer[][] { { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 },
					{ 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 }, { 0, 0 } };
			k_even = Integer.valueOf(textField_6.getText()); // k个均匀子空间

			double[][][] testResult = new double[16][sampleCount][2];
			Integer[][] F_value = new Integer[16][k_even]; // 统计二元序列样本集中各样本的 Q_value 在个子区间的实际数量F
			double[] V_value = new double[16]; // 统计值V
			double[] P_T = new double[16]; // 统计值P_T

			int param_m1 = Integer.valueOf(textField_param00.getText().equals("") ? "0" : textField_param00.getText());
			int param_m2 = Integer.valueOf(textField_param01.getText().equals("") ? "0" : textField_param01.getText());
			int param_m3 = Integer.valueOf(textField_param02.getText().equals("") ? "0" : textField_param02.getText());
			int param_m4 = Integer.valueOf(textField_param03.getText().equals("") ? "0" : textField_param03.getText());
			int param_m5 = Integer.valueOf(textField_param04.getText().equals("") ? "0" : textField_param04.getText());
			int param_k = Integer.valueOf(textField_param05.getText().equals("") ? "0" : textField_param05.getText());
			int param_d = Integer.valueOf(textField_param06.getText().equals("") ? "0" : textField_param06.getText());
			int param_m6 = Integer.valueOf(textField_param07.getText().equals("") ? "0" : textField_param07.getText());
			int param_m7 = Integer.valueOf(textField_param08.getText().equals("") ? "0" : textField_param08.getText());
			int param_L = Integer.valueOf(textField_param09.getText().equals("") ? "0" : textField_param09.getText());
			int param_Q = Integer.valueOf(textField_param10.getText().equals("") ? "0" : textField_param10.getText());

			Double pass_count_threshold = Utils.rate_of_pass(sampleCount, threshold);
			textField_4.setText(String.valueOf(pass_count_threshold));

			progressBar.setMinimum(0);
			progressBar.setMaximum(sampleCount * 16);
			progressBar.setString("开始检测...");

			File binFile = new File(binFileName);
			if (!binFile.exists()) {
				try (Scanner sc = new Scanner(new FileReader(filepath))) {
					FileWriter writerbin = new FileWriter(binFileName);
					int bufferLen = 1000 * 3;
					try (FileReader fr = new FileReader(filepath)) {
						char[] cbuf = new char[bufferLen];
						while (!isInterrupted && fr.read(cbuf, 0, bufferLen) > 0) {
							String tempStr = String.valueOf(cbuf);
							strArray = tempStr.split("\\s+");
							for (int i = 0; i < strArray.length; i++) {
								String str = strArray[i];
								String temp = hexToBin(str);
								writerbin.write(temp);
							}
						}
						writerbin.flush();
						writerbin.close();
					}
				} catch (IOException e) {
					stopButton.setEnabled(false);
					e.printStackTrace();
				}
			}

			try (FileReader fr = new FileReader(binFile)) {
				for (int i = 0; i < sampleCount; i++) {
					List<Integer> ibuf = new ArrayList<>();
					if (!isInterrupted) {
						char[] cbuf = new char[bitLen];
						if (fr.read(cbuf, 0, bitLen) > 0) {
							for (int j = 0; j < bitLen; j++) {
								char temp_char = cbuf[j];
								// 把字符转换成数字方法二
								ibuf.add(temp_char - '0');
							}
						}
						// 计算获取P_value、 Q_value
						if (rdbtnMonobitFrequency.isSelected())
							testResult[0][i] = MonobitFrequencyTest.run(ibuf);
						if (rdbtnBlockFrequency.isSelected())
							testResult[1][i] = FrequencyTestWithinABlock.run(ibuf, param_m1);
						if (rdbtnPokerTest.isSelected())
							testResult[2][i] = PokerTest.run(ibuf, param_m2);
						if (rdbtnSerialTestRun1.isSelected())
							testResult[3][i] = SerialTest.run(ibuf, param_m3);
						if (rdbtnSerialTestRun2.isSelected())
							testResult[4][i] = SerialTest.run2(ibuf, param_m4);
						if (rdbtnRunsTest.isSelected())
							testResult[5][i] = RunsTest.run(ibuf);
						if (rdbtnRunsDistribution.isSelected())
							testResult[6][i] = RunsDistributionTest.run(ibuf);
						if (rdbtnLongestRunInBlock.isSelected())
							testResult[7][i] = LongestRunOfOnesInABlock.run(ibuf, param_m5);
						if (rdbtnBinaryDerivative.isSelected())
							testResult[8][i] = BinaryDerivativeTest.run(ibuf, param_k);
						if (rdbtnAutocorrelation.isSelected())
							testResult[9][i] = AutocorrelationTest.run(ibuf, param_d);
						if (rdbtnBinaryMatrixRank.isSelected())
							testResult[10][i] = BinaryMatrixRankTest.run(ibuf);
						if (rdbtnCumulativeTest.isSelected())
							testResult[11][i] = CumulativeTest.run(ibuf);
						if (rdbtnApproximateEntropy.isSelected())
							testResult[12][i] = ApproximateEntropyTest.run(ibuf, param_m6);
						if (rdbtnLinearComplexity.isSelected())
							testResult[13][i] = LinearComplexityTest.run(ibuf, param_m7);
						if (rdbtnMaurersUniversal.isSelected())
							testResult[14][i] = MaurersUniversalTest.run(ibuf, param_L, param_Q);
						if (rdbtnDiscreteFourierTransform.isSelected())
							testResult[15][i] = DiscreteFourierTransformTest.run(ibuf);
						ibuf.clear();
						for (int k = 0; k < 16; k++) {
//							System.out.println(testResult[k][i][0] + "\t" + testResult[k][i][1]);
							if (testResult[k][i][0] >= threshold) {
								rs[k][0]++;
							}
							progressBar.setString(String.valueOf((i * 16 + k + 1) * 100 / (sampleCount * 16)) + "%");
							progressBar.setValue(i * 16 + k + 1);
						}
//						System.out.println("----------------------------------------");
					} else
						break;
				}
				if (!isInterrupted) {

					progressBar.setString("正在进行分析...");
					double p_pass_rate = 0.0;
					double q_pass_rate = 0.0;
					double mean_pass_rate = 0.0;
					
					double sum_p = 0.0;
					double sum_q = 0.0;
					double p_count = 0.0;
					double q_count = 0.0;

					// 计算F值
					for (int i = 0; i < 16; i++) {
						for (int j = 0; j < k_even; j++) {
							double min = (double) j / k_even;
							double max = (double) (j + 1) / k_even;
							F_value[i][j] = Utils.count_Q_in_KEven(testResult[i], min, max);
						}
					}
					// 计算V值
					for (int i = 0; i < 16; i++) {
						for (int j = 1; j < k_even; j++) {
							V_value[i] += pow(F_value[i][j] - sampleCount / k_even, 2.0) / (sampleCount / k_even);

						}
					}
					// 计算P_T值
					for (int i = 0; i < 16; i++) {
						P_T[i] = Utils.igamc((double) (k_even - 1) / 2, V_value[i] / 2);
						if (P_T[i] >= threshold_T) {
							rs[i][1]++;
						}
					}

					FileWriter writerresult = new FileWriter(resultFileName);
					for (int i = 0; i < rs.length; i++) {
						writerresult.write(rs[i][0] + "\t" + rs[i][1] + "\t" + P_T[i] + "\r");
					}
					writerresult.flush();
					writerresult.close();

					progressBar.setString("检测完成！");
					stopButton.setEnabled(false);
					startButton.setEnabled(true);
					if (rdbtnMonobitFrequency.isSelected()) {
						textField_t01.setText(String.valueOf(rs[0][0]));
						textField_tt01.setText(String.valueOf(P_T[0]));
						textField_ttt01.setText(String.valueOf(rs[0][1] > 0));
						if(rs[0][0] >= pass_count_threshold)
							sum_p ++;
						if(rs[0][1] > 0)
							sum_q ++;
						p_count++;
						q_count++;
					} else {
						textField_t01.setText("-");
						textField_tt01.setText("-");
						textField_ttt01.setText("-");
					}
					if (rdbtnBlockFrequency.isSelected()) {
						textField_t02.setText(String.valueOf(rs[1][0]));
						textField_tt02.setText(String.valueOf(P_T[1]));
						textField_ttt02.setText(String.valueOf(rs[1][1] > 0));
						if(rs[1][0] >= pass_count_threshold)
							sum_p ++;
						if(rs[2][1] > 0)
							sum_q ++;
						p_count++;
						q_count++;
					} else {
						textField_t02.setText("-");
						textField_tt02.setText("-");
						textField_ttt02.setText("-");
					}
					if (rdbtnPokerTest.isSelected()) {
						textField_t03.setText(String.valueOf(rs[2][0]));
						textField_tt03.setText(String.valueOf(P_T[2]));
						textField_ttt03.setText(String.valueOf(rs[2][1] > 0));
						if(rs[2][0] >= pass_count_threshold)
							sum_p ++;
						if(rs[2][1] > 0)
							sum_q ++;
						p_count++;
						q_count++;
					} else {
						textField_t03.setText("-");
						textField_tt03.setText("-");
						textField_ttt03.setText("-");
					}
					if (rdbtnSerialTestRun1.isSelected()) {
						textField_t04.setText(String.valueOf(rs[3][0]));
						textField_tt04.setText(String.valueOf(P_T[3]));
						textField_ttt04.setText(String.valueOf(rs[3][1] > 0));
						if(rs[3][0] >= pass_count_threshold)
							sum_p ++;
						if(rs[3][1] > 0)
							sum_q ++;
						p_count++;
						q_count++;
					} else {
						textField_t04.setText("-");
						textField_tt04.setText("-");
						textField_ttt04.setText("-");
					}
					if (rdbtnSerialTestRun2.isSelected()) {
						textField_t05.setText(String.valueOf(rs[4][0]));
						textField_tt05.setText(String.valueOf(P_T[4]));
						textField_ttt05.setText(String.valueOf(rs[4][1] > 0));
						if(rs[4][0] >= pass_count_threshold)
							sum_p ++;
						if(rs[4][1] > 0)
							sum_q ++;
						p_count++;
						q_count++;
					} else {
						textField_t05.setText("-");
						textField_tt05.setText("-");
						textField_ttt05.setText("-");
					}
					if (rdbtnRunsTest.isSelected()) {
						textField_t06.setText(String.valueOf(rs[5][0]));
						textField_tt06.setText(String.valueOf(P_T[5]));
						textField_ttt06.setText(String.valueOf(rs[5][1] > 0));
						if(rs[5][0] >= pass_count_threshold)
							sum_p ++;
						if(rs[5][1] > 0)
							sum_q ++;
						p_count++;
						q_count++;
					} else {
						textField_t06.setText("-");
						textField_tt06.setText("-");
						textField_ttt06.setText("-");
					}
					if (rdbtnRunsDistribution.isSelected()) {
						textField_t07.setText(String.valueOf(rs[6][0]));
						textField_tt07.setText(String.valueOf(P_T[6]));
						textField_ttt07.setText(String.valueOf(rs[6][1] > 0));
						if(rs[6][0] >= pass_count_threshold)
							sum_p ++;
						if(rs[6][1] > 0)
							sum_q ++;
						p_count++;
						q_count++;
					} else {
						textField_t07.setText("-");
						textField_tt07.setText("-");
						textField_ttt07.setText("-");
					}
					if (rdbtnLongestRunInBlock.isSelected()) {
						textField_t08.setText(String.valueOf(rs[7][0]));
						textField_tt08.setText(String.valueOf(P_T[7]));
						textField_ttt08.setText(String.valueOf(rs[7][1] > 0));
						if(rs[7][0] >= pass_count_threshold)
							sum_p ++;
						if(rs[7][1] > 0)
							sum_q ++;
						p_count++;
						q_count++;
					} else {
						textField_t08.setText("-");
						textField_tt08.setText("-");
						textField_ttt08.setText("-");
					}
					if (rdbtnBinaryDerivative.isSelected()) {
						textField_t09.setText(String.valueOf(rs[8][0]));
						textField_tt09.setText(String.valueOf(P_T[8]));
						textField_ttt09.setText(String.valueOf(rs[8][1] > 0));
						if(rs[8][0] >= pass_count_threshold)
							sum_p ++;
						if(rs[8][1] > 0)
							sum_q ++;
						p_count++;
						q_count++;
					} else {
						textField_t09.setText("-");
						textField_tt09.setText("-");
						textField_ttt09.setText("-");
					}
					if (rdbtnAutocorrelation.isSelected()) {
						textField_t10.setText(String.valueOf(rs[9][0]));
						textField_tt10.setText(String.valueOf(P_T[9]));
						textField_ttt10.setText(String.valueOf(rs[9][1] > 0));
						if(rs[9][0] >= pass_count_threshold)
							sum_p ++;
						if(rs[9][1] > 0)
							sum_q ++;
						p_count++;
						q_count++;
					} else {
						textField_t10.setText("-");
						textField_tt10.setText("-");
						textField_ttt10.setText("-");
					}
					if (rdbtnBinaryMatrixRank.isSelected()) {
						textField_t11.setText(String.valueOf(rs[10][0]));
						textField_tt11.setText(String.valueOf(P_T[10]));
						textField_ttt11.setText(String.valueOf(rs[10][1] > 0));
						if(rs[10][0] >= pass_count_threshold)
							sum_p ++;
						if(rs[10][1] > 0)
							sum_q ++;
						p_count++;
						q_count++;
					} else {
						textField_t11.setText("-");
						textField_tt11.setText("-");
						textField_ttt11.setText("-");
					}
					if (rdbtnCumulativeTest.isSelected()) {
						textField_t12.setText(String.valueOf(rs[11][0]));
						textField_tt12.setText(String.valueOf(P_T[11]));
						textField_ttt12.setText(String.valueOf(rs[11][1] > 0));
						if(rs[11][0] >= pass_count_threshold)
							sum_p ++;
						if(rs[11][1] > 0)
							sum_q ++;
						p_count++;
						q_count++;
					} else {
						textField_t12.setText("-");
						textField_tt12.setText("-");
						textField_ttt12.setText("-");
					}
					if (rdbtnApproximateEntropy.isSelected()) {
						textField_t13.setText(String.valueOf(rs[12][0]));
						textField_tt13.setText(String.valueOf(P_T[12]));
						textField_ttt13.setText(String.valueOf(rs[12][1] > 0));
						if(rs[12][0] >= pass_count_threshold)
							sum_p ++;
						if(rs[12][1] > 0)
							sum_q ++;
						p_count++;
						q_count++;
					} else {
						textField_t13.setText("-");
						textField_tt13.setText("-");
						textField_ttt13.setText("-");
					}
					if (rdbtnLinearComplexity.isSelected()) {
						textField_t14.setText(String.valueOf(rs[13][0]));
						textField_tt14.setText(String.valueOf(P_T[13]));
						textField_ttt14.setText(String.valueOf(rs[13][1] > 0));
						if(rs[13][0] >= pass_count_threshold)
							sum_p ++;
						if(rs[13][1] > 0)
							sum_q ++;
						p_count++;
						q_count++;
					} else {
						textField_t14.setText("-");
						textField_tt14.setText("-");
						textField_ttt14.setText("-");
					}
					if (rdbtnMaurersUniversal.isSelected()) {
						textField_t15.setText(String.valueOf(rs[14][0]));
						textField_tt15.setText(String.valueOf(P_T[14]));
						textField_ttt15.setText(String.valueOf(rs[14][1] > 0));
						if(rs[14][0] >= pass_count_threshold)
							sum_p ++;
						if(rs[14][1] > 0)
							sum_q ++;
						p_count++;
						q_count++;
					} else {
						textField_t15.setText("-");
						textField_tt15.setText("-");
						textField_ttt15.setText("-");
					}
					if (rdbtnDiscreteFourierTransform.isSelected()) {
						textField_t16.setText(String.valueOf(rs[15][0]));
						textField_tt16.setText(String.valueOf(P_T[15]));
						textField_ttt16.setText(String.valueOf(rs[15][1] > 0));
						if(rs[15][0] >= pass_count_threshold)
							sum_p ++;
						if(rs[15][1] > 0)
							sum_q ++;
						p_count++;
						q_count++;
					} else {
						textField_t16.setText("-");
						textField_tt16.setText("-");
						textField_ttt16.setText("-");
					}

					p_pass_rate = sum_p / p_count;
					q_pass_rate = sum_q / q_count;
					mean_pass_rate = (p_pass_rate + q_pass_rate) / 2;

					textField_p_pass.setText(String.valueOf(p_pass_rate * 100) + "%");
					textField_q_pass.setText(String.valueOf(q_pass_rate * 100) + "%");
					textField_mean_pass.setText(String.valueOf(mean_pass_rate * 100) + "%");
					
//					lblNewLabel_result
					if(mean_pass_rate <= 0.7) 
						lblNewLabel_result.setText("低强度");
					else if(mean_pass_rate > 0.7 && mean_pass_rate <= 0.85)
						lblNewLabel_result.setText("中强度");
					else if(mean_pass_rate > 0.85)
						lblNewLabel_result.setText("高强度");
						
					
					testRun.interrupt();
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}
}