package com.gempukku.swccgo.game;

import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.formats.SwccgoFormatLibrary;
import com.gempukku.swccgo.game.state.GameEvent;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CyclicBarrier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Several people open the page of one game at the same moment, as both players do when it starts. */
public class SignupAtOnceTests {
    private static final int PEOPLE = 4, TIMES = 5000;

    @Test
    public void EverybodyWhoOpensThePageAtTheSameMomentHearsOfTheGame() throws Exception {
        //test1: each new page is told what happens from then on; one that is not would wait for ever for its question
        SwccgCardBlueprintLibrary library = VirtualTableScenario._cardLibrary;
        SwccgoFormatLibrary formats = VirtualTableScenario._formatLibrary;
        SwccgGameParticipant[] participants = {participant("Dark Side"), participant("Light Side")};
        SwccgGameMediator mediator = new SwccgGameMediator("signup", formats.getFormat("open"), null, participants, library, 36000, true, false, true, false, 3000, false, false);
        try {
            Set<Integer> channels = ConcurrentHashMap.newKeySet();
            CyclicBarrier together = new CyclicBarrier(PEOPLE);
            Map<Thread, Throwable> failed = new ConcurrentHashMap<>();
            Thread[] people = new Thread[PEOPLE];
            for (int person = 0; person < PEOPLE; person++) {
                int number = person;
                people[person] = new Thread(() -> {
                    for (int time = 0; time < TIMES; time++) {
                        try {
                            String name = "watcher" + number + "x" + time;
                            Player player = new Player(1, name, "3", "", 0, null, "8.8.8.8", "8.8.8.8");
                            if (time % 200 == 0)
                                together.await();
                            mediator.signupUserForGame(player, new Page(channels));
                        } catch (Exception e) {
                            failed.put(Thread.currentThread(), e);
                            together.reset();
                            return;
                        }
                    }
                });
                people[person].start();
            }
            for (Thread person : people)
                person.join();
            assertEquals(Map.of(), failed);
            Set<Object> told = new HashSet<>();
            for (Object listener : mediator.getSwccgGame().getAllGameStateListeners())
                told.add(listener);
            assertEquals(PEOPLE * TIMES, told.size());
            assertEquals("every page has a channel number of its own", PEOPLE * TIMES, channels.size());
        } finally {
            mediator.destroy();
        }
    }

    private static SwccgGameParticipant participant(String name) {
        return new SwccgGameParticipant(name, new SwccgDeck("Deck"));
    }

    private record Page(Set<Integer> channels) implements ParticipantCommunicationVisitor {
        @Override
        public void visitChannelNumber(int channelNumber) {
            channels.add(channelNumber);
        }

        @Override
        public void visitClock(Map<String, Integer> secondsLeft) {
        }

        @Override
        public void visitGameEvent(GameEvent event) {
        }
    }
}
