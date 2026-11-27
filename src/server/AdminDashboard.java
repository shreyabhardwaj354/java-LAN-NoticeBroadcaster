package server;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.List;
import javax.swing.*;

public class AdminDashboard extends JFrame {
    private final NotificationServer server=new NotificationServer();
    private final JTextField port=new JTextField("5000",6), title=new JTextField();
    private final JTextArea body=new JTextArea(5,25), logs=new JTextArea();
    private final JComboBox<String> priority=new JComboBox<>(new String[]{"NORMAL","HIGH","URGENT"});
    private final JComboBox<String> target=new JComboBox<>(new String[]{"ALL"});
    private final DefaultListModel<String> model=new DefaultListModel<>();
    private final JList<String> clients=new JList<>(model);
    private final JButton start=new JButton("Start Server"), stop=new JButton("Stop Server");

    public AdminDashboard(){
        super("NoticeApp - Admin"); setSize(820,560); setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE); build();
        server.setListener(new NotificationServer.Listener(){
            public void onLog(String s){SwingUtilities.invokeLater(()->logs.append(s+"\n"));}
            public void onClientsChanged(List<String> names){SwingUtilities.invokeLater(()->updateClients(names));}
        });
    }
    private void build(){
        setLayout(new BorderLayout(8,8));
        JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Port:"));top.add(port);top.add(start);top.add(stop);add(top,BorderLayout.NORTH);
        JPanel left=new JPanel(new BorderLayout(4,4));left.add(new JLabel("Online clients"),BorderLayout.NORTH);
        left.add(new JScrollPane(clients),BorderLayout.CENTER);left.setPreferredSize(new Dimension(180,300));add(left,BorderLayout.WEST);
        JPanel compose=new JPanel(new BorderLayout(5,5));
        JPanel fields=new JPanel(new GridLayout(3,2,5,5));
        fields.add(new JLabel("Send to:"));fields.add(target);fields.add(new JLabel("Priority:"));fields.add(priority);
        fields.add(new JLabel("Title:"));fields.add(title);compose.add(fields,BorderLayout.NORTH);
        body.setLineWrap(true);body.setWrapStyleWord(true);compose.add(new JScrollPane(body),BorderLayout.CENTER);
        JButton send=new JButton("Send Notification");JPanel buttons=new JPanel(new FlowLayout(FlowLayout.RIGHT));buttons.add(send);compose.add(buttons,BorderLayout.SOUTH);
        logs.setEditable(false);JPanel logPanel=new JPanel(new BorderLayout());logPanel.add(new JLabel("Server activity"),BorderLayout.NORTH);
        logPanel.add(new JScrollPane(logs),BorderLayout.CENTER);logPanel.setPreferredSize(new Dimension(250,160));
        JPanel right=new JPanel(new BorderLayout(5,5));right.add(compose,BorderLayout.CENTER);right.add(logPanel,BorderLayout.SOUTH);add(right,BorderLayout.CENTER);
        stop.setEnabled(false);
        start.addActionListener(e->startServer());stop.addActionListener(e->stopServer());send.addActionListener(e->send());
        clients.addListSelectionListener(e->{if(!e.getValueIsAdjusting()&&clients.getSelectedValue()!=null)target.setSelectedItem(clients.getSelectedValue());});
        addWindowListener(new WindowAdapter(){public void windowClosing(WindowEvent e){server.stop();}});
    }
    private void startServer(){
        try{server.start(Integer.parseInt(port.getText().trim()));start.setEnabled(false);stop.setEnabled(true);port.setEnabled(false);}
        catch(NumberFormatException e){error("Enter a valid port.");}
        catch(IOException e){error("Could not start server: "+e.getMessage());}
    }
    private void stopServer(){server.stop();start.setEnabled(true);stop.setEnabled(false);port.setEnabled(true);}
    private void send(){
        if(!server.isRunning()){error("Start the server first.");return;}
        String t=title.getText().trim(),b=body.getText().trim();
        if(t.isEmpty()||b.isEmpty()){error("Enter a title and message.");return;}
        server.sendNotification((String)target.getSelectedItem(),(String)priority.getSelectedItem(),t,b);
        title.setText("");body.setText("");
    }
    private void updateClients(List<String> names){
        model.clear();target.removeAllItems();target.addItem("ALL");
        for(String n:names){model.addElement(n);target.addItem(n);}
    }
    private void error(String s){JOptionPane.showMessageDialog(this,s,"NoticeApp",JOptionPane.ERROR_MESSAGE);}
}
