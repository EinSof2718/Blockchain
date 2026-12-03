import javax.swing.*;
import java.util.ArrayList;

public class Main
{
    public static void main(String[] args)
    {
        SwingUtilities.invokeLater(()->new BlockchainGUI().setVisible(true));
    }
}
