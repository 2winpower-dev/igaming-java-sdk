package com.twowpower.igaming;

import java.lang.reflect.InvocationTargetException;
import java.nio.file.*;
import javax.tools.ToolProvider;
import java.net.URLClassLoader;
import java.net.URL;

/** Compile a single mutation outside the build output and run the named regression. */
public class Controls {
    public static void main(String[] args) throws Exception {
        var dir = Path.of("target","controls");
        Files.createDirectories(dir);
        var compiler = ToolProvider.getSystemJavaCompiler();
        int id=0;
        for (var line:Files.readAllLines(Path.of("scripts","controls.tsv"))) {
            if (args.length>0 && id<Integer.parseInt(args[0])) { id++; continue; }
            var parts=line.split("\\t");
            var folder=Files.createDirectories(dir.resolve("case"+(++id)));
            var file=parts[0]+".java";
            var original=Files.readString(Path.of("src/main/java/com/twowpower/igaming",file));
            var modified=original.replace(parts[1],parts[2]);
            if (modified.equals(original)) throw new AssertionError(parts[1]);
            var source=Files.writeString(folder.resolve(file),modified);
            if (compiler.run(null,null,null,"-proc:none","-encoding","UTF-8","-d",folder.toString(),source.toString())!=0)
                throw new AssertionError(file);
            var urls=new java.util.ArrayList<URL>();
            urls.add(folder.toUri().toURL());
            for (String path:System.getProperty("java.class.path").split(java.io.File.pathSeparator))
                urls.add(Path.of(path).toUri().toURL());
            try (var loader=new URLClassLoader(urls.toArray(URL[]::new),ClassLoader.getPlatformClassLoader())) {
                Class<?> test=loader.loadClass("com.twowpower.igaming."+parts[3]);
                var ctor=test.getDeclaredConstructor();
                ctor.setAccessible(true);
                var instance=ctor.newInstance();
                boolean transport=parts[3].equals("ClientTest");
                if (transport) invoke(instance,"start");
                try {
                    invoke(instance,parts[4]);
                    throw new AssertionError("Survived "+line);
                } catch (InvocationTargetException e) {
                    Throwable cause=e.getCause();
                    while (cause.getCause()!=null && !(cause instanceof AssertionError)) cause=cause.getCause();
                    if (!(cause instanceof AssertionError) && !e.getCause().getClass().getName().contains("SdkException")
                            && !(parts[4].equals("deadline") && cause instanceof java.util.concurrent.TimeoutException)) throw e;
                    System.out.println("Killed "+id+" "+parts[4]+" "+parts[1]);
                } finally {
                    if (transport) invoke(instance,"stop");
                }
            }
        }
    }
    static void invoke(Object test,String method) throws Exception {
        boolean param=method.equals("unsupportedCoding") || method.equals("framing");
        var m=param ? test.getClass().getDeclaredMethod(method,String.class) : test.getClass().getDeclaredMethod(method);
        m.setAccessible(true);
        if (param) m.invoke(test,method.equals("framing")?"2":"gzip"); else m.invoke(test);
    }
}
