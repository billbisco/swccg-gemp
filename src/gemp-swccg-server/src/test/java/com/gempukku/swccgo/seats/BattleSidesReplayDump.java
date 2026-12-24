package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.ai.HeadlessReplayWriter;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.seats.ForcedAnswers;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Real battles with several players on a side as replay files for the game page (docs/multiplayer-battles.md): one
 * against two, two against one after one joined, and a team that defends together. Not a test: run main.
 * <pre>BattleSidesReplayDump outDir</pre>
 */
public final class BattleSidesReplayDump {
    private static final String GIFT = "1_82";

    private BattleSidesReplayDump() {
    }

    public static void main(String[] args) throws Exception {
        Path out = Path.of(args[0]);
        String strong = "1_168,1_194,1_194";
        // Luke and Obi-Wan belong to different players, so each can play Gift Of The Mentor
        play(out, "one-two", SeatPlan.Mode.FREE_FOR_ALL_3, "p2 and p3", "", strong, "1_19,1_23", "1_21,1_13");
        play(out, "joined", SeatPlan.Mode.FREE_FOR_ALL_3, "p2", "Help p1", "1_194,1_194", "1_19,1_21,1_23", "1_28,1_13");
        play(out, "team", SeatPlan.Mode.TWO_ON_TWO, "", "", strong, "1_19,1_23", "1_194", "1_21,1_13");
    }

    private static void play(Path out, String name, SeatPlan.Mode mode, String whom, String join, String... there) throws Exception {
        Map<String, String> cards = new HashMap<>();
        Side[] sides = new Side[there.length];
        for (int i = 0; i < there.length; i++) {
            sides[i] = i == 0 || mode == SeatPlan.Mode.TWO_ON_TWO && i == 2 ? Side.DARK : Side.LIGHT;
            cards.put("p" + (i + 1), there[i] + (sides[i] == Side.LIGHT ? "," + GIFT : ""));
        }
        SeatsTable table = SeatsTable.withCards(mode, "wc96", cards, sides);
        HeadlessReplayWriter writer = SeatsReplayDump.record(table.game, new ArrayList<>(table.plan.getPlayers()));
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        PhysicalCard site = table.site();
        for (int i = 0; i < there.length; i++) {
            for (String card : there[i].split(","))
                table.at(site, "p" + (i + 1), card);
        }
        for (int i = 1; i < there.length; i++)
            if (sides[i] == Side.LIGHT)
                table.inHand("p" + (i + 1), GIFT);
        table.giveForce("p1", 5);
        table.playTo("p1", Phase.BATTLE);
        table.picks("p1", "Initiate battle");
        Set<String> gifted = new HashSet<>();
        Map<String, Integer> destiny = new HashMap<>();
        for (int i = 0; i < 600 && (i < 20 || table.state().isDuringBattle()); i++) {
            String player = new ArrayList<>(table.feedback.getUsersPendingDecision()).get(0);
            AwaitingDecision decision = table.feedback.getAwaitingDecision(player);
            String text = decision.getText().replaceAll("<[^>]*>", ""), answer = ForcedAnswers.answers(decision).get(0);
            String[] results = decision.getDecisionParameters().get("results"), passTo = decision.getDecisionParameters().get("passTo");
            boolean mayPass = passTo != null && !passTo[0].isEmpty();
            if (results != null && text.contains("whom?") || results != null && text.contains("join?"))
                answer = String.valueOf(Arrays.asList(results).indexOf(text.contains("whom?") ? whom : join));
            else if (text.startsWith("Do you want to draw"))
                answer = mayPass && destiny.merge(player, 1, Integer::sum) == 1 ? "1" : "0";
            else if (table.actions(player).contains("Add two battle destiny") && gifted.isEmpty()) {
                gifted.add(player);
                table.picks(player, "Add two battle destiny");
                System.out.println(name + " " + player + ": plays Gift Of The Mentor");
                continue;
            } else if (decision.getDecisionParameters().containsKey("choose"))
                answer = mayPass && i % 2 == 0 ? "" : decision.getDecisionParameters().get("cardId")[0];
            if (decision.getDecisionParameters().containsKey("choose"))
                System.out.println(name + " " + player + ": " + text + " passTo " + (passTo == null ? "-" : passTo[0]) + " -> " + answer);
            table.answers(player, answer);
        }
        SeatsReplayDump.save(writer, out, "sides-" + name);
    }
}
