package com.gempukku.swccgo.ai;

import com.gempukku.swccgo.communication.GameStateListener;
import com.gempukku.swccgo.game.state.GameCommunicationChannel;

import java.lang.management.ManagementFactory;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.function.LongConsumer;

/** Time that this thread really worked: what else the computer does does not count. In nanoseconds. */
final class ProcessorTime {
    private ProcessorTime() {
    }

    static long now() {
        return ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime();
    }

    /** The replay as a listener that tells how long it took over each question: that is when card infos are worked out. */
    static GameStateListener ofQuestions(GameCommunicationChannel replay, LongConsumer nanos) {
        return (GameStateListener) Proxy.newProxyInstance(ProcessorTime.class.getClassLoader(), new Class<?>[]{GameStateListener.class},
                (proxy, method, arguments) -> {
                    if (method.getName().equals("equals"))
                        return proxy == arguments[0];
                    long start = now();
                    try {
                        return method.invoke(replay, arguments);
                    } catch (InvocationTargetException exp) {
                        throw exp.getCause();
                    } finally {
                        if (method.getName().equals("decisionRequired"))
                            nanos.accept(now() - start);
                    }
                });
    }
}
