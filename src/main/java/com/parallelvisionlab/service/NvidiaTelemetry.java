package com.parallelvisionlab.services;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

public class NvidiaTelemetry 
{
    public record Snapshot(String name,double utilization,double usedMiB,double totalMiB,double watts,double temperature) { }
    private NvidiaTelemetry() { }

    package com.parallelvisionlab.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/** Optional NVIDIA driver telemetry; unavailable values are never synthesized. */
public final class NvidiaTelemetry {
    public record Snapshot(String name,double utilization,double usedMiB,double totalMiB,double watts,double temperature) { }
    private NvidiaTelemetry() { }
    public static Optional<Snapshot> sample() 
    {
        Process process=null;
        try 
        {
            process=new ProcessBuilder("nvidia-smi","--id=0","--query-gpu=name,utilization.gpu,memory.used,memory.total,power.draw,temperature.gpu","--format=csv,noheader,nounits")
                    .redirectErrorStream(true).start();
            if(!process.waitFor(2,TimeUnit.SECONDS)||process.exitValue()!=0)return Optional.empty();
            return Optional.of(parse(new String(process.getInputStream().readNBytes(4096),StandardCharsets.UTF_8).trim()));
        }
        
        catch(IOException|IllegalArgumentException exception){return Optional.empty();}
        catch(InterruptedException exception){Thread.currentThread().interrupt();return Optional.empty();}
        finally{if(process!=null&&process.isAlive())process.destroyForcibly();}
    }
    static Snapshot parse(String text) 
    {
        String[] fields=text.split(",",-1);if(fields.length!=6||fields[0].isBlank())throw new IllegalArgumentException("Invalid GPU telemetry");
        
}

