package ru.sortviz;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
class MainTest {
    static Stream<Arguments> cases(){return Stream.of(
        Arguments.of(new String[]{"--self-test"},0,"SELF-TEST OK: 18 checks"),
        Arguments.of(new String[]{"--help"},0,"--demo"),
        Arguments.of(new String[]{"--demo"},0,"result: [1, 2, 3, 4]"),
        Arguments.of(new String[]{"--demo","MERGE","-2","7","0"},0,"result: [-2, 0, 7]"),
        Arguments.of(new String[]{"--demo","UNKNOWN"},2,"Invalid argument"),
        Arguments.of(new String[]{"--demo","QUICK","x"},2,"Invalid argument")
    );}
    @ParameterizedTest @MethodSource("cases")
    void commandLine(String[] args,int code,String expected){
        ByteArrayOutputStream buf=new ByteArrayOutputStream();
        assertEquals(code,Main.run(args,new PrintStream(buf,true,StandardCharsets.UTF_8)));
        assertTrue(buf.toString(StandardCharsets.UTF_8).contains(expected));
    }
}
