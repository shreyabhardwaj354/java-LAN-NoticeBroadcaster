package server;
import java.io.*;
import java.net.*;
import java.util.List;

public class ClientHandler extends Thread {
    private final Socket socket;
    private final NotificationServer server;
    private DataInputStream in;
    private DataOutputStream out;
    private String name="Unknown";
    private volatile boolean active=true;

    public ClientHandler(Socket socket, NotificationServer server){this.socket=socket;this.server=server;}
    public String getClientName(){return name;}

    public void sendNotification(String priority,String title,String message,String time) {
        try { synchronized(this) {
            out.writeUTF("NOTIFY"); out.writeUTF(priority); out.writeUTF(title);
            out.writeUTF(message); out.writeUTF(time); out.flush();
        }} catch(IOException e){close();}
    }

    public void run() {
        try {
            in=new DataInputStream(socket.getInputStream());
            out=new DataOutputStream(socket.getOutputStream());
            if(!in.readUTF().equals("HELLO")) return;
            name=in.readUTF().trim();
            if(name.isEmpty()) name="Client";
            server.addClient(this);
            server.log("Connected: "+name);
            while(active) {
                String command=in.readUTF();
                if(command.equals("BYE")) break;
                if(command.equals("SEND")) {
                    String target=in.readUTF(), priority=in.readUTF(), title=in.readUTF(), body=in.readUTF();
                    server.sendNotification(target,priority,title,body);
                }
            }
        } catch(EOFException ignored) {
        } catch(IOException e){if(active) server.log("Connection error: "+e.getMessage());}
        finally {server.removeClient(this); close();}
    }

    public void disconnect(){close();}
    private void close(){active=false; try{socket.close();}catch(IOException ignored){}}
}
