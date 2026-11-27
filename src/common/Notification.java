package common;
public class Notification {
    private final String sender, priority, title, message, time;
    public Notification(String sender, String priority, String title, String message, String time) {
        this.sender=sender; this.priority=priority; this.title=title; this.message=message; this.time=time;
    }
    public String getSender(){return sender;}
    public String getPriority(){return priority;}
    public String getTitle(){return title;}
    public String getMessage(){return message;}
    public String getTime(){return time;}
    public String toString(){return "["+time+"] ["+priority+"] "+title+" - "+message;}
}
