package com.ciomp.dataCapture.service;

import java.io.BufferedWriter;
import java.io.EOFException;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeoutException;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileFilter;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.filechooser.FileSystemView;
import javax.swing.table.DefaultTableModel;

import org.jnetpcap.Pcap;
import org.jnetpcap.PcapBpfProgram;
import org.pcap4j.core.BpfProgram;
import org.pcap4j.core.NotOpenException;
import org.pcap4j.core.PacketListener;
import org.pcap4j.core.PcapDumper;
import org.pcap4j.core.PcapHandle;
import org.pcap4j.core.PcapNativeException;
import org.pcap4j.core.PcapNetworkInterface.PromiscuousMode;
import org.pcap4j.core.PcapPacket;
import org.pcap4j.core.Pcaps;

import com.ciomp.dataCapture.config.DisplayColors;
import com.ciomp.dataCapture.config.SettingProperty;
import com.ciomp.dataCapture.pcap4jExtractor.ColorProperty;
import com.ciomp.dataCapture.pcap4jExtractor.PacketDataProperty;
import com.ciomp.dataCapture.pcap4jExtractor.PacketHeaderProperty;
import com.ciomp.dataCapture.pcap4jExtractor.PacketInfoProperty;
import com.ciomp.dataCapture.pcap4jExtractor.PacketProperty;
import com.ciomp.dataCapture.ui.MainFrame;
import com.ciomp.dataCapture.ui.SaveWarnDialog;
import com.ciomp.dataCapture.utils.PacketHandle;
import com.ciomp.dataCapture.utils.SaveJob;
import com.ciomp.dataCapture.utils.TypeHandle;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;

public class CaptureServicePcap4j {
	private final DefaultTableModel model;
	private final List<DisplayColors> showList;
	private PcapHandle onlineHandle;
	private PcapDumper dumper;

	private String devName;
	private String dev;
	public String filterExpression = "";
	public String moreFilterExpression = "";
	private String dumperFilePath;	
	public String openedFilePath=null;	// openedFilePath初始化为null，默认缓存文件为dumper(即dumperFilePath)，可利用Objects.requireNonNullElseGet区分是否处于打开文件状态
	private String[] hexData;
	public final int DATA_SAVING = 2;
	private final int CAPTURING = 1;
	public final int FRAME_EXITING = 0;

	private PacketProperty currentPacketProperty;

	private StringBuilder packetDetailStr = new StringBuilder();
	private StringBuilder packetHexStr;

	private ExecutorService executorService;
	private DevicesServicePcap4j devicesService;
	private PacketListener listener;

	private File dumperFile;
	
	public boolean validFilterExpression;
	public boolean isCapturing = false;
	private boolean isStartButtonTriggered = false;

	MainFrame mainFrame;
	
	Semaphore semaphore = new Semaphore(2);
	public DoOfflineCap doOfflineCap;
	public DoOnlineCap doOnlineCap;

	public CaptureServicePcap4j(DefaultTableModel model, MainFrame mainFrame) {
		this.model = model; // 然后调用updateValue 和 PacketProperty call()
		this.mainFrame = mainFrame;
		showList = new ArrayList<>();

		new SettingProperty();
		dumperFilePath = SettingProperty.dumperFilePath;
		dumperFile = new File(dumperFilePath);

		// 清空dumper缓存，对加载的文件不做处理
		try {
			if (dumperFile.exists()) {
				onlineHandle = Pcaps.openOffline(dumperFilePath);
				dumper = onlineHandle.dumpOpen(dumperFilePath);
				dumper.flush();
				dumper.close();
			}
		} catch (NotOpenException | PcapNativeException e) {}
	}

