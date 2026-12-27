package lab02;

import lab02.Outcome.*;
import lab02.Payment.*;

public final class Checkout {
    private Checkout() {}

    public static Money fee(Payment payment) {
        return switch (payment) {
            case Card(var total, _, var foreign) when foreign -> total.percent("3.5");
            case Card(var total, _, _)                        -> total.percent("1.5");
            case Wallet(var total, _)                         -> total.percent("2");
            case BankTransfer(var total, _)                   -> total.percent("0");
        };
    }

    public static String message(Outcome outcome) {
        return switch (outcome) {
            case Approved(var id)                       -> "Paid. Your reference is " + id + ".";
            case Declined(var reason, var retry) when retry -> "Not paid: " + reason + ". Try again.";
            case Declined(var reason, _)                -> "Not paid: " + reason + ". Use a different method.";
            case Pending(_, var hours)                  -> "We wait for your bank. This takes up to " + hours + " hours.";
        };
    }
}
