# Find a Class in the Libraries

1. Write the class path into a file: `mvn -q dependency:build-classpath -Dmdep.outputFile=target/cp`
2. Search for the class: `tr ':' '\n' < target/cp | while read j; do unzip -l "$j" | grep -q '/MockitoBean.class' && echo "$j"; done`
3. Read its methods: `javap -cp "$(cat target/cp)" org.springframework.test.context.bean.override.mockito.MockitoBean`

On Windows, the separator in the class path is `;`.
