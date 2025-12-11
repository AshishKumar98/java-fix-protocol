package com.ashishteotia.fix;

import quickfix.*;
import quickfix.field.*;
import quickfix.fix42.ExecutionReport;
import quickfix.fix42.NewOrderSingle;

import java.util.concurrent.atomic.AtomicInteger;

public class AcceptorApp extends MessageCracker implements Application {
    private final AtomicInteger execIdSeq = new AtomicInteger(1000);

    @Override
    public void onCreate(SessionID sessionId) {
        System.out.println("Acceptor onCreate: " + sessionId);
    }

    @Override
    public void onLogon(SessionID sessionId) {
        System.out.println("Acceptor Logged on: " + sessionId);
    }

    @Override
    public void onLogout(SessionID sessionId) {
        System.out.println("Acceptor Logged out: " + sessionId);
    }

    @Override
    public void toAdmin(Message message, SessionID sessionId) { }

    @Override
    public void fromAdmin(Message message, SessionID sessionId) { }

    @Override
    public void toApp(Message message, SessionID sessionId) throws DoNotSend { }

    @Override
    public void fromApp(Message message, SessionID sessionId) throws FieldNotFound, IncorrectDataFormat, IncorrectTagValue, UnsupportedMessageType {
        crack(message, sessionId);
    }

    // When a NewOrderSingle arrives, generate a simple ExecutionReport (full fill)
    public void onMessage(NewOrderSingle nos, SessionID sessionID) throws FieldNotFound {
        String clOrdId = nos.getClOrdID().getValue();
        String symbol = nos.getSymbol().getValue();
        double qty = nos.getOrderQty().getValue();
        char side = nos.getSide().getValue();

        System.out.println("Acceptor received NewOrderSingle: ClOrdID=" + clOrdId + " symbol=" + symbol + " qty=" + qty + " side=" + side);

        // Create ExecutionReport - let's send a full fill for simplicity
        ExecutionReport er = new ExecutionReport(
                new OrderID("ORDER-"+System.currentTimeMillis()),
                new ExecID(String.valueOf(execIdSeq.getAndIncrement())),
                new ExecTransType('0'),
                new ExecType(ExecType.FILL),
                new OrdStatus(OrdStatus.FILLED),
                new Symbol(symbol),
                new Side(side),
                new LeavesQty(0),
                new CumQty(qty),
                new AvgPx(0) // for market order example we set 0 or simulated price
        );


        er.set(new ClOrdID(clOrdId));
        //er.set(new LastQty((int) qty));
        er.set(new LastPx(0));

        try {
            Session.sendToTarget(er, sessionID);
            System.out.println("Acceptor sent ExecutionReport (filled) for ClOrdID=" + clOrdId);
        } catch (SessionNotFound e) {
            e.printStackTrace();
        }
    }
}
