import java.lang.management.*;

void main() {
    var runtime = Runtime.getRuntime();
    IO.println("processors: " + runtime.availableProcessors());
    IO.println("maximum heap: " + runtime.maxMemory() / 1_048_576 + " MB");
    for (var gc : ManagementFactory.getGarbageCollectorMXBeans())
        IO.println("collector: " + gc.getName());
}
