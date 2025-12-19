package ru.example.chat.client;

import ru.example.network.TCPConnection;


import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;

public class ClientWindow extends JFrame implements ActionListener, ru.example.network.TCPConnectionListener, WindowListener {

    private static final String IP_ADDR = "localhost";
    private static final int PORT = 8189;
    private static final int WIDTH = 600;
    private static final int HEIGHT = 400;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ClientWindow::new);
    }

    private final JTextArea log = new JTextArea();
    private final JTextField fieldNickname = new JTextField("Гость");
    private final JTextField fieldInput = new JTextField();
    private final JLabel statusLabel = new JLabel(" Disconnected");
    private final JButton connectButton = new JButton("Connect");
    private final JButton disconnectButton = new JButton("Disconnect");

    private TCPConnection connection;
    private boolean isConnected = false;

    private ClientWindow() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(WIDTH, HEIGHT);
        setLocationRelativeTo(null);
        setTitle("Chat Client");
        addWindowListener(this);

        // Status panel
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusLabel.setIcon(new ImageIcon(getRedDotIcon()));
        statusPanel.add(statusLabel, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        connectButton.addActionListener(e -> connect());
        disconnectButton.addActionListener(e -> disconnect());
        disconnectButton.setEnabled(false);
        buttonPanel.add(connectButton);
        buttonPanel.add(disconnectButton);
        statusPanel.add(buttonPanel, BorderLayout.EAST);

        // Main layout
        setLayout(new BorderLayout());

        // Top panel with nickname and status
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(new JLabel("Nickname: "), BorderLayout.WEST);
        topPanel.add(fieldNickname, BorderLayout.CENTER);
        topPanel.add(statusPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // Log area
        log.setEditable(false);
        log.setLineWrap(true);
        log.setWrapStyleWord(true);
        log.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(log);
        add(scrollPane, BorderLayout.CENTER);

        // Input panel
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.add(new JLabel("Message: "), BorderLayout.WEST);
        fieldInput.addActionListener(this);
        inputPanel.add(fieldInput, BorderLayout.CENTER);
        add(inputPanel, BorderLayout.SOUTH);

        // Menu
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> windowClosing(null));
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);

        setVisible(true);

        // Auto-connect on start
        SwingUtilities.invokeLater(() -> connect());
    }

    private void connect() {
        if (isConnected) return;

        try {
            connection = new TCPConnection(this, IP_ADDR, PORT);
            fieldNickname.setEditable(false);
            connectButton.setEnabled(false);
            disconnectButton.setEnabled(true);
            statusLabel.setText(" Connected to " + IP_ADDR + ":" + PORT);
            statusLabel.setIcon(new ImageIcon(getGreenDotIcon()));
            isConnected = true;
            fieldInput.requestFocus();
        } catch (IOException e) {
            printMessage("Connection failed: " + e.getMessage());
            statusLabel.setText(" Connection failed");
            statusLabel.setIcon(new ImageIcon(getRedDotIcon()));
        }
    }

    private void disconnect() {
        if (connection != null) {
            connection.disconnect();
            connection = null;
        }
        fieldNickname.setEditable(true);
        connectButton.setEnabled(true);
        disconnectButton.setEnabled(false);
        statusLabel.setText(" Disconnected");
        statusLabel.setIcon(new ImageIcon(getRedDotIcon()));
        isConnected = false;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        String msg = fieldInput.getText().trim();
        if (msg.isEmpty() || connection == null) return;

        String nickname = fieldNickname.getText().trim();
        if (nickname.isEmpty()) nickname = "Гость";

        connection.sendString(nickname + ": " + msg);
        fieldInput.setText("");
        fieldInput.requestFocus();
    }

    @Override
    public void onConnectionReady(TCPConnection tcpConnection) {
        printMessage("Connected to server successfully!");
    }

    @Override
    public void onReceiveString(TCPConnection tcpConnection, String value) {
        printMessage(value);
    }

    @Override
    public void onDisconnect(TCPConnection tcpConnection) {
        printMessage("Disconnected from server");
        SwingUtilities.invokeLater(() -> {
            connectButton.setEnabled(true);
            disconnectButton.setEnabled(false);
            statusLabel.setText(" Disconnected");
            statusLabel.setIcon(new ImageIcon(getRedDotIcon()));
            isConnected = false;
        });
    }

    @Override
    public void onException(TCPConnection tcpConnection, IOException e) {
        printMessage("Connection error: " + e.getMessage());
    }

    private synchronized void printMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            log.append(message + "\n");
            log.setCaretPosition(log.getDocument().getLength());
        });
    }

    private byte[] getRedDotIcon() {
        return createDotIcon(255, 0, 0);
    }

    private byte[] getGreenDotIcon() {
        return createDotIcon(0, 255, 0);
    }

    private byte[] createDotIcon(int r, int g, int b) {
        int size = 12;
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
                size, size, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g2d = image.createGraphics();
        g2d.setColor(new java.awt.Color(r, g, b));
        g2d.fillOval(0, 0, size, size);
        g2d.dispose();

        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        try {
            javax.imageio.ImageIO.write(image, "png", baos);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return baos.toByteArray();
    }

    // WindowListener methods
    @Override
    public void windowClosing(WindowEvent e) {
        if (connection != null) {
            connection.disconnect();
        }
        dispose();
        System.exit(0);
    }

    @Override public void windowOpened(WindowEvent e) {}
    @Override public void windowClosed(WindowEvent e) {}
    @Override public void windowIconified(WindowEvent e) {}
    @Override public void windowDeiconified(WindowEvent e) {}
    @Override public void windowActivated(WindowEvent e) {}
    @Override public void windowDeactivated(WindowEvent e) {}
}