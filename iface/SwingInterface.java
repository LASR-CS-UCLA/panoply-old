package panoply.iface;

import java.io.*;
import java.util.*;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;


import panoply.client.*;
import panoply.discovery.*;
import panoply.sphere.*;
import panoply.network.*;

public class SwingInterface extends Interface {
    protected BufferedReader in;
    protected PrintStream out;
    protected JFrame mainUI;
    protected JTabbedPane jtabs;
    protected SphereManager sphereMgr = new SphereManager();
    protected JList sphereList;
    protected Thread discoveryThread;

  public SwingInterface() {
      this(System.in, System.out);
      sphereList = new JList(sphereMgr.getLocalSpheres());
      sphereList.setCellRenderer(new SphereListRenderer());
      sphereList.addMouseListener(new MouseAdapter() {
	      public void mousePressed(MouseEvent e) {
		  sphereList.setSelectedIndex(sphereList.locationToIndex(e.getPoint()));
	      }
	      public void mouseClicked(MouseEvent e) {
		  synchronized(sphereMgr) {    
		      if (e.getClickCount() == 2) {
			  int index = sphereList.locationToIndex(e.getPoint());
			  PanoplyClient.dc.join((SphereHandle) sphereMgr.getLocalSpheres().elementAt(index));
		      }
		  }
	      }
	      
	      
	  });
      
  }
    
    
   public SwingInterface(InputStream in, PrintStream out) {
      this.in = new BufferedReader(new InputStreamReader(in));
      this.out = out;
     
      System.out.println("SwingInterface initialized."); 
  }

   private void setupThread(Thread myThread) {
      myThread.setPriority(Thread.MIN_PRIORITY);

      PanoplyClient.dc.addDiscoveryListener(this);
      discoveryThread = new Thread(PanoplyClient.dc);
      discoveryThread.start();
   }

    private void setupMainUI() {
	jtabs = new JTabbedPane(SwingConstants.TOP);
	JPanel jpanel = new JPanel();
	mainUI = new JFrame();
	mainUI.setSize(300,500);
	jpanel.setLayout(new BorderLayout());
	jtabs.setOpaque(true);
	

	JScrollPane scrollPane = new JScrollPane();
	scrollPane.getViewport().setView(sphereList);
	
	createTab("Spheres", scrollPane);
	jpanel.add("Center",jtabs);
	
	mainUI.getContentPane().add(jpanel);
	mainUI.repaint();
	mainUI.setVisible(true);
	
    }

    protected Interface runInterface() {
      setupThread(Thread.currentThread());
      setupMainUI();

      try {
	  while(true) {
	      out.print("Panoply-Client> ");
	      out.flush();
	      while(!in.ready()) {
		  Thread.sleep(1000);
	      }
	      String s = in.readLine();
	      if (s.equals("shutdown") || s.equals("quit") ) System.exit(0);
	      
	      else if (s.equals("locals")) {
		  Vector locals = sphereMgr.getLocalSpheres();
		  for(int i=0;i<locals.size();i++)
		      System.out.println((locals.elementAt(i)).toString());
		      }
	      else if (s.equals("threads")) {
		  
		  Thread[] tarray = new Thread[100];
		  int numThreads = Thread.enumerate(tarray);
		  
		  for (int i=0; i<numThreads; i++) {
		      out.println(">>>>> " + tarray[i].toString());
		  }
	      }

	      else if (s.equals("kill discovery")) {
		  PanoplyClient.dc.close();
	      }

	      else if (s.equals("stop discovery")) {
		  PanoplyClient.dc.stop();
	      }


	      else if (s.equals("start discovery")) {
		
		  //discoveryThread = new Thread(PanoplyClient.dc);
		  //discoveryThread.start();
		  PanoplyClient.dc.go();
	      }
	      
	      else if (s.equals("clear")) {
		  sphereMgr.clearLocalSpheres();
		  sphereList.setListData(sphereMgr.getLocalSpheres());
		  
	      }
	      
	      else if (s.equals("dhprobe")) {
		  Vector locals = sphereMgr.getLocalSpheres();
		  String[] essid = new String[locals.size()];
		  String[] mode = new String[locals.size()];
		  int[] channel = new int[locals.size()];
		  for(int i=0;i<locals.size();i++)
		  {
		  	Network nw = (Network) sphereMgr.getLocalSpheres().elementAt(i);
		  	essid[i] = nw.networkName();
		  	mode[i] = nw.networkMode();
			channel[i] = nw.networkChannel();
		  }
		  //try{

		      //		  NetworkDHCPProbe ndhcp = new NetworkDHCPProbe(QEDClient.getProperty("NetworkDevice1"),essid,mode,channel,locals.size(),1,sphereMgr);
		      //		  ndhcp.start();

		  //		  } catch (Exception ex) {}
	      }
	      else if (s.equals("qdhprobe")) {
		  Vector locals = sphereMgr.getLocalSpheres();
		  String[] essid = new String[locals.size()];
		  String[] mode = new String[locals.size()];
		  int[] channel = new int[locals.size()];
		  for(int i=0;i<locals.size();i++)
		  {
		  	Network nw = (Network) sphereMgr.getLocalSpheres().elementAt(i);
		  	essid[i] = nw.networkName();
		  	mode[i] = nw.networkMode();
			channel[i] = nw.networkChannel();
		  }
		  // try{
		      //		  NetworkDHCPQuickProbe ndhcp = new NetworkDHCPQuickProbe(QEDClient.getProperty("NetworkDevice1"),essid,mode,channel,locals.size(),1,sphereMgr);
		      //		  ndhcp.start();
		  //} catch (Exception ex) {}
	      }
	      
	 } 
	  
      } catch(Exception e){e.printStackTrace();}		
    return this; 
    }

    public void handleDiscoveryEvent(DiscoveryMessage dm)
        {
	    int joinnet = -1;
	    try {
                        Vector allSeenSpheres = dm.get();

			synchronized (sphereList) {
			    sphereMgr.registerLocalSpheres(allSeenSpheres);
			    
			    
			    SwingUtilities.invokeLater(new SetSphereListData(sphereList, sphereMgr));
			    if(PanoplyClient.qc.policy!=null) {
				joinnet = PanoplyClient.qc.policy.discoveryEvent(allSeenSpheres);
				if(joinnet != -1) {
				    System.out.println("Joining network #" + joinnet + ", " + ((SphereHandle) allSeenSpheres.elementAt(joinnet)));
				    PanoplyClient.dc.join((SphereHandle) allSeenSpheres.elementAt(joinnet));
				}


			    }
			    //sphereList.setListData(sphereMgr.getLocalSpheres());

			}
                }
                catch (Exception e) {
                        e.printStackTrace();
                }
        }


public void createTab(String title, Component obj) {
    jtabs.addTab(title, obj);
    jtabs.setBackgroundAt(jtabs.getTabCount()-1, 
      new Color(245,232,219));
    jtabs.setForegroundAt(jtabs.getTabCount()-1, 
      new Color(7,58,141));
    jtabs.setSelectedIndex(jtabs.getTabCount()-1);

  }

}

class SetSphereListData implements Runnable {
    SphereManager sphereMgr;
    JList sphereList;
    public SetSphereListData(JList sl, SphereManager sm) {
	sphereMgr = sm;
	sphereList = sl;
    }

    public void run() {
	Vector foo = (Vector) (sphereMgr.getLocalSpheres().clone());
	sphereList.setListData(foo);
    }

}