	public void startCapture(DevicesServicePcap4j devicesService) {
		isStartButtonTriggered = true;
		this.devicesService = devicesService;
		if (model.getRowCount() > 0) {
			SaveWarnDialog warn = new SaveWarnDialog(mainFrame.frame, "未保存数据",
					"<html><body>" + "您是否要保存已捕获的数据？" + "<br>" + "若不保存，已经捕获的分组将丢失！" + "<body></html>",
					"保存",
					"继续捕获，不保存");
			warn.setVisible(true);
			switch (warn.capStatus) { 	// 1 保存 2 继续不保存 3 取消 0 初始状态
			case "1":
				this.savePacketData(CAPTURING); // 保存后执行抓包进程
				break;
			case "2":
				doOnlineCap = new DoOnlineCap();
				doOnlineCap.start();
				break;
			case "3":
				break;
			}
			warn.capStatus = "0"; // 恢复初始化状态
		} else {
			doOnlineCap = new DoOnlineCap();
			doOnlineCap.start();
		}
		isStartButtonTriggered = false;
	}

	/**
	 * 将抓包信息转储
	 * @param dumperFilePath 缓存文件路径
	 * @param savePath 保存路径
	 * @param filterExpression 过滤器
	 */
	public void dumpToFile(String savePath) {
		try {
			onlineHandle = Pcaps.openOffline(dumperFilePath);
			new SaveJob(dumperFilePath, savePath, filterExpression);
		} catch (PcapNativeException e) {
			e.printStackTrace();
		}
	}

	public void loadFromFile(String path) throws PcapNativeException, InterruptedException, NotOpenException {
		clearHistory();
		PcapHandle staticPcap = Pcaps.openOffline(path); // 打开离线文件
		// 观察者模式，抓到报文回调gotPacket方法处理报文内容
		listener = new PacketListener() {
			int num = 0; // packet table序号

			@Override
			public void gotPacket(PcapPacket packet) { // handle loop获取到的packet
				PacketProperty packetProperty = PacketHandle.Pipeline(packet);
				PacketInfoProperty packetInfoProperty = packetProperty.getInfo();
				num++;
				packetInfoProperty.setNo(num);
				updateValue(packetProperty);
			}
		};
		staticPcap.loop(-1, listener);
		staticPcap.close();
	}

