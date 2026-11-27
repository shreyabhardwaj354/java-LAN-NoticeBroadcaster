package server;
import javax.swing.SwingUtilities;
public class Server {
    public static void main(String[] args){SwingUtilities.invokeLater(()->new AdminDashboard().setVisible(true));}
}
