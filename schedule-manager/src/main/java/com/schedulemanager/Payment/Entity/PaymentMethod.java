package com.schedulemanager.Payment.Entity;

// Métodos aceitos pela API para registrar como o pagamento foi recebido.
public enum PaymentMethod {
    PIX,
    CASH,
    CREDIT_CARD,
    DEBIT_CARD,
    BANK_TRANSFER,
    OTHER
}
