package com.gempukku.swccgo.game.save;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * A lambda has no class name, so a snapshot cannot hold one ({@link GameSaveCodec}): a game with a card whose Condition or
 * Evaluator is a lambda can no longer be saved by snapshot while that card is on table. An anonymous class can be saved.
 */
public class NoLambdaInGameStateTests {
    private static final Set<String> KEPT_IN_THE_GAME = Set.of(
            "Lcom/gempukku/swccgo/logic/conditions/Condition;", "Lcom/gempukku/swccgo/logic/evaluators/Evaluator;");

    @Test
    public void NoConditionOrEvaluatorOfACardIsALambda() throws Exception {
        Map<String, byte[]> classes = KryoClassListGenerator.gempClassFiles();
        assertTrue("classes of the game are looked at: " + classes.size(), classes.size() > 10000);
        TreeSet<String> lambdas = new TreeSet<>();
        for (Map.Entry<String, byte[]> file : classes.entrySet())
            if (!file.getKey().matches(".*Tests?(\\$.*)?") && makesLambdaToKeep(file.getValue()))
                lambdas.add(file.getKey());
        assertEquals("use an anonymous class: a lambda cannot be saved", new TreeSet<>(), lambdas);
    }

    /** Reads the constant pool: a lambda is an InvokeDynamic whose descriptor returns the interface. */
    private static boolean makesLambdaToKeep(byte[] classFile) throws IOException {
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(classFile));
        in.skipBytes(8);
        int size = in.readUnsignedShort();
        String[] texts = new String[size];
        int[] descriptors = new int[size], calls = new int[size];
        for (int i = 1; i < size; i++) {
            int tag = in.readUnsignedByte();
            switch (tag) {
                case 1 -> texts[i] = in.readUTF();
                case 3, 4, 9, 10, 11, 17 -> in.skipBytes(4);
                case 5, 6 -> {
                    in.skipBytes(8);
                    i++;
                }
                case 7, 8, 16, 19, 20 -> in.skipBytes(2);
                case 12 -> {
                    in.skipBytes(2);
                    descriptors[i] = in.readUnsignedShort();
                }
                case 15 -> in.skipBytes(3);
                case 18 -> {
                    in.skipBytes(2);
                    calls[i] = in.readUnsignedShort();
                }
                default -> throw new IOException("constant " + tag);
            }
        }
        for (int call : calls)
            if (call != 0) {
                String descriptor = texts[descriptors[call]];
                if (KEPT_IN_THE_GAME.contains(descriptor.substring(descriptor.indexOf(')') + 1)))
                    return true;
            }
        return false;
    }
}
