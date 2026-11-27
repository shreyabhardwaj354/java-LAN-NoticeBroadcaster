package common;
import java.io.*;
import java.util.*;
public class HistoryManager {
    private final File file;
    public HistoryManager(String path) {
        // Store history in the current user's application-data folder.
        // This avoids trying to write inside the protected Program Files folder.
        String appData = System.getenv("APPDATA");
        File dataFolder;
        if (appData != null && !appData.trim().isEmpty()) {
            dataFolder = new File(appData, "NoticeApp");
        } else {
            dataFolder = new File(System.getProperty("user.home"), ".noticeapp");
        }
        dataFolder.mkdirs();
        file = new File(dataFolder, new File(path).getName());
    }
    private String clean(String s){return s==null?"":s.replace('\t',' ').replace('\n',' ').replace('\r',' ');}
    public synchronized void save(Notification n) {
        try(PrintWriter out=new PrintWriter(new FileWriter(file,true))) {
            out.println(clean(n.getTime())+"\t"+clean(n.getSender())+"\t"+clean(n.getPriority())+"\t"+clean(n.getTitle())+"\t"+clean(n.getMessage()));
        } catch(IOException e){System.out.println("History error: "+e.getMessage());}
    }
    public synchronized List<Notification> readAll() {
        List<Notification> list=new ArrayList<>();
        if(!file.exists()) return list;
        try(BufferedReader in=new BufferedReader(new FileReader(file))) {
            String line;
            while((line=in.readLine())!=null) {
                String[] p=line.split("\\t",5);
                if(p.length==5) list.add(new Notification(p[1],p[2],p[3],p[4],p[0]));
            }
        } catch(IOException e){System.out.println("History error: "+e.getMessage());}
        Collections.reverse(list); return list;
    }
    public List<Notification> search(String q) {
        List<Notification> found=new ArrayList<>();
        String term=q==null?"":q.toLowerCase();
        for(Notification n:readAll()) if(n.toString().toLowerCase().contains(term)) found.add(n);
        return found;
    }
}
