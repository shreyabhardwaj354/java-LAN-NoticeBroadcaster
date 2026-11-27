package client;
import common.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.List;
import javax.swing.*;

public class ClientDashboard extends JFrame {
    private final NotificationClient client=new NotificationClient();
    private final HistoryManager history=new HistoryManager("history/client-history.txt");
    private final JTextField host=new JTextField("127.0.0.1",10),port=new JTextField("5000",5),name=new JTextField("Student",8),search=new JTextField(15);
    private final JButton connect=new JButton("Connect"),disconnect=new JButton("Disconnect");
    private final JLabel status=new JLabel("Not connected");
    private final DefaultListModel<String> model=new DefaultListModel<>();
    private final JList<String> notifications=new JList<>(model);

    public ClientDashboard(){
        super("NoticeApp - Client");setSize(700,480);setLocationRelativeTo(null);setDefaultCloseOperation(EXIT_ON_CLOSE);build();
        client.setListener(new NotificationClient.Listener(){
            public void onNotification(String p,String t,String b,String time){
                Notification n=new Notification("Admin",p,t,b,time);history.save(n);
                SwingUtilities.invokeLater(()->{
                    model.addElement(n.toString());
                    JOptionPane.showMessageDialog(ClientDashboard.this,t+"\n\n"+b,p+" notification",
                        p.equals("URGENT")?JOptionPane.WARNING_MESSAGE:JOptionPane.INFORMATION_MESSAGE);
                });
            }
            public void onStatus(String s){SwingUtilities.invokeLater(()->{status.setText(s);connect.setEnabled(!client.isConnected());disconnect.setEnabled(client.isConnected());});}
        });
        showHistory("");
    }
    private void build(){
        setLayout(new BorderLayout(8,8));
        JPanel top=new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Server IP:"));top.add(host);top.add(new JLabel("Port:"));top.add(port);
        top.add(new JLabel("Name:"));top.add(name);top.add(connect);top.add(disconnect);add(top,BorderLayout.NORTH);
        JPanel center=new JPanel(new BorderLayout(4,4));center.add(new JLabel("Notifications and history"),BorderLayout.NORTH);
        center.add(new JScrollPane(notifications),BorderLayout.CENTER);
        JPanel searchPanel=new JPanel(new FlowLayout(FlowLayout.LEFT));searchPanel.add(new JLabel("Search:"));searchPanel.add(search);
        JButton find=new JButton("Search"),all=new JButton("Show All");searchPanel.add(find);searchPanel.add(all);
        center.add(searchPanel,BorderLayout.SOUTH);add(center,BorderLayout.CENTER);
        JPanel bottom=new JPanel(new FlowLayout(FlowLayout.LEFT));bottom.add(status);add(bottom,BorderLayout.SOUTH);
        disconnect.setEnabled(false);
        connect.addActionListener(e->connect());disconnect.addActionListener(e->client.disconnect());
        find.addActionListener(e->showHistory(search.getText().trim()));
        all.addActionListener(e->{search.setText("");showHistory("");});
        addWindowListener(new WindowAdapter(){public void windowClosing(WindowEvent e){client.disconnect();}});
    }
    private void connect(){
        try{
            String h=host.getText().trim(),n=name.getText().trim();int p=Integer.parseInt(port.getText().trim());
            if(h.isEmpty()||n.isEmpty()){error("Enter the server IP and your name.");return;}
            client.connect(h,p,n);connect.setEnabled(false);disconnect.setEnabled(true);
        }catch(NumberFormatException e){error("Enter a valid port.");}
        catch(IOException e){error("Connection failed: "+e.getMessage());}
    }
    private void showHistory(String q){
        model.clear();List<Notification> list=q.isEmpty()?history.readAll():history.search(q);
        for(Notification n:list)model.addElement(n.toString());
    }
    private void error(String s){JOptionPane.showMessageDialog(this,s,"NoticeApp",JOptionPane.ERROR_MESSAGE);}
}
