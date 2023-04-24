package com.ciomp.dataCapture.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.ComponentOrientation;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.MediaTracker;
import java.awt.SystemColor;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.io.File;
import java.io.Serial;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.util.List;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuBar;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.filechooser.FileSystemView;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

import org.jfree.data.xy.XYSeries;
import org.pcap4j.core.NotOpenException;
import org.pcap4j.core.PcapNativeException;

import com.ciomp.dataCapture.config.FilterConfig;
import com.ciomp.dataCapture.service.CaptureServicePcap4j;
import com.ciomp.dataCapture.service.DevicesServicePcap4j;
import com.ciomp.dataCapture.ui.renderer.DevicesTableRenderer;
import com.ciomp.dataCapture.ui.renderer.PacketTableRenderer;

public class MainFrame extends JFrame implements ActionListener {
	private static final long serialVersionUID = 1L;

	public JFrame frame = new JFrame();;

	private final JMenuBar headerMenuBar = new JMenuBar(); // 建立菜单栏
	private final MyJMenu fileMenu = new MyJMenu("文件(F)");
	private final MyJMenu settingsMenu = new MyJMenu("设置(S)");
	private final MyJMenu analysisMenu = new MyJMenu("分析(A)");
	private final MyJMenu helpMenu = new MyJMenu("帮助(H)");
	public final MyJMenuItem saveItem = new MyJMenuItem(null, "保存(S)");
	private final MyJMenuItem exitItem = new MyJMenuItem(null, "退出(X)");
	private final MyJMenuItem fileUploadItem = new MyJMenuItem(null, "打开(L)");
	private final MyJMenuItem helpItem = new MyJMenuItem(null, "帮助(H)");
	private final MyJMenuItem clearItem = new MyJMenuItem(null, "保存(S)");
	private final MyJMenuItem ipsecAnalysis = new MyJMenuItem(null, "Ipsec VPN");
	private final MyJMenuItem extractESPDataMenuItem = new MyJMenuItem(null, "提取ESP数据");
	MyJMenuItem saveHexAsTextMenuItem = new MyJMenuItem(
			new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/txt.png"))), "", 120,
			30);
	MyJMenuItem saveBytesAsTextMenuItem = new MyJMenuItem(
			new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/txt.png"))), "", 120,
			30);
	MyJMenuItem saveBinAsTextMenuItem = new MyJMenuItem(
			new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/txt.png"))), "", 120,
			30);

	private final Image logoIcon = getImage();// 程序图标
	private final Icon resetIcon = new ImageIcon(
			new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/reset.png"))).getImage()
					.getScaledInstance(14, 14, Image.SCALE_SMOOTH));
	public final Icon startCaptureIcon = new ImageIcon(
			new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/start.png"))).getImage()
					.getScaledInstance(14, 14, Image.SCALE_SMOOTH));
	public final Icon stopCapturingIcon = new ImageIcon(
			new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/stop.png"))).getImage()
					.getScaledInstance(12, 12, Image.SCALE_SMOOTH));
	private final Icon bottomCaptureStartStatus = resizeIcon("/resources/icons/bottomCaptureStartStatus.png", 15, 15);
	private final Icon bottomCaptureStopStatus = resizeIcon("/resources/icons/bottomCaptureStopStatus.png", 15, 15);
	private final Icon capturingIcon = resizeIcon("/resources/icons/capturing.gif", 20, 20);
	private final Icon bottomCapturePauseStatus = new ImageIcon(new ImageIcon(
			Objects.requireNonNull(this.getClass().getResource("/resources/icons/bottomCapturePauseStatus.png")))
					.getImage().getScaledInstance(15, 15, Image.SCALE_SMOOTH));
	private final Icon scroll2endIcon = new ImageIcon(
			new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/scroll2end.png")))
					.getImage().getScaledInstance(10, 10, Image.SCALE_SMOOTH));
	private final Icon scroll2topIcon = new ImageIcon(
			new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/scroll2top.png")))
					.getImage().getScaledInstance(10, 10, Image.SCALE_SMOOTH));
	private final Icon coloredTableIcon = resizeIcon("/resources/icons/coloredTable.png", 16, 16);
	private final Icon monoColorTableIcon = resizeIcon("/resources/icons/monoColorTable.png", 16, 16);

	public JPanel contentPanel;

