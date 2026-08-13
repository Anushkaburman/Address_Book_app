import dao.AddressBookDAO;
import view.AddressBookGUI;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AddressBookDAO dao = new AddressBookDAO();
            AddressBookGUI gui = new AddressBookGUI(dao);
            gui.setVisible(true);
        });
    }
}