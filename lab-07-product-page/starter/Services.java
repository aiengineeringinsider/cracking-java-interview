package lab07;

/** Three remote services. Each call can be slow, and each call can fail. */
public interface Services {
    String price(String id) throws Exception;
    String stock(String id) throws Exception;
    String reviews(String id) throws Exception;
}
