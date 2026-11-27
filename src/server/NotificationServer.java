package server;
import common.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class NotificationServer {
    public interface Listener { void onLog(String s); void onClientsChanged(List<String> names); }
    private final List<ClientHandler> clients=Collections.synchronizedList(new ArrayList<>());
    private final HistoryManager history=new HistoryManager("history/server-history.txt");
    private volatile boolean running=false;
    private ServerSocket serverSocket;
    private Listener listener;
    public void setListener(Listener l){listener=l;}
    public synchronized void start(int port)throws IOException {
        if(running)return;
        serverSocket=new ServerSocket(port); running=true;
        new Thread(()->{
            log("Server started on port "+port);
            while(running) try {new ClientHandler(serverSocket.accept(),this).start();}
            catch(IOException e){if(running)log("Server error: "+e.getMessage());}
        },"NoticeApp-accept").start();
    }
    public synchronized void stop() {
        running=false;
        try{if(serverSocket!=null)serverSocket.close();}catch(IOException ignored){}
        synchronized(clients){for(ClientHandler c:new ArrayList<>(clients)) c.disconnect(); clients.clear();}
        changed(); log("Server stopped");
    }
    public boolean isRunning(){return running;}
    public void addClient(ClientHandler c){clients.add(c);changed();}
    public void removeClient(ClientHandler c){clients.remove(c);changed();if(!c.getClientName().equals("Unknown"))log("Disconnected: "+c.getClientName());}
    public List<String> getClientNames(){
        List<String> names=new ArrayList<>();
        synchronized(clients){for(ClientHandler c:clients)names.add(c.getClientName());}
        return names;
    }
    public void sendNotification(String target,String priority,String title,String body) {
        String time=new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        history.save(new Notification("Admin",priority,title,body,time));
        int count=0;
        synchronized(clients){
            for(ClientHandler c:new ArrayList<>(clients))
                if(target.equals("ALL")||target.equals(c.getClientName())){c.sendNotification(priority,title,body,time);count++;}
        }
        log("Sent '"+title+"' to "+count+" client(s).");
    }
    public void log(String s){if(listener!=null)listener.onLog(s);}
    private void changed(){if(listener!=null)listener.onClientsChanged(getClientNames());}
}
