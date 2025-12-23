/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package pacote;

import java.awt.Toolkit;

/**
 *
 * @author Aluno
 */
public class Run {

    public static void main(String[] args) {
        FRMLogin login = new FRMLogin();
        Toolkit tool = Toolkit.getDefaultToolkit();
        login.setBounds(((tool.getScreenSize().width/2) - (login.getWidth()/2)), 
                ((tool.getScreenSize().height/2) - (login.getHeight()/2)), login.getWidth(), login.getHeight());
        login.setVisible(true);
    }
}