	private final JLabel filterLabel = new JLabel("Filter :",
			new ImageIcon(
					new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/search.png")))
							.getImage().getScaledInstance(18, 18, Image.SCALE_SMOOTH)),
			SwingConstants.CENTER);
	private final JLabel ipsecCaptureLabel = new JLabel("数据捕获",
			new ImageIcon(
					new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/logo.png")))
							.getImage().getScaledInstance(48, 48, Image.SCALE_SMOOTH)),
			SwingConstants.RIGHT);
	private final JLabel textLogoLabel = new JLabel("",
			new ImageIcon(new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/TextLogo.png")))
					.getImage().getScaledInstance(734, 70, Image.SCALE_SMOOTH)),
			SwingConstants.RIGHT);
	private final JLabel homePageBottomLabel = new JLabel("  已准备好加载或捕获",
			new ImageIcon(
					new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/readyEdit.png")))
							.getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH)),
			SwingConstants.LEFT);
	private final JLabel dataCaptureBottomLabel = new JLabel(new ImageIcon(
			new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/readyEdit.png")))
					.getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH)),
			SwingConstants.LEFT);
	private final JLabel dataCaptureStartStopLabel = new JLabel(new ImageIcon(new ImageIcon(
			Objects.requireNonNull(this.getClass().getResource("/resources/icons/bottomCaptureStopStatus.png")))
					.getImage().getScaledInstance(15, 15, Image.SCALE_SMOOTH)),
			SwingConstants.LEFT);
	private final JLabel bottomFramePullLabel = new JLabel(new ImageIcon(
			new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/bottomFramePull.png")))
					.getImage().getScaledInstance(12, 12, Image.SCALE_SMOOTH)),
			SwingConstants.RIGHT);
	private final JLabel homeBottomFramePullLabel = new JLabel(new ImageIcon(
			new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/bottomFramePull.png")))
					.getImage().getScaledInstance(12, 12, Image.SCALE_SMOOTH)),
			SwingConstants.RIGHT);
	private JLabel displayFormatSetLabel;
	private JLabel statusBarDevName;
	private JLabel toolButtonStatusIcon;
	private JLabel bottomCaptureStatusLabel;

	public final MyRoundRectButton saveButton = new MyRoundRectButton("",
			new ImageIcon(
					new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/save.png")))
							.getImage()));
	private final MyRoundRectButton uploadButton = new MyRoundRectButton("",
			new ImageIcon(
					new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/open.png")))
							.getImage()));
	private final MyRoundRectButton devicesButton = new MyRoundRectButton("",
			new ImageIcon(
					new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/devs.png")))
							.getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH)));
	public final MyRoundRectButton start_stop_button = new MyRoundRectButton("", (ImageIcon) startCaptureIcon);
	private final MyRoundRectButton clearButton = new MyRoundRectButton("",
			new ImageIcon(
					new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/clear.png")))
							.getImage()));
	private final MyRoundRectButton exportEspListButton = new MyRoundRectButton("", new ImageIcon(
			new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/ESP.png"))).getImage()));
	private final MyRoundRectButton coloredTableButton = new MyRoundRectButton("", new ImageIcon(
			new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/coloredTable.png")))
					.getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH)));
	private final MyRoundRectButton moreFilterButton = new MyRoundRectButton("",
			new ImageIcon(
					new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/plus.png")))
							.getImage().getScaledInstance(10, 10, Image.SCALE_SMOOTH)));
	private final JButton scrollEndButton = new MyRoundRectButton("", new ImageIcon(
			new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/scroll2top.png")))
					.getImage().getScaledInstance(10, 10, Image.SCALE_SMOOTH)));
	private final MyRoundRectButton zoom_out_button = new MyRoundRectButton("",
			new ImageIcon(
					new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/zoom_out.png")))
							.getImage().getScaledInstance(14, 14, Image.SCALE_SMOOTH)));
	private final MyRoundRectButton resetButton = new MyRoundRectButton("", (ImageIcon) resetIcon);
	private final MyRoundRectButton zoom_in_button = new MyRoundRectButton("",
			new ImageIcon(
					new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/zoom_in.png")))
							.getImage().getScaledInstance(14, 14, Image.SCALE_SMOOTH)));
	private final MyRoundRectButton randomnessButton = new MyRoundRectButton("", 
			new ImageIcon(
					new ImageIcon(Objects.requireNonNull(this.getClass().getResource("/resources/icons/randomness.png")))
							.getImage().getScaledInstance(18, 18, Image.SCALE_SMOOTH)));
	private JButton moreFilterCancelButton;
	private JButton moreFilterOKButton;

	private JPanel homePagePanel;
	private JPanel dataCapturePanel;
	private final JPanel welcomePanel = new JPanel();
	private JPanel moreFilterPanel;

	public JComboBox<String> filterComboBox;
	public JComboBox<String> deviceTypeComboBox;

	private DisplayStyleSetPopup displayStyleSetPopup;

	private CardLayout contentPanelLayout;

	private final String packetDetailText = "\r\n" + "\r\n"
			+ "8 888888888o            .8.              ,o888888o.    8 8888     ,88' 8 8888888888   8888888 8888888888           8 888888888o.      8 8888888888   8888888 8888888888          .8.           8 8888 8 8888         \r\n"
			+ "8 8888    `88.         .888.            8888     `88.  8 8888    ,88'  8 8888               8 8888                 8 8888    `^888.   8 8888               8 8888               .888.          8 8888 8 8888         \r\n"
			+ "8 8888     `88        :88888.        ,8 8888       `8. 8 8888   ,88'   8 8888               8 8888                 8 8888        `88. 8 8888               8 8888              :88888.         8 8888 8 8888         \r\n"
			+ "8 8888     ,88       . `88888.       88 8888           8 8888  ,88'    8 8888               8 8888                 8 8888         `88 8 8888               8 8888             . `88888.        8 8888 8 8888         \r\n"
			+ "8 8888.   ,88'      .8. `88888.      88 8888           8 8888 ,88'     8 888888888888       8 8888                 8 8888          88 8 888888888888       8 8888            .8. `88888.       8 8888 8 8888         \r\n"
			+ "8 888888888P'      .8`8. `88888.     88 8888           8 8888 88'      8 8888               8 8888                 8 8888          88 8 8888               8 8888           .8`8. `88888.      8 8888 8 8888         \r\n"
			+ "8 8888            .8' `8. `88888.    88 8888           8 888888<       8 8888               8 8888                 8 8888         ,88 8 8888               8 8888          .8' `8. `88888.     8 8888 8 8888         \r\n"
			+ "8 8888           .8'   `8. `88888.   `8 8888       .8' 8 8888 `Y8.     8 8888               8 8888                 8 8888        ,88' 8 8888               8 8888         .8'   `8. `88888.    8 8888 8 8888         \r\n"
			+ "8 8888          .888888888. `88888.     8888     ,88'  8 8888   `Y8.   8 8888               8 8888                 8 8888    ,o88P'   8 8888               8 8888        .888888888. `88888.   8 8888 8 8888         \r\n"
			+ "8 8888         .8'       `8. `88888.     `8888888P'    8 8888     `Y8. 8 888888888888       8 8888                 8 888888888P'      8 888888888888       8 8888       .8'       `8. `88888.  8 8888 8 888888888888 \r\n"
			+ "                                                                                                                                                                                                                     \r\n";
	private final String packetHexText = "\r\n" + "\r\n"
			+ "8 888888888o            .8.              ,o888888o.    8 8888     ,88' 8 8888888888   8888888 8888888888           8 8888        8 8 8888888888   `8.`8888.      ,8' \r\n"
			+ "8 8888    `88.         .888.            8888     `88.  8 8888    ,88'  8 8888               8 8888                 8 8888        8 8 8888          `8.`8888.    ,8'  \r\n"
			+ "8 8888     `88        :88888.        ,8 8888       `8. 8 8888   ,88'   8 8888               8 8888                 8 8888        8 8 8888           `8.`8888.  ,8'   \r\n"
			+ "8 8888     ,88       . `88888.       88 8888           8 8888  ,88'    8 8888               8 8888                 8 8888        8 8 8888            `8.`8888.,8'    \r\n"
			+ "8 8888.   ,88'      .8. `88888.      88 8888           8 8888 ,88'     8 888888888888       8 8888                 8 8888        8 8 888888888888     `8.`88888'     \r\n"
			+ "8 888888888P'      .8`8. `88888.     88 8888           8 8888 88'      8 8888               8 8888                 8 8888        8 8 8888             .88.`8888.     \r\n"
			+ "8 8888            .8' `8. `88888.    88 8888           8 888888<       8 8888               8 8888                 8 8888888888888 8 8888            .8'`8.`8888.    \r\n"
			+ "8 8888           .8'   `8. `88888.   `8 8888       .8' 8 8888 `Y8.     8 8888               8 8888                 8 8888        8 8 8888           .8'  `8.`8888.   \r\n"
			+ "8 8888          .888888888. `88888.     8888     ,88'  8 8888   `Y8.   8 8888               8 8888                 8 8888        8 8 8888          .8'    `8.`8888.  \r\n"
			+ "8 8888         .8'       `8. `88888.     `8888888P'    8 8888     `Y8. 8 888888888888       8 8888                 8 8888        8 8 888888888888 .8'      `8.`8888. \r\n"
			+ "                                                                                                                                                                     \r\n";
	private String packetDisplayStyle;
	private final String[] columnNames = { "No.", "Time", "Source", "Destination", "Protocol", "Length", "Info" };
	private int displayFormat = 0; // packet区域数据展示格式，0 代表Text，1代表Xml
	public final int DATA_SAVING = 2;
	public final int FRAME_EXITING = 0;

	private JTextArea packetDetailArea;
	private JTextArea packetHexArea;
	private MyRoundJTextField moreFilterField;

	private final DefaultTableModel packetTableModel;

	// services renderer
	public static DevicesServicePcap4j devicesService;
	private final PacketTableRenderer coloredPacketTableRenderer;

//	private final CaptureServiceJnetpcap captureService;
	private final CaptureServicePcap4j captureService;
	private static DevicesTableRenderer devicesTableRenderer = new DevicesTableRenderer();

	private boolean isColoredPacketTable = true;
	private boolean isStyleSetPopup = false;
	private boolean isScrolled2Top = false;
	private boolean ismoreFilterPanelVisible = false;

	private JScrollPane packetTableScrollPane;
	private JScrollPane devicesTableScrollPane;

	private static JTable devicesTable;
	public static JTable packetTable;

	// 数据存储和上传加载
	File currentDir = FileSystemView.getFileSystemView().getHomeDirectory(); // current directory

	/**
	 * Create the application.
	 */
	public MainFrame() {
		packetTableModel = new DefaultTableModel(columnNames, 0) {
			@Serial
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}

			@Override
			public Class<?> getColumnClass(int columnIndex) {
				if (columnIndex == 0 || columnIndex == 5)
					return Integer.class;
				else
					return String.class;

			}
		};

		// 调用Pcap，初始化devices和packet 的 Service
		devicesService = new DevicesServicePcap4j();
		captureService = new CaptureServicePcap4j(packetTableModel, this); // Pcap4j类库
		coloredPacketTableRenderer = new PacketTableRenderer(captureService);
//		captureService = new CaptureServiceJnetpcap(packetTableModel);		// jnetpcap类库
//		coloredPacketTableRenderer = new PacketTableRenderer(captureService);

		// 初始化程序UI
		initializeUI();

		// 初始化状态栏
		initialStatusBar();

		// 初始化按钮状态
		initialButtons();

		// 初始化devices列表
		initialDevicesTable();

		// 初始化数据列表
		packetDisplayStyle = displayFormatSetLabel.getText();
		initialPacketCaptureTable();

		// 启动滚动panel
		new SmartScroller(packetTableScrollPane);
		new SmartScroller(devicesTableScrollPane, 0, 0); // 使scroll处于顶部

		// 最后在Main类中可视化Frame

	}

	/**
	 * Initialize the contents of the frame.
	 */
	private void initializeUI() {
		frame.setMinimumSize(new Dimension(600, 300));
		frame.getContentPane().setBackground(SystemColor.window);
		frame.getContentPane().setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
		frame.getContentPane().setLayout(new BorderLayout(0, 0)); // new BorderLayout(h_gap,
																	// v_gap)，h_gap、v_gap代表水平间距、垂直间距
		frame.setIconImage(logoIcon);
		frame.setTitle("IpsecCapture");
		frame.setSize(1090, 700);
		frame.setLocationRelativeTo(null);

		frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // 添加框架的关闭事件处理
																	// EXIT_ON_CLOSE（关闭窗体），DO_NOTHING_ON_CLOSE（不做处理）
		frame.addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				if (packetTableModel.getRowCount() > 0) {
					SaveWarnDialog warn = new SaveWarnDialog(frame, "未保存数据",
							"<html><body>" + "您是否要保存已捕获的数据？" + "<br>" + "若不保存，已经捕获的分组将丢失！" + "<body></html>", "保存",
							"直接退出，不保存");
					warn.setVisible(true);

					switch (warn.capStatus) { // 1 保存 2 继续不保存 3 取消 0 初始状态
					case "1":
						captureService.savePacketData(FRAME_EXITING);
						break;
					case "2":
						captureService.stopCapture();
						frame.dispose();
						break;
					case "3":
						break;
					}
					warn.capStatus = "0"; // 恢复初始化状态
				} else {
					frame.dispose();
				}
			}
		});
		headerMenuBar.setBorderPainted(false);
		headerMenuBar.setPreferredSize(new Dimension(0, 30));
		headerMenuBar.setBorder(null);
		headerMenuBar.setAutoscrolls(true);
		headerMenuBar.setBackground(Color.WHITE);

		fileMenu.setActionCommand("文件(F)");
		fileMenu.setBackground(new Color(250, 250, 250, 0));
		fileMenu.setBorder(null);
		headerMenuBar.add(fileMenu);

		saveItem.setBorder(null);
		saveItem.setActionCommand("保存(S)");
		saveItem.setFont(new Font("微软雅黑", Font.PLAIN, 12));
		saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK)); // InputEvent的CTRL_DOWN_MASK
																									// 已deprecated，由CTRL_DOWN_MASK替代
		fileMenu.add(saveItem);

		fileUploadItem.setBorder(null);
		fileUploadItem.setActionCommand("上传(L)");
		fileMenu.add(fileUploadItem);
		fileUploadItem.setFont(new Font("微软雅黑", Font.PLAIN, 12));
		fileUploadItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_L, InputEvent.CTRL_DOWN_MASK));

		JSeparator separator = new JSeparator();
		separator.setForeground(Color.GRAY);
		fileMenu.add(separator);

		exitItem.setBorder(null);
		exitItem.setActionCommand("退出(Q)");
		exitItem.setFont(new Font("微软雅黑", Font.PLAIN, 12));
		exitItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
		fileMenu.add(exitItem);

		settingsMenu.setActionCommand("设置(S)");
		settingsMenu.setBorder(null);
		settingsMenu.setBackground(new Color(250, 250, 250, 0));
		headerMenuBar.add(settingsMenu);

		clearItem.setBorder(null);
		clearItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK));
		clearItem.setText("清空(R)");
		clearItem.setFont(new Font("微软雅黑", Font.PLAIN, 12));
		clearItem.setActionCommand("清空(R)");
		settingsMenu.add(clearItem);

		analysisMenu.setActionCommand("分析(A)");
		analysisMenu.setBorder(null);
		analysisMenu.setBackground(new Color(250, 250, 250, 0));
		headerMenuBar.add(analysisMenu);

		ipsecAnalysis.setFont(new Font("微软雅黑", Font.PLAIN, 12));
		ipsecAnalysis.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_I, InputEvent.CTRL_DOWN_MASK));
		ipsecAnalysis.setBorder(null);
		ipsecAnalysis.setActionCommand("分析(A)");
		analysisMenu.add(ipsecAnalysis);

		extractESPDataMenuItem.setFont(new Font("微软雅黑", Font.PLAIN, 12));
		extractESPDataMenuItem.setBorder(null);
		extractESPDataMenuItem.setActionCommand("分析(A)");
		analysisMenu.add(extractESPDataMenuItem);

		helpMenu.setBackground(new Color(250, 250, 250, 0));
		helpMenu.setBorder(null);
		headerMenuBar.add(helpMenu);

		helpItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_H, InputEvent.CTRL_DOWN_MASK));
		helpItem.setBorder(null);
		helpItem.setActionCommand("帮助(H)");
		helpMenu.add(helpItem);

		JPanel toolPanel_1 = new JPanel();
		toolPanel_1.setBackground(SystemColor.window);
		toolPanel_1.setPreferredSize(new Dimension(10, 50));
		toolPanel_1.setLayout(new GridLayout(2, 0, 0, 0));

		JToolBar toolPanel_1_bar = new JToolBar();
		toolPanel_1_bar.setBackground(new Color(240, 240, 240));
		toolPanel_1_bar.setBorder(null);
		toolPanel_1_bar.setFloatable(false);

		saveButton.setMaximumSize(new Dimension(25, 25));
		saveButton.setToolTipText("保存");
		saveButton.setOpaque(false);
		saveButton.setEnabled(false);
		saveButton.setBorder(null);
		saveButton.setActionCommand("设备列表按钮");
		toolPanel_1_bar.add(saveButton);

		JSeparator separator_4 = new JSeparator();
		separator_4.setMaximumSize(new Dimension(6, 0));
		toolPanel_1_bar.add(separator_4);

		uploadButton.setToolTipText("上传文件");
		uploadButton.setOpaque(false);
		uploadButton.setMaximumSize(new Dimension(25, 25));
		uploadButton.setBorder(null);
		uploadButton.setActionCommand("清空按钮");
		toolPanel_1_bar.add(uploadButton);

		devicesButton.setToolTipText("设备列表");
		devicesButton.setMaximumSize(new Dimension(25, 25)); // max控制组件大小
		devicesButton.setActionCommand("设备列表按钮");
		devicesButton.setBorder(null);
		devicesButton.setOpaque(false);
		devicesButton.setEnabled(false);
		toolPanel_1_bar.add(devicesButton);

		JSeparator separator_2 = new JSeparator();
		separator_2.setMaximumSize(new Dimension(6, 0));
		separator_2.setBorder(null);
		toolPanel_1_bar.add(separator_2);

		start_stop_button.setToolTipText("开始");
		start_stop_button.setBorder(null);
		start_stop_button.setActionCommand("启停按钮");
		start_stop_button.setOpaque(false);
		start_stop_button.setMaximumSize(new Dimension(25, 25));
		start_stop_button.setEnabled(false);
		toolPanel_1_bar.add(start_stop_button);

		JPanel toolPanel_1_panel = new JPanel();
		toolPanel_1_panel.setBackground(new Color(240, 240, 240));
		toolPanel_1_panel.setBorder(new MatteBorder(1, 0, 1, 0, new Color(192, 192, 192)));
		toolPanel_1_panel.setLayout(new BorderLayout(0, 0));

		filterLabel.setForeground(Color.BLACK);
		filterLabel.setBackground(SystemColor.window);
		filterLabel.setPreferredSize(new Dimension(80, 19));
		filterLabel.setFont(new Font("Georgia", Font.PLAIN, 12));
		toolPanel_1_panel.add(filterLabel, BorderLayout.WEST);

		JPanel filterLayeredPane = new JPanel();
		toolPanel_1_panel.add(filterLayeredPane, BorderLayout.CENTER);
		filterLayeredPane.setLayout(new BorderLayout(0, 0));

		JLabel filterPlaceholderLabel = setPlaceholder();
		filterPlaceholderLabel.setPreferredSize(new Dimension(34, 23));
		filterPlaceholderLabel.setOpaque(false);
		filterLayeredPane.add(filterPlaceholderLabel, BorderLayout.SOUTH);

		filterComboBox = new JComboBox<String>();
		filterComboBox.setPreferredSize(new Dimension(34, 23));
		filterComboBox.setSelectedIndex(-1);
		filterComboBox.setBorder(null);
		filterComboBox.setUI(new MyFilterJComboBoxUI());
		filterComboBox.setEditable(true);
		filterComboBox.getEditor().getEditorComponent().addFocusListener(new FocusListener() {
			// 输入时，将提示语句设置为不显示
			@Override
			public void focusGained(FocusEvent e) {
				filterPlaceholderLabel.setVisible(false);
			}

			@Override
			public void focusLost(FocusEvent e) {
				JTextField textField = (JTextField) e.getComponent();
				String text = textField.getText();
				if (text == null || text.length() == 0) {
					filterPlaceholderLabel.setVisible(true);
				}
			}
		});
		filterLayeredPane.add(filterComboBox, BorderLayout.NORTH);
		FilterConfig filterConfig = new FilterConfig(filterComboBox, captureService);
		filterPlaceholderLabel.setVisible(true);

		toolPanel_1.add(toolPanel_1_bar);

		JSeparator separator_3 = new JSeparator();
		separator_3.setMaximumSize(new Dimension(6, 0));
		toolPanel_1_bar.add(separator_3);

		clearButton.setMaximumSize(new Dimension(25, 25));
		clearButton.setToolTipText("清空");
		clearButton.setEnabled(false);
		clearButton.setBorder(null);
		clearButton.setActionCommand("清空按钮");
		toolPanel_1_bar.add(clearButton);

		JSeparator separator_5 = new JSeparator();
		separator_5.setMaximumSize(new Dimension(6, 0));
		toolPanel_1_bar.add(separator_5);
		toolPanel_1.add(toolPanel_1_panel);

		exportEspListButton.setToolTipText("存储ESP包");
		exportEspListButton.setMaximumSize(new Dimension(25, 25));
		exportEspListButton.setEnabled(true);
		exportEspListButton.setBorder(null);
		exportEspListButton.setActionCommand("清空按钮");
		toolPanel_1_bar.add(exportEspListButton);
		
		randomnessButton.setToolTipText("随机性分析");
		randomnessButton.setMaximumSize(new Dimension(25, 25));
		randomnessButton.setEnabled(true);
		randomnessButton.setBorder(null);
		randomnessButton.setActionCommand("随机性分析");
		toolPanel_1_bar.add(randomnessButton);

		// panel_19 为网格划分，有几个组件则划分几个网格
		JPanel panel_19 = new JPanel();
		panel_19.setOpaque(false);
		panel_19.setPreferredSize(new Dimension(150, 25));
		toolPanel_1_panel.add(panel_19, BorderLayout.EAST);
		panel_19.setLayout(new GridLayout(0, 6, 0, 0));
		moreFilterButton.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
			}
		});

		moreFilterButton.setPreferredSize(new Dimension(25, 25));
		moreFilterButton.setMinimumSize(new Dimension(25, 25));
		panel_19.add(moreFilterButton);

		coloredTableButton.setToolTipText("彩色表格");
		coloredTableButton.setBorder(null);
		coloredTableButton.setBackground(new Color(0, 0, 0));
		coloredTableButton.setOpaque(false);
		coloredTableButton.setMinimumSize(new Dimension(25, 25));
		coloredTableButton.setPreferredSize(new Dimension(25, 25));
		panel_19.add(coloredTableButton);
		coloredTableButton.setEnabled(false);

		scrollEndButton.setToolTipText("滚动至底部"); // 初始默认
		scrollEndButton.setBorder(null);
		scrollEndButton.setOpaque(false);
		scrollEndButton.setBackground(new Color(0, 0, 0));
		panel_19.add(scrollEndButton);
		scrollEndButton.setEnabled(false);

		zoom_in_button.setToolTipText("放大文本");
		zoom_in_button.setOpaque(false);
		zoom_in_button.setEnabled(false);
		zoom_in_button.setBorder(null);
		zoom_in_button.setBackground(Color.BLACK);
		panel_19.add(zoom_in_button);

		zoom_out_button.setToolTipText("缩小文本");
		zoom_out_button.setOpaque(false);
		zoom_out_button.setEnabled(false);
		zoom_out_button.setBorder(null);
		zoom_out_button.setBackground(Color.BLACK);
		panel_19.add(zoom_out_button);
		resetButton.setToolTipText("重置");

		resetButton.setBorder(null);
		resetButton.setBackground(new Color(0, 0, 0));
		resetButton.setOpaque(false);
		resetButton.setEnabled(false);
		panel_19.add(resetButton);

		frame.getContentPane().add(toolPanel_1, BorderLayout.NORTH);

		JPanel panel_22 = new JPanel();
		frame.getContentPane().add(panel_22, BorderLayout.CENTER);
		panel_22.setLayout(new BorderLayout(0, 0));

		moreFilterPanel = new JPanel();
		panel_22.add(moreFilterPanel, BorderLayout.NORTH);
		moreFilterPanel.setPreferredSize(new Dimension(10, 25));
		moreFilterPanel.setVisible(false);
		moreFilterPanel.setLayout(null);

		JLabel moreFilterLabel = new JLabel("自定义过滤器");
		moreFilterLabel.setFont(new Font("新宋体", Font.PLAIN, 12));
		moreFilterLabel.setBounds(20, 5, 80, 15);
		moreFilterPanel.add(moreFilterLabel);

		moreFilterField = new MyRoundJTextField(2, 2, 0, 0, 0);
		moreFilterField.setColumns(10);
		moreFilterField.setBorder(new LineBorder(new Color(0, 0, 0), 1, true));
		moreFilterField.setBackground(Color.WHITE);
		moreFilterField.setBounds(120, 2, 180, 21);
		moreFilterPanel.add(moreFilterField);
		
		moreFilterOKButton = new JButton("确认");
		moreFilterOKButton.setBounds(316, 1, 93, 23);
		moreFilterPanel.add(moreFilterOKButton);
		
		moreFilterCancelButton = new JButton("取消");
		moreFilterCancelButton.setActionCommand("");
		moreFilterCancelButton.setBounds(419, 1, 93, 23);
		moreFilterPanel.add(moreFilterCancelButton);

		contentPanelLayout = new CardLayout(0, 0);
		contentPanel = new JPanel(contentPanelLayout);
		panel_22.add(contentPanel, BorderLayout.CENTER);
		contentPanel.setOpaque(false);
		contentPanel.setSize(new Dimension(0, 18));
		contentPanel.setBackground(SystemColor.window);

		homePagePanel = new JPanel();
		homePagePanel.setName("homePagePanel");
		homePagePanel.setBackground(SystemColor.window);
		contentPanel.add(homePagePanel, "homePagePanel");
		homePagePanel.setLayout(new BorderLayout(0, 0));

		JPanel homeNorthPanel = new JPanel();
		homeNorthPanel.setBackground(SystemColor.window);
		homeNorthPanel.setBorder(null);
		homeNorthPanel.setPreferredSize(new Dimension(10, 120));
		homePagePanel.add(homeNorthPanel, BorderLayout.NORTH);
		homeNorthPanel.setLayout(new BorderLayout(0, 0));

		welcomePanel.setBackground(SystemColor.window);
		welcomePanel.setFont(new Font("华文中宋", Font.PLAIN, 14));
		welcomePanel.setAlignmentY(Component.TOP_ALIGNMENT);
		welcomePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
		welcomePanel.setInheritsPopupMenu(true);
		homeNorthPanel.add(welcomePanel, BorderLayout.CENTER);
		FlowLayout fl_welcomePanel = new FlowLayout(FlowLayout.LEFT, 0, 10);
		fl_welcomePanel.setAlignOnBaseline(true);
		welcomePanel.setLayout(fl_welcomePanel);

		Component horizontalGlue_6 = Box.createHorizontalGlue();
		horizontalGlue_6.setPreferredSize(new Dimension(60, 0));
		welcomePanel.add(horizontalGlue_6);

		JTextField welcomeTextField = new MyRoundJTextField(12, 12, 151, 196, 249);
		welcomeTextField.setFocusable(false);
		welcomeTextField.setEditable(false);
		welcomeTextField.setBackground(new Color(151, 196, 240));
		welcomeTextField.setMargin(new Insets(0, 0, 0, 0));
		welcomeTextField.setHorizontalAlignment(SwingConstants.CENTER);
		welcomeTextField.setBorder(null);
		welcomeTextField.setFont(new Font("华文楷体", Font.PLAIN, 16));
		welcomeTextField.setText("欢迎使用 IpsecCapture");
		welcomeTextField.setPreferredSize(new Dimension(180, 30));
		welcomePanel.add(welcomeTextField);
		welcomeTextField.setColumns(14);

		JPanel logoPane = new JPanel();
		logoPane.setBackground(SystemColor.window);
		homeNorthPanel.add(logoPane, BorderLayout.SOUTH);
		logoPane.setLayout(new BorderLayout(0, 0));
		ipsecCaptureLabel.setForeground(new Color(136, 138, 155));
		ipsecCaptureLabel.setBackground(SystemColor.window);
		ipsecCaptureLabel.setAlignmentY(0.0f);
		ipsecCaptureLabel.setPreferredSize(new Dimension(300, 48));
		logoPane.add(ipsecCaptureLabel, BorderLayout.WEST);
		ipsecCaptureLabel.setIconTextGap(8);

		ipsecCaptureLabel.setFont(new Font("华文楷体", Font.BOLD, 20));

		JPanel devicesInfoPanel = new JPanel();
		devicesInfoPanel.setBackground(SystemColor.window);
		devicesInfoPanel.setFont(new Font("Dialog", Font.PLAIN, 12));
		homePagePanel.add(devicesInfoPanel, BorderLayout.CENTER);
		devicesInfoPanel.setLayout(new BorderLayout(0, 0));

		JPanel panel = new JPanel();
		panel.setBackground(SystemColor.window);
		panel.setPreferredSize(new Dimension(0, 40));
		devicesInfoPanel.add(panel, BorderLayout.NORTH);
		panel.setLayout(new BorderLayout(0, 0));

		JPanel panel_1 = new JPanel();
		panel_1.setBackground(SystemColor.window);
		panel.add(panel_1, BorderLayout.CENTER);
		panel_1.setLayout(new BorderLayout(0, 0));

		JPanel panel_2 = new JPanel();
		panel_2.setBackground(SystemColor.window);
		panel_1.add(panel_2, BorderLayout.WEST);
		panel_2.setLayout(new BorderLayout(0, 0));

		JLabel label = new JLabel("···");
		panel_2.add(label, BorderLayout.WEST);
		label.setFont(new Font("Times New Roman", Font.BOLD, 16));

		JLabel devicesFilterLabel = new JLabel("使用这个过滤器: ");
		panel_2.add(devicesFilterLabel);
		devicesFilterLabel.setFont(new Font("新宋体", Font.PLAIN, 12));

		MyRoundJTextField deviceFilterField = new MyRoundJTextField(6, 6, 0, 0, 0);
		deviceFilterField.setPreferredSize(new Dimension(7, 12));
		deviceFilterField.setColumns(10);
		deviceFilterField.setBorder(new LineBorder(new Color(0, 0, 0), 1, true));
		deviceFilterField.setBackground(Color.WHITE);
		panel_1.add(deviceFilterField, BorderLayout.CENTER);

		JPanel panel_3 = new JPanel();
		panel_3.setForeground(SystemColor.window);
		panel_3.setOpaque(false);
		panel_3.setBorder(null);
		panel_3.setPreferredSize(new Dimension(200, 10));
		panel_3.setBackground(SystemColor.window);
		panel_1.add(panel_3, BorderLayout.EAST);
		panel_3.setLayout(new BorderLayout(0, 0));

		deviceTypeComboBox = new JComboBox<>();
		deviceTypeComboBox.addItem("--请选择--");
		deviceTypeComboBox.addItem("wired");
		deviceTypeComboBox.addItem("wireless");
		deviceTypeComboBox.setFont(new Font("新宋体", Font.PLAIN, 12));
		deviceTypeComboBox.setUI(new MyFilterJComboBoxUI());
		panel_3.add(deviceTypeComboBox, BorderLayout.WEST);

		Component horizontalGlue_5 = Box.createHorizontalGlue();
		horizontalGlue_5.setPreferredSize(new Dimension(60, 0));
		panel_3.add(horizontalGlue_5, BorderLayout.EAST);

		Component horizontalGlue_4 = Box.createHorizontalGlue();
		horizontalGlue_4.setPreferredSize(new Dimension(60, 0));
		panel.add(horizontalGlue_4, BorderLayout.WEST);

		Component verticalGlue_2 = Box.createVerticalGlue();
		verticalGlue_2.setPreferredSize(new Dimension(0, 9));
		panel.add(verticalGlue_2, BorderLayout.NORTH);

		Component verticalGlue_3 = Box.createVerticalGlue();
		verticalGlue_3.setPreferredSize(new Dimension(0, 9));
		panel.add(verticalGlue_3, BorderLayout.SOUTH);

		JPanel panel_4 = new JPanel();
		panel_4.setOpaque(false);
		panel_4.setBackground(SystemColor.window);
		panel_4.setBorder(null);
		devicesInfoPanel.add(panel_4, BorderLayout.CENTER);
		panel_4.setLayout(new BorderLayout(0, 0));

		JPanel panel_5 = new JPanel();
		panel_5.setBackground(SystemColor.window);
		panel_4.add(panel_5, BorderLayout.CENTER);
		panel_5.setLayout(new BorderLayout(0, 0));

		devicesTableScrollPane = new JScrollPane();
		devicesTableScrollPane.getVerticalScrollBar().setUI(new MyScrollBarUI());
		panel_5.add(devicesTableScrollPane, BorderLayout.CENTER);

		devicesTable = new JTable();
		devicesTable.setRowHeight(18);
		devicesTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
		devicesTableScrollPane.setViewportView(devicesTable);

		glue(panel_5);

		Component verticalGlue = Box.createVerticalGlue();
		verticalGlue.setPreferredSize(new Dimension(0, 40));
		panel_5.add(verticalGlue, BorderLayout.SOUTH);

		Component verticalGlue_1 = Box.createVerticalGlue();
		verticalGlue_1.setPreferredSize(new Dimension(0, 20));
		panel_5.add(verticalGlue_1, BorderLayout.NORTH);

		JPanel panel_6 = new JPanel();
		panel_6.setPreferredSize(new Dimension(10, 120));
		panel_6.setOpaque(false);
		panel_4.add(panel_6, BorderLayout.SOUTH);
		panel_6.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));
		panel_6.add(textLogoLabel);

		Component horizontalGlue_5_1 = Box.createHorizontalGlue();
		horizontalGlue_5_1.setPreferredSize(new Dimension(30, 0));
		panel_6.add(horizontalGlue_5_1);

		JPanel panel_21 = new JPanel();
		panel_21.setBorder(null);
		panel_21.setOpaque(false);
		panel_21.setPreferredSize(new Dimension(110, 110));
		panel_21.setLayout(null);
		ClockPaint clockPaint = new ClockPaint();
		clockPaint.setBounds(0, 0, 110, 110);
		panel_21.add(clockPaint);
		panel_6.add(panel_21);

		JPanel panel_7 = new JPanel();
		panel_7.setBorder(null);
		panel_7.setBackground(SystemColor.window);
		panel_7.setOpaque(false);
		homePagePanel.add(panel_7, BorderLayout.SOUTH);
		panel_7.setPreferredSize(new Dimension(10, 100));
		panel_7.setLayout(new BorderLayout(0, 0));

		JPanel panel_8 = new JPanel();
		panel_8.setPreferredSize(new Dimension(10, 25));
		panel_7.add(panel_8, BorderLayout.SOUTH);
		panel_8.setLayout(new BorderLayout(0, 0));

		homePageBottomLabel.setFont(new Font("新宋体", Font.PLAIN, 12));
		panel_8.add(homePageBottomLabel);

		Component horizontalGlue_7 = Box.createHorizontalGlue();
		horizontalGlue_7.setPreferredSize(new Dimension(16, 0));
		panel_8.add(horizontalGlue_7, BorderLayout.WEST);
		homeBottomFramePullLabel.setVerticalAlignment(SwingConstants.BOTTOM);

		homeBottomFramePullLabel.setPreferredSize(new Dimension(25, 25));
		panel_8.add(homeBottomFramePullLabel, BorderLayout.EAST);

		JPanel panel_9 = new JPanel();
		panel_9.setOpaque(false);
		panel_9.setPreferredSize(new Dimension(10, 75));
		panel_7.add(panel_9, BorderLayout.NORTH);
		panel_9.setLayout(new BorderLayout(0, 0));

		JPanel panel_10 = new JPanel();
		panel_10.setOpaque(false);
		panel_9.add(panel_10, BorderLayout.CENTER);
		panel_10.setLayout(new BorderLayout(0, 0));

		JLabel runningLabel = new JLabel("正在运行 IpsecCapture v0.0.1");
		runningLabel.setVerticalAlignment(SwingConstants.BOTTOM);
		runningLabel.setForeground(new Color(48, 56, 65));
		runningLabel.setHorizontalAlignment(SwingConstants.LEFT);
		runningLabel.setFont(new Font("新宋体", Font.PLAIN, 12));
		panel_10.add(runningLabel, BorderLayout.CENTER);

		Component verticalGlue_6 = Box.createVerticalGlue();
		verticalGlue_6.setPreferredSize(new Dimension(0, 20));
		panel_10.add(verticalGlue_6, BorderLayout.SOUTH);

		glue(panel_9);

		dataCapturePanel = new JPanel();
		dataCapturePanel.setName("dataCapturePanel");
		dataCapturePanel.setOpaque(false);
		contentPanel.add(dataCapturePanel, "dataCapturePanel");
		dataCapturePanel.setLayout(new BorderLayout(0, 0));

		JPanel panel_12 = new JPanel();
		dataCapturePanel.add(panel_12, BorderLayout.CENTER);
		panel_12.setLayout(new GridLayout(1, 0, 0, 0));

		JPanel panel_11 = new JPanel();
		panel_11.setPreferredSize(new Dimension(10, 25));
		dataCapturePanel.add(panel_11, BorderLayout.SOUTH);
		panel_11.setLayout(new BorderLayout(0, 0));

		JPanel panel_13 = new JPanel();
		panel_11.add(panel_13, BorderLayout.WEST);

		Component horizontalGlue_9 = Box.createHorizontalGlue();
		horizontalGlue_9.setPreferredSize(new Dimension(8, 0));
		panel_13.add(horizontalGlue_9);

		dataCaptureBottomLabel.setPreferredSize(new Dimension(15, 15));
		panel_13.add(dataCaptureBottomLabel);

		Component horizontalGlue_10 = Box.createHorizontalGlue();
		horizontalGlue_10.setPreferredSize(new Dimension(8, 0));
		panel_13.add(horizontalGlue_10);

		dataCaptureStartStopLabel.setPreferredSize(new Dimension(15, 15));
		panel_13.add(dataCaptureStartStopLabel);

		JPanel panel_14 = new JPanel();
		panel_11.add(panel_14, BorderLayout.CENTER);
		panel_14.setLayout(new BorderLayout(0, 0));

		JPanel panel_20 = new JPanel();
		panel_14.add(panel_20, BorderLayout.CENTER);
		panel_20.setLayout(new GridLayout(0, 2, 0, 0));

		statusBarDevName = new JLabel("");
		statusBarDevName.setHorizontalAlignment(SwingConstants.LEFT);
		panel_20.add(statusBarDevName);
		statusBarDevName.setFont(new Font("新宋体", Font.PLAIN, 12));

		JPanel panel_18 = new JPanel();
		panel_18.setPreferredSize(new Dimension(160, 25));
		panel_20.add(panel_18, BorderLayout.EAST);
		panel_18.setLayout(new BorderLayout(0, 0));

		toolButtonStatusIcon = new JLabel("");
		toolButtonStatusIcon.setPreferredSize(new Dimension(25, 25));
		panel_18.add(toolButtonStatusIcon, BorderLayout.WEST);

		bottomCaptureStatusLabel = new JLabel("");
		bottomCaptureStatusLabel.setMinimumSize(new Dimension(160, 0));
		bottomCaptureStatusLabel.setHorizontalAlignment(SwingConstants.LEFT);
		bottomCaptureStatusLabel.setHorizontalTextPosition(SwingConstants.LEFT);
		panel_18.add(bottomCaptureStatusLabel, BorderLayout.CENTER);

		JPanel panel_15 = new JPanel();
		panel_15.setPreferredSize(new Dimension(100, 10));
		panel_11.add(panel_15, BorderLayout.EAST);
		panel_15.setLayout(new BorderLayout(0, 0));

		JPanel panel_16 = new JPanel();
		panel_16.setBorder(null);
		panel_16.setPreferredSize(new Dimension(30, 10));
		panel_15.add(panel_16, BorderLayout.EAST);
		panel_16.setLayout(new BorderLayout(0, 0));

		bottomFramePullLabel.setVerticalAlignment(SwingConstants.BOTTOM);
		bottomFramePullLabel.setPreferredSize(new Dimension(15, 15));
		panel_16.add(bottomFramePullLabel, BorderLayout.EAST);

		JSeparator separator_6 = new JSeparator();
		separator_6.setBorder(null);
		panel_16.add(separator_6, BorderLayout.WEST);

		JPanel panel_17 = new JPanel();
		panel_15.add(panel_17, BorderLayout.WEST);
		panel_17.setLayout(new GridLayout(0, 2, 0, 0));

		JLabel displayFormatLabel = new JLabel("格式：");
		displayFormatLabel.setFont(new Font("新宋体", Font.PLAIN, 11));
		panel_17.add(displayFormatLabel, BorderLayout.WEST);

		displayFormatSetLabel = new JLabel("Text"); // displayFormatSetLabel 触发弹窗，以及关闭弹窗策略
		displayFormatSetLabel.setMinimumSize(new Dimension(10, 10));
		displayFormatSetLabel.setPreferredSize(new Dimension(20, 15));
		displayFormatSetLabel.setFont(new Font("新宋体", Font.PLAIN, 12));
		panel_17.add(displayFormatSetLabel, BorderLayout.CENTER);
		panel_17.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				super.mouseClicked(e);
				if (isStyleSetPopup) {
					displayStyleSetPopup.dispose();
					isStyleSetPopup = false;
				}
				if (e.getClickCount() == 1) {
					displayStyleSetPopup = new DisplayStyleSetPopup(displayFormat);
					displayStyleSetPopup.setLocation(e.getXOnScreen(), e.getYOnScreen());
					isStyleSetPopup = true;
					displayStyleSetPopup.setVisible(true);

					displayStyleSetPopup.addWindowListener(new WindowListener() {
						@Override
						public void windowOpened(WindowEvent e) {
						}

						@Override
						public void windowClosing(WindowEvent e) {
						}

						@Override
						public void windowClosed(WindowEvent e) {
							displayFormat = displayStyleSetPopup.formatStatus;
							if (displayFormat == 0) {
								displayFormatSetLabel.setText("Text");
							} else if (displayFormat == 1) {
								displayFormatSetLabel.setText("Xml");
							}
							packetDisplayStyle = displayFormatSetLabel.getText(); // displayFormaSetLabel修改后触发packetDetailArea、packetHexArea的数据格式
							int selectedRow = packetTable.getSelectedRow();
							if (selectedRow != -1) {
								packetDetailArea.setText(
										captureService.getPacketDetail(selectedRow, packetDisplayStyle).toString());
							}
						}

						@Override
						public void windowIconified(WindowEvent e) {
						}

						@Override
						public void windowDeiconified(WindowEvent e) {
						}

						@Override
						public void windowActivated(WindowEvent e) {
						}

						@Override
						public void windowDeactivated(WindowEvent e) {
						}
					});
				}
			}
		});

		JSplitPane splitPane_1 = new JSplitPane();
		splitPane_1.setBorder(null);
		splitPane_1.setDividerSize(4);
		splitPane_1.setResizeWeight(0.8); // setResizeWeight配置上下区域比例， 比例改变是缩放后同步比例
		splitPane_1.setOrientation(JSplitPane.VERTICAL_SPLIT);
		panel_12.add(splitPane_1);

		packetTableScrollPane = new JScrollPane();
		packetTableScrollPane.getVerticalScrollBar().setUI(new MyScrollBarUI());
		Border border = BorderFactory.createLineBorder(new Color(48, 56, 65));
		Border etchedTitledBorder = BorderFactory.createTitledBorder(border, "详细packet数据信息", 1, 0,
				new Font("新宋体", Font.PLAIN, 12), new Color(48, 56, 65));
		packetTableScrollPane.setBorder(etchedTitledBorder);
		splitPane_1.setLeftComponent(packetTableScrollPane);

		packetTable = new JTable() {
			private static final long serialVersionUID = 1L;
			private transient TableTouchScreenHandler handler;

			@Override
			public void updateUI() {
				removeMouseMotionListener(handler);
				removeMouseListener(handler);
				getSelectionModel().removeListSelectionListener(handler);
				super.updateUI();
				handler = new TableTouchScreenHandler(this);
				addMouseMotionListener(handler);
				addMouseListener(handler);
				getSelectionModel().addListSelectionListener(handler);
			}
		};
		packetTable.setFillsViewportHeight(true);
		packetTable.setRowHeight(18);
		packetTable.setPreferredScrollableViewportSize(new Dimension(0, 0));
		packetTableScrollPane.setViewportView(packetTable);

		JSplitPane splitPane = new JSplitPane();
		splitPane.setBorder(null);
		splitPane.setDividerSize(3);
		splitPane.setResizeWeight(0.5);
		splitPane.setOrientation(JSplitPane.VERTICAL_SPLIT);
		splitPane_1.setRightComponent(splitPane);

		JScrollPane packetDetailScrollPane = new JScrollPane();
		packetDetailScrollPane.getVerticalScrollBar().setUI(new MyScrollBarUI());
		packetDetailScrollPane.setBorder(null);
		splitPane.setLeftComponent(packetDetailScrollPane);

		packetDetailArea = new JTextArea();
		packetDetailArea.setEditable(false);
		packetDetailArea.setMinimumSize(new Dimension(5, 10));
		packetDetailArea.setBorder(null);
		packetDetailArea.setFont(new java.awt.Font("Courier New", Font.BOLD, 8));
		packetDetailArea.setBackground(new Color(48, 56, 65));
		packetDetailArea.setForeground(new Color(67, 168, 64));
		packetDetailScrollPane.setViewportView(packetDetailArea);

		JScrollPane packetHexScrollPane = new JScrollPane();
		packetHexScrollPane.getVerticalScrollBar().setUI(new MyScrollBarUI());
		packetHexScrollPane.setBorder(null);
		splitPane.setRightComponent(packetHexScrollPane);

		packetHexArea = new JTextArea();
		packetHexArea.setEditable(false);
		packetHexArea.setBorder(null);
		packetHexArea.setFont(new Font("Courier New", Font.BOLD, 8));
		packetHexArea.setBackground(new Color(48, 56, 65));
		packetHexArea.setForeground(new Color(234, 244, 23));
		packetHexScrollPane.setViewportView(packetHexArea);

		JPopupMenu popupMenu = new JPopupMenu();
		addPopup(packetHexArea, popupMenu);

		saveHexAsTextMenuItem.setFont(new Font("微软雅黑", Font.PLAIN, 10));
		saveHexAsTextMenuItem.setText("保存十六进制文本");
		popupMenu.add(saveHexAsTextMenuItem);

		saveBytesAsTextMenuItem.setFont(new Font("微软雅黑", Font.PLAIN, 10));
		saveBytesAsTextMenuItem.setText("保存字节文本");
		popupMenu.add(saveBytesAsTextMenuItem);

		saveBinAsTextMenuItem.setFont(new Font("微软雅黑", Font.PLAIN, 10));
		saveBinAsTextMenuItem.setText("保存二进制文本");
		popupMenu.add(saveBinAsTextMenuItem);
		Component horizontalGlue = Box.createHorizontalGlue();
		horizontalGlue.setPreferredSize(new Dimension(60, 0));
		panel_5.add(horizontalGlue, BorderLayout.WEST);

		Component horizontalGlue_3 = Box.createHorizontalGlue();
		horizontalGlue_3.setPreferredSize(new Dimension(60, 0));
		panel_5.add(horizontalGlue_3, BorderLayout.EAST);
		new Timer(1000, e -> {
			panel_21.repaint(); // 时钟重绘 lambda
		}).start();

		frame.setJMenuBar(headerMenuBar);
	}

	private void glue(JPanel panel_5) {
	}

	/**
	 * 初始化按钮及监听
	 */
	private void initialButtons() {

		// 清空按钮clearButton监听
		clearButton.addMouseListener(new MouseAdapter() {
			final URL resource = this.getClass().getResource("/resources/icons/clearStatus.gif");
			final ImageIcon icon = new ImageIcon(resource);
			private final Icon clearIcon = new ImageIcon(
					icon.getImage().getScaledInstance(20, 20, Image.SCALE_REPLICATE));
			private Icon preIcon;

			@Override
			public void mousePressed(MouseEvent e) {
				if(clearButton.isEnabled()) {
					preIcon = toolButtonStatusIcon.getIcon();
					toolButtonStatusIcon.setIcon(clearIcon);
				}
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				if(clearButton.isEnabled()) {
					toolButtonStatusIcon.setIcon(preIcon);
					captureService.clearHistory(); // 清空table内容和dumper缓存
					packetHexArea.setFont(new java.awt.Font("Courier New", Font.BOLD, 8));
					packetHexArea.setText(packetHexText);
					packetDetailArea.setFont(new java.awt.Font("Courier New", Font.BOLD, 8));
					packetDetailArea.setText(packetDetailText);
				}
			}
		});

		devicesButton.addActionListener(this); // 设备列表按钮devicesButton监听
		start_stop_button.addActionListener(this); // 启停按钮start_stop_button监听
		saveButton.addActionListener(this); // 保存按钮监听，转储到文件
		uploadButton.addActionListener(this); // 上传按钮监听
		coloredTableButton.addActionListener(this); // 彩色表格按钮监听
		scrollEndButton.addActionListener(this); // 滚动至低端、顶端按钮监听
		zoom_out_button.addActionListener(this); // packet数据表格字体缩小
		zoom_in_button.addActionListener(this); // packet数据表格字体放大
		resetButton.addActionListener(this); // 重置按钮
		exportEspListButton.addActionListener(this);
		moreFilterButton.addActionListener(this);
		moreFilterCancelButton.addActionListener(this);
		moreFilterOKButton.addActionListener(this);
		randomnessButton.addActionListener(this);

		helpItem.addActionListener(this); // 帮助菜单项事件
		exitItem.addActionListener(this); // 退出事件菜单项
		saveItem.addActionListener(this); // 文件保存事件菜单项
		fileUploadItem.addActionListener(this); // 文件上传加载事件菜单项
		clearItem.addActionListener(this); // 清空事件菜单项
		saveHexAsTextMenuItem.addActionListener(this);
		saveBytesAsTextMenuItem.addActionListener(this);
		saveBinAsTextMenuItem.addActionListener(this);
		extractESPDataMenuItem.addActionListener(this);
	}

	/**
	 * 初始化homePage的设备列表表格，并监听事件
	 */
	public void initialDevicesTable() {
		// 构造一个 DefaultTableModel，并通过将 data 和 columnNames 传递到 setDataVector 方法来初始化该表。
		DefaultTableModel devicesTableModel = new DefaultTableModel(getDevicesData(),
				new Object[] { "网络设备", "设备名称", "数据流" }) {
			@Serial
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false; // 表格默认不可编辑
			}
		};
		// 设置设备table数据模型
		devicesTable.setModel(devicesTableModel); // 将此表的数据模型设置为devicesTableModel，并向其注册新数据模型的侦听器通知。

		devicesTableRenderer = new DevicesTableRenderer(); // getTableCellRendererComponent方法配置table的每个column数据，column
															// 0设备、1名称、2曲线图
		devicesTableRenderer.setFont(new Font("新宋体", Font.PLAIN, 12));
		devicesTableRenderer.setOpaque(false);

		devicesTable.setDefaultRenderer(Object.class, devicesTableRenderer); // 默认单元格渲染器
		devicesTable.getTableHeader().setReorderingAllowed(false); // 设置列不可拖拽false
		devicesTable.setRowHeight(18); // table行高度
		devicesTable.getTableHeader().setBorder(new LineBorder(new Color(0, 0, 0)));
