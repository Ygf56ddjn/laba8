package ru.example.network;

import java.io.IOException;

public interface TCPConnectionListener {

    /**
     * Вызывается при успешном установлении соединения
     */
    void onConnectionReady(ru.example.network.TCPConnection tcpConnection);

    /**
     * Вызывается при получении строки данных
     */
    void onReceiveString(ru.example.network.TCPConnection tcpConnection, String value);

    /**
     * Вызывается при разрыве соединения
     */
    void onDisconnect(ru.example.network.TCPConnection tcpConnection);

    /**
     * Вызывается при возникновении исключения
     */
    void onException(ru.example.network.TCPConnection tcpConnection, IOException e);
}