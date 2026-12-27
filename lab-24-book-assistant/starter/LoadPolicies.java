package lab24;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

/** Reads the files in the folder policies. The first line of a file is its audience. */
@Component
class LoadPolicies implements CommandLineRunner {
    private final Policies policies;
    private final ResourcePatternResolver files;

    LoadPolicies(Policies policies, ResourcePatternResolver files) {
        this.policies = policies;
        this.files = files;
    }

    @Override public void run(String... args) throws IOException {
        for (var file : files.getResources("classpath:policies/*.md")) {
            var parts = file.getContentAsString(StandardCharsets.UTF_8).split("\n", 2);
            var name = file.getFilename().replace(".md", "");
            policies.save(new Policies.Policy(name, parts[0].strip(), parts[1].strip()));
        }
    }
}
