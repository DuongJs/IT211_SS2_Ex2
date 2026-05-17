package org.example.ss2_b2.javaservice;

public class JavaService {

    public String sayHello(String name) {
        if (name == null || name.isEmpty()) {
            return "Hello, world!";
        }
        return "Hello, " + name + "!";
    }

}