//        devicesTable.getTableHeader().setEnabled(false);
		devicesTable.addMouseMotionListener(devicesTableRenderer);
		devicesTable.addMouseListener(devicesTableRenderer);

		// 绘制曲线面板
		setChartPanel();
		devicesTable.setRowSelectionInterval(0, 0); // 表格顶端

		// 事件监听
		devicesTable.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				super.mouseClicked(e);
				if (devicesTable.getSelectedRow() != -1) {
					start_stop_button.setEnabled(true);
					devicesService.setSelectDevIndex(devicesTable.getSelectedRow());
					if (e.getClickCount() == 2) {
						contentPanelLayout.show(contentPanel, dataCapturePanel.getName());
						devicesService.clearPacketCnt();
						// update status bar
						statusBarDevName.setText("Dev: " + devicesService.getSelectDevName());
						// enable button
						enable(saveButton, scrollEndButton, coloredTableButton, resetButton,
								zoom_in_button, zoom_out_button, devicesButton);
					}
				}
			}
		});
	}

	private void enable(MyRoundRectButton saveButton, JButton scrollEndButton,
			JButton coloredTableButton, MyRoundRectButton resetButton, MyRoundRectButton zoom_in_button,
			MyRoundRectButton zoom_out_button, MyRoundRectButton devicesButton) {
		saveButton.setEnabled(true);
		scrollEndButton.setEnabled(true);
		coloredTableButton.setEnabled(true);
		resetButton.setEnabled(true);
		zoom_in_button.setEnabled(true);
		zoom_out_button.setEnabled(true);
		devicesButton.setEnabled(true);
	}

	/**
	 * 初始化数据捕获表格，并监听
	 */
	private void initialPacketCaptureTable() {
		// 设置数据模型
		packetTable.setModel(packetTableModel);
		// 设置颜色悬停效果
		coloredPacketTableRenderer.setColored(isColoredPacketTable);
		coloredPacketTableRenderer.setFont(new Font("Consolas", Font.PLAIN, 12));

		packetTable.setDefaultRenderer(Object.class, coloredPacketTableRenderer);
		packetTable.addMouseMotionListener(coloredPacketTableRenderer);
		packetTable.addMouseListener(coloredPacketTableRenderer);

		// 设置表头对齐方式
		((DefaultTableCellRenderer) packetTable.getTableHeader().getDefaultRenderer())
				.setHorizontalAlignment(JLabel.LEFT);
		packetTable.getTableHeader().setReorderingAllowed(false); // 设置列不可拖拽false
		packetTable.getTableHeader().setFont(new Font("Times New Roman", Font.PLAIN, 12));
		// 设置列样式
		TableColumnModel columnModel = packetTable.getColumnModel();
		columnModel.getColumn(0).setPreferredWidth(50);
		columnModel.getColumn(0).setCellRenderer(coloredPacketTableRenderer);
		columnModel.getColumn(1).setPreferredWidth(200);
		columnModel.getColumn(2).setPreferredWidth(150);
		columnModel.getColumn(3).setPreferredWidth(150);
		columnModel.getColumn(4).setPreferredWidth(100);
		columnModel.getColumn(5).setPreferredWidth(100);
		columnModel.getColumn(5).setCellRenderer(coloredPacketTableRenderer);
		columnModel.getColumn(6).setPreferredWidth(800);

		// 设置表格单元的 MouserListener
		packetTable.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				int selectedRow = packetTable.getSelectedRow();
				if (selectedRow != -1) {
					packetDetailArea.setFont(new java.awt.Font("Courier New", Font.BOLD, 14));
					packetDetailArea
							.setText(captureService.getPacketDetail(selectedRow, packetDisplayStyle).toString());
					packetDetailArea.repaint();

					packetHexArea.setFont(new java.awt.Font("Courier New", Font.BOLD, 14));
					packetHexArea.setText(captureService.getPacketHex().toString());
//					try {
//						// gbk 转 UTF-8
//						packetHexArea.setText(new String(captureService.getPacketHex(selectedRow).getBytes("gbk"),"utf-8"));
//					} catch (UnsupportedEncodingException e1) {
//						e1.printStackTrace();
//					}
//					packetHexArea.repaint();
				}
			}
		});
	}

	/**
	 * 初始化状态栏
	 */
	private void initialStatusBar() {
		// set status
//        packetDisplayStyle = (String) displayStyleComboBox.getSelectedItem();
		// 进入网卡后初始化area显示
		packetHexArea.setFont(new java.awt.Font("Courier New", Font.BOLD, 8));
		packetDetailArea.setFont(new java.awt.Font("Courier New", Font.BOLD, 8));
		packetHexArea.setText(packetHexText);
		packetDetailArea.setText(packetDetailText);
	}

	/**
	 * 通过给定的文件名获得图像
	 */
	Image getImage() {
		URL url1 = getClass().getResource("/resources/logo.png");
		Image image = Toolkit.getDefaultToolkit().getImage(url1);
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
	 * icon设置
	 */
	private Icon resizeIcon(String path, int width, int height) {
		URL resource = this.getClass().getResource(path);
		assert resource != null;
		ImageIcon icon = new ImageIcon(resource);
		if (path.endsWith("gif"))
			return new ImageIcon(icon.getImage().getScaledInstance(width, height, Image.SCALE_REPLICATE));
		else
			return new ImageIcon(icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH));
	}

	/**
	 * 获取网络设备数据
	 */
	private Object[][] getDevicesData() {
		String[][] devicesName = devicesService.getDevicesDescription();
		Object[][] data = new Object[devicesName.length][2];
		for (int i = 0; i < devicesName.length; i++) {
			data[i] = new Object[] { devicesName[i][0], devicesName[i][1] };
		}
		return data;
	}

	/**
	 * 设置devices的plot格式
	 */
	public static void setChartPanel() {
		devicesService.setSeriesLength(180); // setMaximumItemCount() 设置将保留在系列中的最大项目数。
		devicesService.setPlotService(devicesTable);
		List<XYSeries> packetsSeries = devicesService.getPacketsSeries(); // 返回List<XYSeries>类型数据
		devicesTableRenderer.setData(packetsSeries);
	}

	// ActionListener类的侦听器
	public void actionPerformed(ActionEvent e) {
		Object obj = e.getSource();
		if (obj == devicesButton) {
			if (captureService.isCapturing) {
				// 停止抓包
				captureService.stopCapture();
				// 更新UI状态
				start_stop_button.setIcon(startCaptureIcon);
				start_stop_button.setToolTipText("开始");
				dataCaptureStartStopLabel.setIcon(bottomCaptureStartStatus);
			}

			// 返回设备列表事件和按钮
			contentPanelLayout.show(contentPanel, homePagePanel.getName()); // 切换卡片至home
			// 初始化设备表格
			initialDevicesTable();

			// disable button
			clearButton.setEnabled(false);
			saveButton.setEnabled(false);
			saveItem.setEnabled(false);
			scrollEndButton.setEnabled(false);
			scrollEndButton.setIcon(scroll2topIcon);
			coloredTableButton.setEnabled(false);
			resetButton.setEnabled(false);
			zoom_in_button.setEnabled(false);
			zoom_out_button.setEnabled(false);
			devicesButton.setEnabled(false);
			if (devicesTable.getSelectedRow() == -1) {
				start_stop_button.setEnabled(false);
			}
		} else if (obj == resetButton) {
			// 重置按钮
			isColoredPacketTable = true;
			coloredPacketTableRenderer.setColored(true);
			coloredPacketTableRenderer.setFont(new Font("Consolas", Font.PLAIN, 12));
			coloredTableButton.setIcon(coloredTableIcon);
			packetTable.repaint();

		} else if (obj == zoom_in_button) {
			// capture区域文字放大按钮
			Font font = coloredPacketTableRenderer.getFont();
			font = font.deriveFont((float) (font.getSize2D() * 1.10));
			coloredPacketTableRenderer.setFont(font);
			packetTable.repaint();
		} else if (obj == zoom_out_button) {
			// capture区域文字缩小按钮
			Font font = coloredPacketTableRenderer.getFont();
			font = font.deriveFont((float) (font.getSize2D() * .90));
			coloredPacketTableRenderer.setFont(font);
			packetTable.repaint();
		} else if (obj == scrollEndButton) {
			// 滚动至表格两端按钮
			if (isScrolled2Top) {
				packetTable.scrollRectToVisible(packetTable.getCellRect(packetTable.getRowCount() - 1, 0, true)); // 滚动到表格底端
				scrollEndButton.setIcon(scroll2topIcon);
				scrollEndButton.setToolTipText("滚动至顶端");
				isScrolled2Top = false;
			} else {
				packetTable.scrollRectToVisible(packetTable.getCellRect(0, 0, true)); // 滚动到表格底端
				scrollEndButton.setIcon(scroll2endIcon);
				scrollEndButton.setToolTipText("滚动至底部");
				isScrolled2Top = true;
			}
		} else if (obj == coloredTableButton) {
			// 彩色表格按钮
			isColoredPacketTable = !isColoredPacketTable;
			if (isColoredPacketTable) {
				coloredTableButton.setIcon(coloredTableIcon);
				coloredTableButton.setToolTipText("彩色表格");
			} else {
				coloredTableButton.setIcon(monoColorTableIcon);
				coloredTableButton.setToolTipText("单色表格");
			}
			coloredPacketTableRenderer.setColored(isColoredPacketTable);
			packetTable.repaint();
		} else if (obj == uploadButton || obj == fileUploadItem) {
			// 选择文件
			JFileChooser fileChooser = new JFileChooser();
//			fileChooser.setCurrentDirectory(currentDir);
//			fileChooser.setFileFilter(null); // 设置首选项
			fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
			fileChooser.addChoosableFileFilter(new FileNameExtensionFilter("PCAP files (*.PCAP)", "PCAP"));
			fileChooser.addChoosableFileFilter(new FileNameExtensionFilter("CAP files (*.CAP)", "CAP"));
			fileChooser.addChoosableFileFilter(new FileNameExtensionFilter("PCAPNG files (*.PCAPNG)", "PCAPNG"));
			fileChooser.getActionMap().get("viewTypeDetails").actionPerformed(null); // viewTypeDetails 展示列表详细
			if (fileChooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
				// enable button
				clearButton.setEnabled(true);
				saveButton.setEnabled(true);
				start_stop_button.setEnabled(false);
				devicesButton.setEnabled(true);
				scrollEndButton.setEnabled(true);
				coloredTableButton.setEnabled(true);
				resetButton.setEnabled(true);
				zoom_in_button.setEnabled(true);
				zoom_out_button.setEnabled(true);
				
				try {
					// Pcap4j 打开
					String path = fileChooser.getSelectedFile().getAbsolutePath();
					captureService.openedFilePath = path;  // openedFilePath初始化为null，默认缓存文件为dumper(即dumperFilePath)
					captureService.loadFromFile(new String(path.getBytes("UTF-8"),"UTF-8"));
					
					// JNetPcap 打开
//					captureService.loadFromFile(fileChooser.getSelectedFile().getPath());
					
					// switch to content panel
					contentPanelLayout.show(contentPanel, dataCapturePanel.getName()); // 切换卡片至capture
					
					bottomCaptureStatusLabel.setText("从 " + fileChooser.getSelectedFile().getName() + "加载文件！");
				} catch (PcapNativeException | InterruptedException | NotOpenException | UnsupportedEncodingException e1) {
					JOptionPane.showConfirmDialog(this, e1.getMessage(), "警告", JOptionPane.YES_NO_OPTION);
				}
			}
		} else if (obj == saveButton || obj == saveItem) {
			// 保存按钮监听
			captureService.savePacketData(DATA_SAVING);
		} else if (obj == saveHexAsTextMenuItem || obj == saveBytesAsTextMenuItem || obj == saveBinAsTextMenuItem) {
			// 保存按钮监听
			JFileChooser fileChooser = new JFileChooser();
			fileChooser.setCurrentDirectory(currentDir);
			fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
			fileChooser.setFileFilter(new FileNameExtensionFilter("文本文件 (*.txt)", "txt")); // setFileFilter 设置首选项
			if (fileChooser.showSaveDialog(contentPanel) == JFileChooser.APPROVE_OPTION) {
				String ext = ((FileNameExtensionFilter) fileChooser.getFileFilter()).getExtensions()[0];
//                captureService.dumpToFile(fileChooser.getSelectedFile().getAbsolutePath() + "." + ext);	// 转储到文件
				if (obj == saveHexAsTextMenuItem) {
					captureService.saveHexAsText(fileChooser.getSelectedFile().getAbsolutePath() + "." + ext, "hex"); // 转储到文件
				} else if (obj == saveBytesAsTextMenuItem) {
					captureService.saveHexAsText(fileChooser.getSelectedFile().getAbsolutePath() + "." + ext, "bytes"); // 转储到文件
				} else if (obj == saveBinAsTextMenuItem) {
					captureService.saveHexAsText(fileChooser.getSelectedFile().getAbsolutePath() + "." + ext, "bin"); // 转储到文件
				}
			}
		} else if (obj == start_stop_button) {
			int selectFlag = devicesTable.getSelectedRow();
			// 启停按钮监听
			if (selectFlag != -1) {
				if (!captureService.isCapturing) {
					// 状态uiStatusCapturing为false时，开始抓包
					contentPanelLayout.show(contentPanel, dataCapturePanel.getName()); // 切换卡片至capture
					devicesService.clearPacketCnt(); // 停止activePcap（包含设备pcap信息），中断plotService

					// 启用 button
					enable(devicesButton, saveButton, scrollEndButton, coloredTableButton, resetButton,
							zoom_in_button, zoom_out_button);
					clearButton.setEnabled(false);

					// 开始抓包
					captureService.startCapture(devicesService);

					// 更新状态栏
					statusBarDevName.setText("Dev: " + devicesService.getSelectDevName());
					bottomCaptureStatusLabel.setText("数据捕获中···");
					toolButtonStatusIcon.setIcon(capturingIcon);
					dataCaptureStartStopLabel.setIcon(bottomCaptureStartStatus);

					// start capture JNetPcap
//					captureService.startCapture(devicesService.getSelectDev());

				} else {
					// 停止抓包
					captureService.stopCapture();

					// 更新UI状态
					start_stop_button.setIcon(startCaptureIcon);
					start_stop_button.setToolTipText("开始");
					dataCaptureStartStopLabel.setIcon(bottomCaptureStopStatus);
					saveButton.setEnabled(true);
					saveItem.setEnabled(true);
					clearButton.setEnabled(true);

					// 更新状态栏
					bottomCaptureStatusLabel.setText("捕获停止 ");
					toolButtonStatusIcon.setIcon(bottomCapturePauseStatus);
				}
			}
		} else if (obj == exitItem) { // 退出程序
			int j = JOptionPane.showConfirmDialog(this, "真的要退出吗?", "退出", JOptionPane.YES_NO_OPTION);

			if (j == JOptionPane.YES_OPTION) {
				devicesService.clearPacketCnt();
				try {
					captureService.stopCapture(); // 终止抓包线程
				} catch (NullPointerException ignored) {
				}
				System.exit(0);
			}
		} else if (obj == clearItem) { // 清空菜单项监听
			captureService.clearHistory(); // 清空内容
			packetHexArea.setFont(new Font("Courier New", Font.BOLD, 8));
			packetHexArea.setText(packetHexText);
			packetDetailArea.setFont(new Font("Courier New", Font.BOLD, 8));
			packetDetailArea.setText(packetDetailText);
		} else if (obj == exportEspListButton || obj == extractESPDataMenuItem) {
			loadProgress();
		} else if (obj == moreFilterButton) {
			if (!ismoreFilterPanelVisible) {
				moreFilterPanel.setVisible(true);
				ismoreFilterPanelVisible = true;
			} else {
				moreFilterPanel.setVisible(false);
				ismoreFilterPanelVisible = false;
			}
		} else if (obj == moreFilterCancelButton) {
			if (ismoreFilterPanelVisible) {
				moreFilterPanel.setVisible(false);
				ismoreFilterPanelVisible = false;
			}
		} else if (obj == moreFilterOKButton) {
			captureService.setMoreFilterExpression(moreFilterField.getText().equals(null)?"":moreFilterField.getText());
		} else if (obj == randomnessButton) {
			// 选择文件
			JFileChooser fileChooser = new JFileChooser();
			fileChooser.setCurrentDirectory(currentDir);
			fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
			fileChooser.getActionMap().get("viewTypeDetails").actionPerformed(null); // viewTypeDetails 展示列表详细
			if (fileChooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
				String filePath = fileChooser.getSelectedFile().getAbsolutePath();	// 获取文件路径
				String fileDir = fileChooser.getSelectedFile().getParent();	// 获取文件名
				RandomnessDialog randomnessDialog = new RandomnessDialog(frame, filePath, fileDir);
			}
		}
	}

	private static void addPopup(Component component, final JPopupMenu popup) {
		component.addMouseListener(new MouseAdapter() {
			public void mousePressed(MouseEvent e) {
				if (e.isPopupTrigger()) {
					showMenu(e);
				}
			}

			public void mouseReleased(MouseEvent e) {
				if (e.isPopupTrigger()) {
					showMenu(e);
				}
			}

			private void showMenu(MouseEvent e) {
				popup.show(e.getComponent(), e.getX(), e.getY());
			}
		});
	}

	public void loadProgress() {
		String fileDir;
		String fileName;
//		setType(Type.UTILITY);
		/* ------------------Java窗体-------------------- */
		try {
			JFileChooser fileChooser = new JFileChooser();
			fileChooser.setCurrentDirectory(currentDir);
			fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
			fileChooser.addChoosableFileFilter(new FileNameExtensionFilter("CAP files (*.CAP)", "CAP"));
			fileChooser.addChoosableFileFilter(new FileNameExtensionFilter("PCAPNG files (*.PCAPNG)", "PCAPNG")); // win
																													// +
																													// ;
																													// 是表情❤❤❤❤
																													// ㎎㏄₤₨㎡₯⇱◐◉▱∰∰√
			fileChooser.setFileFilter(new FileNameExtensionFilter("PCAP files (*.PCAP)", "PCAP")); // setFileFilter
																									// 设置首选项
			if (fileChooser.showSaveDialog(contentPanel) == JFileChooser.APPROVE_OPTION) {
				fileDir = fileChooser.getSelectedFile().getParent();
				fileName = fileChooser.getSelectedFile().getName();
				contentPanelLayout.show(contentPanel, dataCapturePanel.getName()); // 切换卡片至capture
				enable(devicesButton, saveButton, scrollEndButton, coloredTableButton, resetButton,
						zoom_in_button, zoom_out_button); // 启用 button

				ESPFileLoadProgress espFileLoadProgress = new ESPFileLoadProgress(this); // 开启进度

				FileLoadThread fileLoadThread = new FileLoadThread(fileDir, fileName, espFileLoadProgress); // 开启数据加载
				fileLoadThread.start();
				espFileLoadProgress.setVisible(true); // 显示窗口
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	// 设置输入提示
	private static JLabel setPlaceholder() {
		JLabel mask = new JLabel();
		mask.setText("");
		mask.setForeground(Color.lightGray);
		mask.setFont(new Font("宋体", Font.PLAIN, 12));
		mask.setBounds(0, 20, 80, 19);
		return mask;
	}

	public class FileLoadThread extends Thread {
		String fileDir;
		String fileName;
		ESPFileLoadProgress espFileLoadProgress;

		public FileLoadThread(String fileDir, String fileName, ESPFileLoadProgress espFileLoadProgress) {
			this.fileDir = fileDir;
			this.fileName = fileName;
			this.espFileLoadProgress = espFileLoadProgress;
		}

		public void run() {
			try {
				captureService.saveEspAsDat(fileDir, fileName); // 提取ESP数据存储为.dat
				espFileLoadProgress.fileSplitProgress.setIndeterminate(false);
				espFileLoadProgress.fileSplitProgress.setString("写入完成！");
				Thread.sleep(1000);
			} catch (PcapNativeException | InterruptedException | NotOpenException e) {
				e.printStackTrace();
			} finally {
				espFileLoadProgress.dispose();
			}
		}
	}

	public void setFrameVisible() {
		frame.setVisible(true);
	}
}
