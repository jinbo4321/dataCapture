> 1.在 Maven 的主目录下，执行mvn dependency:copy-dependencies命令，即可将pom.xml中配置的依赖jar包下载到当前目录的taget文件夹中。  
> 2.${project.basedir}/lib/dependencyOffline/jpcap.ja   时 pom.xml 提示 'dependencies.dependency.systemPath' for。。。  
			该报错可忽略，在Eclipse Window->Preferences->XML(Wild Web Developer)->Validation&Resolution中取消勾选enable validation  
> 3. 项目目录下  mvn idea:module  解决idea缺失iml文件的问题

> ![img.png](TCP_handle.png)  

> ![img.png](TCP_packet.png)  

> ![img.png](Packet_Details_Pane.png)  

> 获取ESP数据功能模块，加载短的PCAP文件后报错卡死？