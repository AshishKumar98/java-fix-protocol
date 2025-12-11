package com.ashishteotia.fix;

import quickfix.*;
import quickfix.field.*;
import quickfix.fix42.NewOrderSingle;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.UUID;

public class InitiatorApp extends MessageCracker implements Application {
    private final AtomicBoolean loggedOn = new AtomicBoolean(false);

    public boolean isLoggedOn() {
        return loggedOn.get();
    }

    @Override
    public void onCreate(SessionID sessionId) {
        System.out.println("Initiator onCreate: " + sessionId);
    }

    @Override
    public void onLogon(SessionID sessionId) {
        System.out.println("Initiator Logged on: " + sessionId);
        loggedOn.set(true);
    }

    @Override
    public void onLogout(SessionID sessionId) {
        System.out.println("Initiator Logged out: " + sessionId);
        loggedOn.set(false);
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

    // Handle ExecutionReport (fix42 ExecutionReport uses MsgType=8)
    public void onMessage(quickfix.fix42.ExecutionReport report, SessionID sessionID) throws FieldNotFound {
        String execType = report.getExecType().getValue() + "";
        String ordStatus = report.getOrdStatus().getValue() + "";
        System.out.println("Initiator received ExecutionReport: ExecType=" + execType + " OrdStatus=" + ordStatus);
        if (report.isSetField(11)) System.out.println("ClOrdID=" + report.getClOrdID().getValue());
        if (report.isSetField(14)) System.out.println("CumQty=" + report.getCumQty().getValue());
        if (report.isSetField(151)) System.out.println("LeavesQty=" + report.getLeavesQty().getValue());
    }

    // helper to send a market order
    public void sendMarketBuy(String symbol, int qty, SessionID sessionId) {
        NewOrderSingle nos = new NewOrderSingle(
                new ClOrdID(UUID.randomUUID().toString()),
                new HandlInst('1'),
                new Symbol(symbol),
                new Side(Side.BUY),
                new TransactTime(),
                new OrdType(OrdType.MARKET)
        );
        nos.set(new OrderQty(qty));
        try {
            Session.sendToTarget(nos, sessionId);
            System.out.println("Sent NewOrderSingle: " + symbol + " qty=" + qty);
        } catch (SessionNotFound e) {
            e.printStackTrace();
        }
    }
}
