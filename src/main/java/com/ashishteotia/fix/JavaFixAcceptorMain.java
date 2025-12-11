package com.ashishteotia.fix;

import quickfix.*;

import java.io.FileInputStream;

public class JavaFixAcceptorMain {
    public static void main(String[] args) throws Exception {
        SessionSettings settings = new SessionSettings(new FileInputStream("cfg/acceptor.cfg"));
        AcceptorApp app = new AcceptorApp();
        MessageStoreFactory storeFactory = new FileStoreFactory(settings);
        LogFactory logFactory = new FileLogFactory(settings);
        MessageFactory messageFactory = new DefaultMessageFactory();
        Acceptor acceptor = new SocketAcceptor(app, storeFactory, settings, logFactory, messageFactory);
        acceptor.start();

        System.out.println("Acceptor started. Listening for connections...");
        // keep server running
        Thread.sleep(60000); // run 60s for demo - adjust/remove in real code
        acceptor.stop();
        System.out.println("Acceptor stopped.");
    }
}
