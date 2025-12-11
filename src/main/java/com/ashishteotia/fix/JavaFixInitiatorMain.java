package com.ashishteotia.fix;

import quickfix.*;
import java.io.FileInputStream;

public class JavaFixInitiatorMain {
    public static void main(String[] args) throws Exception {
        SessionSettings settings = new SessionSettings(new FileInputStream("cfg/initiator.cfg"));
        InitiatorApp app = new InitiatorApp();
        MessageStoreFactory storeFactory = new FileStoreFactory(settings);
        LogFactory logFactory = new FileLogFactory(settings);
        MessageFactory messageFactory = new DefaultMessageFactory();
        Initiator initiator = new SocketInitiator(app, storeFactory, settings, logFactory, messageFactory);
        initiator.start();

        // wait for logon
        SessionID sessionId = initiator.getSessions().get(0);
        while (!app.isLoggedOn()) {
            System.out.println("Waiting for logon...");
            Thread.sleep(500);
        }

        // send a test market order
        app.sendMarketBuy("MSFT", 10, sessionId);

        // keep running for a bit to receive responses
        Thread.sleep(5000);
        initiator.stop();
        System.out.println("Initiator stopped.");
    }
}
