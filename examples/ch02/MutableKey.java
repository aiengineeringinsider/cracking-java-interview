class Account {
    String owner;
    Account(String owner) { this.owner = owner; }
    @Override public boolean equals(Object o) {
        return o instanceof Account a && a.owner.equals(owner);
    }
    @Override public int hashCode() { return owner.hashCode(); }
}

void main() {
    var account = new Account("Ana");
    var limits = new HashMap<Account, Integer>();
    limits.put(account, 100);
    account.owner = "Ben";                               // The hash changes
    IO.println(limits.get(account));                     // => null
    IO.println(limits.get(new Account("Ana")));          // => null
    IO.println(limits.size());                           // => 1
}
