package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.ai.HeadlessReplayWriter;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.SeatPlan;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A Force drain and the Interrupt Fear in games with several opponents, up to the opponent's answer, as replay files for
 * the game page (swccg-guild/work#25). Not a test: run main.
 * <pre>ChooseOpponentReplayDump outDir</pre>
 */
public final class ChooseOpponentReplayDump {
    private ChooseOpponentReplayDump() {
    }

    public static void main(String[] args) throws Exception {
        for (SeatPlan.Mode mode : new SeatPlan.Mode[]{SeatPlan.Mode.FREE_FOR_ALL_3, SeatPlan.Mode.FREE_FOR_ALL_4, SeatPlan.Mode.TWO_ON_TWO, SeatPlan.Mode.FREE_FOR_ALL_8})
            play(Path.of(args[0]), mode);
    }

    private static void play(Path out, SeatPlan.Mode mode) throws Exception {
        Side[] sides = new Side[mode.getSeats()];
        for (int i = 0; i < sides.length; i++)
            sides[i] = i % 2 == 0 ? Side.DARK : Side.LIGHT;
        SeatsTable table = SeatsTable.withCards(mode, "wc96", Collections.singletonMap("p1", "4_141"), sides);
        List<String> receivers = new ArrayList<>(table.plan.getPlayers());
        HeadlessReplayWriter writer = SeatsReplayDump.record(table.game, receivers);
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard mine = table.site(), theirs = mode == SeatPlan.Mode.FREE_FOR_ALL_8 ? mine : table.site();
        table.characterAt("p1", mine);
        for (String player : table.plan.getPlayers())
            if (!player.equals("p1") && theirs != mine)
                table.characterAt(player, theirs);
        table.inHand("p1", "4_141");
        // The questions of the next turn know the cards put on table by hand
        table.playUntil(() -> table.state().getCurrentPlayerId().equals("p2"), 3000);
        table.playTo("p1", Phase.CONTROL);
        String drain = table.actions("p1").stream().filter(action -> action.startsWith("Force drain")).findFirst().orElseThrow();
        table.picks("p1", drain);
        System.out.println(mode + ": " + question(table));
        table.answers("p1", "1");
        table.playTo("p1", Phase.CONTROL);
        table.picks("p1", "Make opponent lose Force");
        System.out.println(mode + ": " + question(table));
        table.answers("p1", "1");
        table.playUntil(() -> table.state().getCurrentPhase() != Phase.CONTROL, 200);
        SeatsReplayDump.save(writer, out, "choose-" + mode.getId());
    }

    private static String question(SeatsTable table) {
        return table.feedback.getAwaitingDecision("p1").getText() + " " + String.join(", ", table.feedback.getAwaitingDecision("p1").getDecisionParameters().get("results"));
    }
}
