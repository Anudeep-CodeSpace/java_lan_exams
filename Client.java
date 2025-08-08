package client;

import java.net.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;


class GUI extends JFrame {
    JLabel prompt;
    JTextField answer;
    JButton button;
    GUI() {
        super("Java Test");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        prompt = new JLabel();
        prompt.setFont(new Font("Arial", Font.PLAIN, 27));
        prompt.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        prompt.setBounds(200, 100, 800, 30);

        answer = new JTextField();
        answer.setFont(new Font("Arial", Font.ITALIC, 22));
        answer.setBounds(200, 250, 800, 30);

        button = new JButton("Next>");
        button.setBounds(900, 670, 100, 30);
        button.setToolTipText("Click Next to continue");
        
        add(prompt);
        add(answer);
        add(button);
        setVisible(true);
    }
}

public class Client {
    private static String msg;
    public static void main(String[] args) throws Exception {
        Socket server = new Socket("172.30.29.144", 31415);
        BufferedReader readFromServer = new BufferedReader(new InputStreamReader(server.getInputStream()));
        DataOutputStream writeToServer = new DataOutputStream(server.getOutputStream());

        GUI gui = new GUI();
        gui.prompt.setText("Waiting for Server....");
        gui.answer.setVisible(false);
        gui.button.setVisible(false);

        // Background thread to read from server
        new Thread(() -> {
            try {
                while ((msg = readFromServer.readLine()) != null) {
                    msg = msg.trim();

                    if (msg.contains("completed999")) {
                        msg = msg.replace("completed999", "");
                        gui.prompt.setText("Your Score is: " + msg + ". Session completed.");
                        gui.answer.setVisible(false);
                        gui.button.setVisible(false);
                        break;
                    }

                    // Show the prompt and wait for user input
                    SwingUtilities.invokeLater(() -> {
                        gui.prompt.setText(msg);
                        gui.answer.setVisible(true);
                        gui.button.setVisible(true);
                    });
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }).start();

        // Single listener to send reply to server
        gui.button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String reply = gui.answer.getText().trim();
                gui.answer.setText("");
                try {
                    writeToServer.writeBytes(reply + "\n");
                    writeToServer.flush();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        });
    }
}
