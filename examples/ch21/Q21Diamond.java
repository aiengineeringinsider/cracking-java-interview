// java examples/ch21/Q21Diamond.java
interface Mail { default String send() { return "mail"; } }
interface Sms  { default String send() { return "sms"; } }

static class Both implements Mail, Sms {
    @Override public String send() { return Mail.super.send() + " and " + Sms.super.send(); }
}

void main() { IO.println(new Both().send()); }               // => mail and sms
