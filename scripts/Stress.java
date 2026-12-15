package com.twowpower.igaming;

import java.util.concurrent.*;
import java.nio.charset.StandardCharsets;
import java.lang.management.ManagementFactory;

/** Standalone bounded-heap probe, run from the packaged JAR. */
public class Stress {
    public static void main(String[] args) throws Exception {
        int n=Integer.parseInt(args[1]), threads=Integer.parseInt(args[2]);
        StringBuilder payload=new StringBuilder("{\"detail\":\"ok\",\"nested\":{\"value\":");
        if (args[0].equals("array")) payload.append("[").append("0,".repeat(n-1)).append("0]");
        else if (args[0].equals("string")) payload.append('"').append("a".repeat(n)).append('"');
        else {
            payload.append('{');
            for (int i=0;i<n;i++) payload.append('"').append(i).append("\":null,");
            payload.setLength(payload.length()-1);
            payload.append('}');
        }
        byte[] input=payload.append("}}").toString().getBytes(StandardCharsets.UTF_8);
        var pool=Executors.newFixedThreadPool(threads);
        var gate=new CyclicBarrier(threads);
        var tasks=new java.util.ArrayList<Future<String>>();
        for (int i=0;i<threads;i++) tasks.add(pool.submit(()->{
            gate.await();
            try {
                return Contract.decode(input, ErrorResponse.class).detail();
            } catch (SdkException.Response e) { return "rejected"; }
        }));
        pool.shutdown();
        System.out.printf("%s %d elements %d bytes x%d heap=%d ",args[0],n,input.length,threads,Runtime.getRuntime().maxMemory());
        for (var f:tasks) System.out.print(f.get()+" ");
        long sum=ManagementFactory.getMemoryPoolMXBeans().stream()
            .filter(p->p.getType()==java.lang.management.MemoryType.HEAP)
            .mapToLong(p->p.getPeakUsage().getUsed()).sum();
        System.out.println("sumOfPoolPeaks="+sum);
    }
}
