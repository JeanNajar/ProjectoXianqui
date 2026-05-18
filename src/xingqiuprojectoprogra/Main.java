

package xingqiuprojectoprogra;

import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Xiangqi().setVisible(true));
    }
}