	/**
	 * 将十六进制信息转储为Text
	 * @param savePath 保存路径
	 * @param flag 存储标识
	 */
	public void saveHexAsText(String savePath, String flag) {

		try {
			File writeName = new File(savePath);
			if (!writeName.exists()) {
				writeName.createNewFile(); // 创建新文件,有同名的文件的话直接覆盖
			}
			FileWriter writer = new FileWriter(writeName);
			BufferedWriter out = new BufferedWriter(writer);

			hexData = this.currentPacketProperty.getData().getHex(); // 获取数据
			switch (flag) {
				case "hex":
					// 存为十六进制
					for (String hexDatum : hexData) {
						out.write(hexDatum + " ");
					}
					break;
				case "bytes":
					// 存为字节
					byte[] bytes = TypeHandle.HexToBytes(hexData);
					for (byte aByte : bytes) {
						out.write(aByte + " ");
					}
					break;
				case "bin":
					// 存为二进制
					String[] binResult = TypeHandle.hexToBin(hexData);
					for (String s : binResult) {
						out.write(s + " ");
					}
					break;
			}

			out.flush(); // 把缓存区内容压入文件
			out.close();
		} catch (NullPointerException | IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * 提取ESP包数据存储为.dat
	 * @param fileDir  文件路径
	 * @param fileName 保存目录
	 */
	public void saveEspAsDat(String fileDir, String fileName)
			throws PcapNativeException, InterruptedException, NotOpenException {
		String fileNameWithoutSuffix = fileName.substring(0, fileName.lastIndexOf("."));
		PcapHandle staticPcap = Pcaps.openOffline(fileDir + "\\" + fileName); // 打开离线ESP包文件
		clearHistory();
		FileOutputStream fos = null;
		OutputStreamWriter osw = null;
		BufferedWriter bw = null;
		try {
			Files.createDirectories(Path.of(fileDir + "\\" + fileNameWithoutSuffix));
			File file = new File(fileDir + "\\" + fileNameWithoutSuffix + "\\" + fileNameWithoutSuffix + ".dat");
			if (!file.createNewFile()) {
				// 若文件已经存在，则无需创建，清空文件内容
				FileWriter fileWriter = new FileWriter(file);
				fileWriter.write("");
				fileWriter.flush();
				fileWriter.close();
			}
			fos = new FileOutputStream(file, true);
			osw = new OutputStreamWriter(fos);
			bw = new BufferedWriter(osw);
		} catch (IOException e1) {
			e1.printStackTrace();
		}
		BufferedWriter finalBw = bw;
		listener = new PacketListener() {
			int num = 0; // packet table序号

			@Override
			public void gotPacket(PcapPacket packet) { // handle loop获取到的packet
				PacketProperty packetProperty = PacketHandle.Pipeline(packet);
				PacketInfoProperty packetInfoProperty = packetProperty.getInfo();

				/*
				 * 每条数据报写入一个文件
				 */
//				if(num<=1000 && num%2!=0) {
//	    			File writeName = new File(fileDir + "\\" + fileNameWithoutSuffix + "\\" + (num/2) + ".dat");
//	    		    if(!writeName.exists()) {
//	    		        try {
//							writeName.createNewFile();
//							FileWriter writer;
//							writer = new FileWriter(writeName);
//							BufferedWriter out = new BufferedWriter(writer);
//							
//							String[] hexData = packetProperty.getData().getHex();
//				    	    for(int i=0;  i<hexData.length; i++) {
//				        	    out.write(hexData[i] + " ");
//				    	    }
//							
//							out.close();
//						} catch (IOException e) {
//							e.printStackTrace();
//						} // 创建新文件,有同名的文件的话直接覆盖
//	    		    }
//				}

				/*
				 * 所有数据报写入一个文件
				 */
				try {
					// 接下一行存储，数据不覆盖
					if (num % 2 != 0 && packetInfoProperty.getProtocol().equalsIgnoreCase("esp")) {
						String[] hexData = packetProperty.getData().getHex();
						// 从第42位后开始，前42位为包头，再截取8位，该8位与前包存在重复
//						for (int i = 50; i < hexData.length; i++) {
//							finalBw.write(hexData[i] + " ");
//						}
//						finalBw.newLine();
						
						for (int i = 50; i < hexData.length; i++) {
							finalBw.write(hexData[i] + " ");
						}
					}
				} catch (IOException e) {
					e.printStackTrace();
				} // 创建新文件,有同名的文件的话直接覆盖

				num++;
				packetInfoProperty.setNo(num);
				updateValue(packetProperty);
			}
		};
		staticPcap.loop(-1, listener);
		staticPcap.close();
		try {
			bw.flush();
			bw.close();
			osw.close();
			fos.close();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	/**
	 * 检验过滤器是否合规
	 * @param filterExpression 表达式
	 */
	public void checkFilter(String filterExpression) {
		PcapBpfProgram filter = new PcapBpfProgram();
		// 利用jnetpcap类库工具检验过滤器是否正确
		validFilterExpression = !(Pcap.compileNoPcap(Pcap.DEFAULT_SNAPLEN, 1, filter, filterExpression, 1, 0)==-1);
	}

	/**
	 * 更新table
	 * @param packetProperty 数据包
	 */
	protected void updateValue(PacketProperty packetProperty) { // packetTable更新数据
		ColorProperty colorProperty;
		if (packetProperty != null) {
			showList.add(packetProperty.displayColors);	// PacketTable赋值，PacketInfoProperty为列表字段
			model.addRow(new Object[] { 
					packetProperty.getInfo().getNo(), 
					packetProperty.getInfo().getTime(),
					packetProperty.getInfo().getSrc(), 
					packetProperty.getInfo().getDst(),
					packetProperty.getInfo().getProtocol(), 
					packetProperty.getInfo().getLength(),
					packetProperty.getInfo().getInfo() });
		}

	}

	/**
	 * 获取单元数据包详情
	 * @param index 数据表行数
	 * @param style xml or text
	 */
	public StringBuilder getPacketDetail(int index, String style) {
		// 获取单元数据报详细信息，如果当前是本地文件，则获取openedFilePath；如果当前处于抓包状态，则获取dumperFilePath
		String path = Objects.requireNonNullElse(openedFilePath, dumperFilePath);
        int num = 0;
    	try {
			PcapHandle readDetailHandle = Pcaps.openOffline(path);
            while (true) {
                try {
                	BpfProgram bpfProgram = readDetailHandle.compileFilter(filterExpression, BpfProgram.BpfCompileMode.OPTIMIZE, (Inet4Address) InetAddress.getByName("255.255.255.255"));
                    PcapPacket packet = readDetailHandle.getNextPacketEx();
                    if (num == index) {
                        // 对符合过滤器的包进行处理
                        PacketProperty packetProperty = PacketHandle.Pipeline(packet);
                		this.currentPacketProperty = packetProperty;
                		initializeHeader(index, style);
                		readDetailHandle.breakLoop();
                		readDetailHandle.close();
                		return packetDetailStr;
                    }
                    num++;
                }
                catch (EOFException e) {
                	try {
                		readDetailHandle.breakLoop();
                		readDetailHandle.close();
					} catch (NotOpenException e1) {
						e1.printStackTrace();
					}
            		return new StringBuilder("");
                }
                catch (TimeoutException | NotOpenException | UnknownHostException ignored) {
            		return new StringBuilder("");
            	}
            }
		}
    	catch (PcapNativeException e) {
    		return new StringBuilder("");
    	}
	}

	public StringBuilder getPacketHex() {
		initializeData();
		return packetHexStr;
	}

	/**
	 * 清空table、dumper
	 */
	public void clearHistory() {
		showList.clear();
		model.setRowCount(0);
		clearDumper();
	}

	public DisplayColors getColors(int row) {
		return showList.get(row);
	}

	/**
	 * 初始化头文件信息
	 * 
	 * @param index 单元行
	 * @param style 显示样式，默认Text 给 packetDetailStr 赋值，用于packetDetail区域显示
	 */
	private void initializeHeader(int index, String style) {
		PacketHeaderProperty property = this.currentPacketProperty.getHeader();
		packetDetailStr.delete(0, packetDetailStr.length());
		packetDetailStr.append("##################" + " Frame ").append(index + 1).append(" ##################\n");
		packetDetailStr.append("Dev name = ").append(devName).append(" \n");
		packetDetailStr.append("Interface id = ").append(dev).append(" \n");
		packetDetailStr.append("TimeStamp = ").append(this.currentPacketProperty.getInfo().getTime()).append(" \n");
		packetDetailStr.append("Frame num = ").append(index + 1).append(" \n");
		packetDetailStr.append("Data length = ").append(this.currentPacketProperty.getInfo().getLength()).append(" \n");

		JsonMapper mapper = new JsonMapper();
		try {
			String js = mapper.writeValueAsString(property);
			JsonNode root = mapper.readTree(js).path("header");
			root.iterator().forEachRemaining(pPacket -> {
				if (style.equals("Text")) {
					packetDetailStr.append("----------").append(pPacket.path("name").toString().replaceAll("\"", ""))
							.append(" Header").append("----------\n");
					pPacket.fieldNames().forEachRemaining(field -> {
						if (!field.equals("name")) {
							packetDetailStr.append(" \t").append(field).append(" = ");
							packetDetailStr.append(pPacket.path(field).toString().replaceAll("\"", "")).append("\n");
						}
					});
				}
			});
			packetDetailStr.append("---------- Panket Info ----------\n");	
			List<String[]> infoList = currentPacketProperty.getInfo().getInfoList();
	        Iterator<String[]> iterator = infoList.iterator();
	        while(iterator.hasNext()){
	            String[] array = iterator.next();
	        	packetDetailStr.append(" \t").append(array[0]).append(" : ");	
	        	packetDetailStr.append(" \t").append(array[1]).append("\n");	
	            System.out.println(array[0]+"----"+array[1]);
	        }
		} catch (JsonProcessingException e) {
			e.printStackTrace();
		}
	}

	private void initializeData() {
		PacketDataProperty property = this.currentPacketProperty.getData();

		char[] txt = property.getTxt();
		String[] hex = property.getHex();
		packetHexStr = new StringBuilder();
		StringBuilder hexStr = new StringBuilder();
		StringBuilder txtStr = new StringBuilder();
		String lineLabel;

		byte lineLimit = 16; // 每行字符数
		byte batchLimit = 8; // 每行没批字符数

		for (int i = 0; i < hex.length; i++) {
			if ((i + 1) % batchLimit == 0) {
				if ((i + 1) % lineLimit == 0) {
					hexStr.append(hex[i]).append(" ");
					txtStr.append(txt[i]);
					lineLabel = TypeHandle.IntToHex(i + 1 - 16);

					packetHexStr.append(lineLabel).append("  ").append(hexStr).append("  ").append(txtStr).append("  ")
							.append("\n");
					hexStr = new StringBuilder();
					txtStr = new StringBuilder();
				} else {
					hexStr.append(hex[i]).append("  ");
					txtStr.append(txt[i]).append("  ");
				}
			} else {
				hexStr.append(hex[i]).append(" ");
				txtStr.append(parseString(String.valueOf(txt[i])));
				if (i == hex.length - 1) {
					lineLabel = TypeHandle.IntToHex(((hex.length + 1) / 16) * 16);
					packetHexStr.append(lineLabel).append("  ").append(formatStr(hexStr.toString(), 49)).append("  ")
							.append(txtStr).append("  ").append("\n");
				}
			}
		}
	}

	//空白字符替换为空格
	public static String parseString(String content) {
		return content.replaceAll("(\f|\r|\\x0B|\r\n|\n|\n\r|\t)", " ");
	}

	//自动补位空格
	public static String formatStr(String str, int length) {
		if (str == null) {
			str = "";
		}
		int strLen = str.getBytes().length;
		if (strLen == length) {
			return str;
		} else if (strLen < length) {
			int temp = length - strLen;
			return str + " ".repeat(Math.max(0, temp));
		} else {
			return str.substring(0, length);
		}
	}

	// 保存数据
	public void savePacketData(int FLAG) {
		// 如果处于加载文件状态，则保存加载文件的内容；如果处于抓取状态，则保存抓包内容
        String path;
		path = Objects.requireNonNullElse(openedFilePath, dumperFilePath);	// openedFilePath初始化为null，默认缓存文件为dumper(即dumperFilePath)，可利用Objects.requireNonNullElseGet区分是否处于打开文件状态
		
		// 文件过滤
		FileFilter fileType = new FileFilter() {
			@Override
			public boolean accept(File f) {
				String fileName = f.getName().toLowerCase();
				if (f.isDirectory())
					return true;
				else
					return (fileName.endsWith(".txt") || fileName.endsWith(".doc") || fileName.endsWith(".ppt"));
			}

			@Override
			public String getDescription() {
				return "file txt (*.txt)";
			}
		};
		
		// 选择文件
		JFileChooser fileChooser = new JFileChooser() {
			private static final long serialVersionUID = 1L;

			@Override
			public void approveSelection() {
				File f = getSelectedFile();
				if (f.exists() && getDialogType() == SAVE_DIALOG) {
					String m = String.format("<html>%s 已经存在。<br>是否进行替换？", f.getAbsolutePath());
					int rv = JOptionPane.showConfirmDialog(this, m, "另存为", JOptionPane.YES_NO_OPTION);
					if (rv != JOptionPane.YES_OPTION) {
						return;
					}
				}
				super.approveSelection();
			}
		};
		fileChooser.setCurrentDirectory(FileSystemView.getFileSystemView().getHomeDirectory()); // current directory);
		fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
		fileChooser.addChoosableFileFilter(fileType);
		fileChooser.addChoosableFileFilter(new FileNameExtensionFilter("CAP files (*.CAP)", "CAP"));
		fileChooser.addChoosableFileFilter(new FileNameExtensionFilter("PCAPNG files (*.PCAPNG)", "PCAPNG")); // win+;是表情❤❤⋙♛❤❤㎎㏄₤₨㎡₯⇱◐◉▱
		fileChooser.setFileFilter(new FileNameExtensionFilter("PCAP files (*.PCAP)", "PCAP")); // setFileFilter 设置首选项
		int option = fileChooser.showSaveDialog(this.mainFrame.contentPanel);
		if (option == JFileChooser.APPROVE_OPTION) {
			if(FLAG == FRAME_EXITING) {
				// 终止抓包
				stopCapture();
				String ext = ((FileNameExtensionFilter) fileChooser.getFileFilter()).getExtensions()[0]; // 文件扩展名
				dumpToFile(fileChooser.getSelectedFile().getAbsolutePath() + "." + ext); // 转储到文件
				clearDumper();	// 清空dumper缓存，对加载的文件不做处理

//				Semaphore semaphore1 = new Semaphore(0);
//				Semaphore semaphore2 = new Semaphore(0);
//				Thread t0 = new Thread(new Runnable() {
//		            @Override
//		            public void run() {
//		            	try {
//							semaphore1.acquire();
//							dumpToFile(fileChooser.getSelectedFile().getAbsolutePath() + "." + ext); // 转储到文件
//							semaphore2.release();
//						} catch (InterruptedException e) {
//							e.printStackTrace();
//						}
//		            }
//		        });
//				Thread t1 = new Thread(new Runnable() {
//		            @Override
//		            public void run() {// 清空dumper缓存，对加载的文件不做处理
//						try {
//							semaphore2.acquire();
//							clearDumper();
//							semaphore1.release();
//						} catch (InterruptedException e) {
//							e.printStackTrace();
//						}
//		            }
//		        });
//				
//				t0.start();
//				t1.start();
				
				// 退出程序
				mainFrame.frame.dispose();
			}
			else {
				String ext = ((FileNameExtensionFilter) fileChooser.getFileFilter()).getExtensions()[0]; // 文件扩展名
				dumpToFile(fileChooser.getSelectedFile().getAbsolutePath() + "." + ext); // 转储到文件
				// 如果触发的是开始按钮，在确定保存后开始执行抓包线程
				if(isStartButtonTriggered) {
					doOnlineCap = new DoOnlineCap();
					doOnlineCap.start();
				}
			}
		}
	}

	public String getFilterExpression() {
		return filterExpression;
	}

	public void setMoreFilterExpression(String moreFilterExpression) {
		this.moreFilterExpression = moreFilterExpression;
		beforeDoOfflineCap();
	}
	
	public void beforeDoOfflineCap() {
		if(!(doOfflineCap==null)) {
			if(!doOfflineCap.isInterrupted()) {
				doOfflineCap.interrupt();
				doOfflineCap = new DoOfflineCap();
				doOfflineCap.start();
			}
		} else {
			doOfflineCap = new DoOfflineCap();
			doOfflineCap.start();
		}
	}
	
	/**
	 * 终止抓包
	 * isCapturing = false
	 * 清空 dumperFile
	 * 关闭 onlineHandle
	 * 设置UI状态
	 * */
	public void stopCapture() {
		if(isCapturing) {
			if(onlineHandle.isOpen()) {
				try {
					onlineHandle.breakLoop();
					onlineHandle.close();
					if(dumper.isOpen()) {
						dumper.flush();
						dumper.close();
					}
				} catch (PcapNativeException | NotOpenException e) {
					e.printStackTrace();
				}
			}
			if (!executorService.isShutdown()) {
				executorService.shutdown();
			}
			doOnlineCap.interrupt();
		}
		isCapturing = false;
	}
	
	public void clearDumper() {
		// 清空dumper缓存，对加载的文件不做处理
		try {
			if (dumperFile.exists()) {
				onlineHandle = Pcaps.openOffline(dumperFilePath);
				dumper = onlineHandle.dumpOpen(dumperFilePath);
				dumper.flush();
				dumper.close();
				onlineHandle.breakLoop();
				onlineHandle.close();
			}
		} catch (NotOpenException | PcapNativeException e) {
			e.printStackTrace();
		}
	}

    public class DoOnlineCap extends Thread {
    	public DoOnlineCap() {
			// 设置UI状态
			mainFrame.start_stop_button.setIcon(mainFrame.stopCapturingIcon);
			mainFrame.start_stop_button.setToolTipText("暂停");
			mainFrame.saveButton.setEnabled(false);
			mainFrame.saveItem.setEnabled(false);
			
			// 清空dumper缓存，对加载的文件不做处理
			clearDumper();
    	}
		
        @Override
        public void run() {
        	isCapturing = true;
        	openedFilePath = null; // 初始化加载的文件路径，恢复默认的 dumperFilePath
    		// 清空列表、缓存  重新开始抓包
    		clearHistory();

    		devName = devicesService.getSelectDevName();
    		dev = devicesService.getSelectDev();
    		int snaplen = 0; // 64 * 1024，snaplen表示从一个包中截取的字节数，0表示包不截断，抓完整的数据包，默认的话 tcpdump 只显示部分数据包，默认68字节
    		int timeout = 50;

    		PcapHandle.Builder ph_builder = new PcapHandle.Builder(devicesService.getSelectDev()).snaplen(snaplen)
    				.promiscuousMode(PromiscuousMode.PROMISCUOUS).timeoutMillis(timeout).bufferSize(1024 * 1024);
    		try {
    			onlineHandle = ph_builder.build();
    			dumper = onlineHandle.dumpOpen(dumperFilePath);
    		} catch (PcapNativeException | NotOpenException e1) {
    			e1.printStackTrace();
    		}
    		// 用于存储到默认缓冲区
    		executorService  = Executors.newCachedThreadPool();
    		executorService.submit(() -> {
    			int num = 0;
    			while (true) {
    				try {
    					BpfProgram bpfProgram = onlineHandle.compileFilter(filterExpression,
    							BpfProgram.BpfCompileMode.OPTIMIZE,
    							(Inet4Address) InetAddress.getByName("255.255.255.255"));
    					PcapPacket packet = onlineHandle.getNextPacketEx();
    					// 数据载入缓存文件
    					dumper.dump(packet);
    					num++;
    					if (bpfProgram.applyFilter(packet)) {
    						// 对符合过滤器的包进行处理
    						PacketProperty packetProperty = PacketHandle.Pipeline(packet); //处理 packet 数据
    						PacketInfoProperty packetInfoProperty = packetProperty.getInfo();
    						packetInfoProperty.setNo(num);
    						updateValue(packetProperty);
    					}
    				} catch (PcapNativeException | UnknownHostException | TimeoutException | EOFException ignored) { // EOF: END OF FILE的缩写，表示流的末尾
    				} catch (NotOpenException e) {
    					break;
    				}
    			}
    		});

    		/*
    		 * 利用new Thread() 和 linstener实时监听抓包 checkFilter(); int snaplen = 0; // 64 *
    		 * 1024，snaplen表示从一个包中截取的字节数，0表示包不截断，抓完整的数据包，默认的话 tcpdump 只显示部分数据包，默认68字节 int
    		 * timeout = 50; PcapHandle.Builder phb = new PcapHandle.Builder(devName)
    		 * .snaplen(snaplen) .promiscuousMode(PromiscuousMode.PROMISCUOUS)
    		 * .timeoutMillis(timeout) .bufferSize(1 * 1024 * 1024); handle = phb.build();
    		 * System.out.println(MainFrame.captureFilterField.getText());
    		 * handle.setFilter(MainFrame.captureFilterField.getText(),
    		 * BpfCompileMode.OPTIMIZE);//MainFrame.captureFilterField.getText() 过滤条件 //
    		 * 开启循环抓包线程 Thread thread = new Thread(() -> { try { handle.loop(-1, listener);
    		 * } catch (PcapNativeException | InterruptedException | NotOpenException e) {
    		 * // 抛出中断异常，不做处理 } }); thread.start();
    		 */

    		/*
    		 * 利用ExecutorService 和 listener实时监听抓包 ExecutorService executorService =
    		 * Executors.newCachedThreadPool(); int snaplen = 0; // 64 *
    		 * 1024，snaplen表示从一个包中截取的字节数，0表示包不截断，抓完整的数据包，默认的话 tcpdump 只显示部分数据包，默认68字节 int
    		 * timeout = 500; PcapHandle.Builder phbuilder = new PcapHandle.Builder(devName)
    		 * .snaplen(snaplen) .promiscuousMode(PromiscuousMode.PROMISCUOUS)
    		 * .timeoutMillis(timeout) .bufferSize(1 * 1024 * 1024); handle =
    		 * phbuilder.build(); // handle.compileFilter(devName, null, null); // 检测过滤器
    		 * executorService.submit(() -> { try { String filter = "";// 过滤条件
    		 * handle.setFilter(filter, BpfCompileMode.OPTIMIZE); handle.loop(-1, listener);
    		 * } catch (PcapNativeException | InterruptedException | NotOpenException e) {
    		 * // 抛出中断异常，不做处理 } });
    		 */
        }
    }

    public class DoOfflineCap extends Thread {
        String path;
    	public DoOfflineCap() {
    		path = Objects.requireNonNullElse(openedFilePath, dumperFilePath);
    	}
        @Override
        public void run() {
    		// 清空列表
        	showList.clear();
        	model.setRowCount(0);
    		// 筛选dumper
            int num = 0;
        	try {
				PcapHandle offlineHandle = Pcaps.openOffline(path);
				if(moreFilterExpression.equals("")) {
		            while (true) {
		                try {
		                	BpfProgram bpfProgram = offlineHandle.compileFilter(filterExpression, BpfProgram.BpfCompileMode.OPTIMIZE, (Inet4Address) InetAddress.getByName("255.255.255.255"));
		                    PcapPacket packet = offlineHandle.getNextPacketEx();
		                    num++;
		                    if (bpfProgram.applyFilter(packet)) {
		                        // 对符合过滤器的包进行处理
		                        PacketProperty packetProperty = PacketHandle.Pipeline(packet);
		                        PacketInfoProperty packetInfoProperty = packetProperty.getInfo();
		                        packetInfoProperty.setNo(num);
		                        updateValue(packetProperty);
		                    }
		                }
		                catch (EOFException e) {
		                	try {
								offlineHandle.breakLoop();
								offlineHandle.close();
							} catch (NotOpenException e1) {
								e1.printStackTrace();
							}
		                    break;
		                }
		                catch (TimeoutException | NotOpenException | UnknownHostException ignored) {}
		            }
				}
				else
					while (true) {
		                try {
		                    PcapPacket packet = offlineHandle.getNextPacketEx();
		                    num++;
	                        // 对符合过滤器的包进行处理
	                        PacketProperty packetProperty = PacketHandle.Pipeline(packet);
	                        PacketInfoProperty packetInfoProperty = packetProperty.getInfo();
	                        packetInfoProperty.setNo(num);
	                        if(packetInfoProperty.getProtocol().equalsIgnoreCase(moreFilterExpression)) {	// equalsIgnoreCase对比忽略大小写
		                        updateValue(packetProperty);
	                        }
		                }
		                catch (EOFException e) {
		                	try {
								offlineHandle.breakLoop();
								offlineHandle.close();
							} catch (NotOpenException e1) {
								e1.printStackTrace();
							}
		                    break;
		                }
		                catch (TimeoutException | NotOpenException ignored) {}
		            }
			}
        	catch (PcapNativeException e) {}
        }
    }
}
