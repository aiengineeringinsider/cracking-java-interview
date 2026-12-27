void main() throws InterruptedException {
    var thread = new Thread(() -> IO.println(Thread.currentThread().getName()), "worker");
    thread.run();                      // => main
    thread.start();                    // => worker
    thread.join();                     // Wait for the end of the thread
    IO.println(thread.getState());     // => TERMINATED
    try { thread.start(); }
    catch (IllegalThreadStateException e) { IO.println("one time only"); }   // => one time only
}
