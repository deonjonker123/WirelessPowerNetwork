package com.misterd.wpn.network;

import java.util.ArrayList;
import java.util.List;

public class NetworkStats {
    public static final int HISTORY = 80;
    public static final int SAMPLE_TICKS = 10;

    private final long[] input = new long[HISTORY];
    private final long[] output = new long[HISTORY];
    private int head;
    private long inputSum;
    private long outputSum;
    private int ticks;

    public void record(long in, long out) {
        inputSum += in;
        outputSum += out;
        if (++ticks >= SAMPLE_TICKS) {
            input[head] = inputSum / ticks;
            output[head] = outputSum / ticks;
            head = (head + 1) % HISTORY;
            inputSum = 0;
            outputSum = 0;
            ticks = 0;
        }
    }

    public List<Long> input() {
        return ordered(input);
    }

    public List<Long> output() {
        return ordered(output);
    }

    private List<Long> ordered(long[] values) {
        List<Long> list = new ArrayList<>(HISTORY);
        for (int i = 0; i < HISTORY; i++) {
            list.add(values[(head + i) % HISTORY]);
        }
        return list;
    }
}