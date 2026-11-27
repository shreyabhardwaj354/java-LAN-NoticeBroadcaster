package client;
import java.io.*;
import java.net.*;

public class NotificationClient {
    public interface Listener {
        void onNotification(String priority,String title,String body,String time);
        void onStatus(String status);
    }
    private Socket socket;
    private DataInputStream in;
    private DataOutputStream out;
    private volatile boolean connected=false;
    private Listener listener;
    public void setListener(Listener l){listener=l;}
    public void connect(String host,int port,String name)throws IOException{
        socket=new Socket(host,port);in=new DataInputStream(socket.getInputStream());out=new DataOutputStream(socket.getOutputStream());
        send("HELLO",name);connected=true;
        if(listener!=null)listener.onStatus("Connected to "+host+":"+port);
        new Thread(this::readLoop,"NoticeApp-reader").start();
    }
    private void readLoop(){
        try{while(connected){
            String type=in.readUTF();
            if(type.equals("NOTIFY")){
                String p=in.readUTF(),t=in.readUTF(),b=in.readUTF(),time=in.readUTF();
                if(listener!=null)listener.onNotification(p,t,b,time);
            }
        }}catch(IOException ignored){}
        finally{connected=false;closeSocket();if(listener!=null)listener.onStatus("Disconnected");}
    }
    private synchronized void send(String... fields)throws IOException{
        for(String s:fields)out.writeUTF(s);out.flush();
    }
    public boolean isConnected(){return connected;}
    public void disconnect(){
        if(!connected)return;
        try{send("BYE");}catch(IOException ignored){}
        connected=false;closeSocket();if(listener!=null)listener.onStatus("Disconnected");
    }
    private void closeSocket(){try{if(socket!=null)socket.close();}catch(IOException ignored){}}
}
