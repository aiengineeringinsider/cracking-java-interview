// java @target/lab-14 examples/ch14/Passwords.java
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.*;

void main() {
    // Salt 16 bytes, result 32 bytes, 1 thread, 19 MiB of memory, 2 rounds
    var argon2 = new Argon2PasswordEncoder(16, 32, 1, 19 * 1024, 2);
    var bcrypt = new BCryptPasswordEncoder();
    var passwords = new DelegatingPasswordEncoder("argon2",            // For new passwords
        Map.of("argon2", argon2, "bcrypt", bcrypt));                   // Can check the two

    String ana = passwords.encode("correct horse"), ben = passwords.encode("correct horse");
    IO.println(ana.substring(0, 38));          // => {argon2}$argon2id$v=19$m=19456,t=2,p=1
    IO.println(ana.equals(ben));               // => false
    IO.println(passwords.matches("correct horse", ana));               // => true

    String old = "{bcrypt}" + bcrypt.encode("correct horse");          // From five years ago
    IO.println(passwords.matches("correct horse", old));               // => true
    IO.println(passwords.upgradeEncoding(old));                        // => true
    IO.println(passwords.upgradeEncoding(ana));                        // => false
}
