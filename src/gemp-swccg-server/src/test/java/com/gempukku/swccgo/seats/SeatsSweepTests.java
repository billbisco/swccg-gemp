package com.gempukku.swccgo.seats;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.seats.ForcedAnswers;
import com.gempukku.swccgo.game.seats.SeatPlan;
import com.gempukku.swccgo.logic.decisions.AwaitingDecision;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import org.junit.Assume;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Plays every card whose player has to say which opponent is meant (opponent_from in docs/multiplayer-study/cards.csv) at
 * a table for three and writes down whether the question comes before anything happens and whether only the player chosen
 * is affected. A long run to be started by hand: -Dseats.sweep=/tmp/sweep.csv [-Dseats.sweepIds=4_141,1_104]
 */
public class SeatsSweepTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();
    private static final Phase[] PHASES = {Phase.CONTROL, Phase.DEPLOY, Phase.BATTLE, Phase.MOVE, Phase.DRAW};
    // Things many cards look for: people, ships, a vehicle, a weapon and a site or system for them
    private static final String DARK_HELP = "1_168,1_179,5_91,8_102,8_169,1_293,1_295,1_181,1_302,1_304,1_303";
    private static final String LIGHT_HELP = "1_19,1_11,2_23,8_83,1_17,1_143,1_146,1_147";

    // What some cards need on table: "place player cards", where the place is a location, "site" for a new one "here" for
    // the one where everybody is; cards are joined by +, ">" attaches a card, "<" lets it pilot, "&" lets p3's
    // card be captured, "@" is the card being tried, and "!"
    // after a card makes it Undercover; "clear" takes everybody's characters away first, "stack" puts two cards on the card
    private static final Map<String, String> SCENES = new HashMap<>();
    static {
        scene("1_121 p3 1_304+1_304", "1_74", "1_74o");
        scene("site p1 1_175>@+1_194", "3_97");
        scene("site p1 2_14>@", "4_9");
        scene("4_84;4_81>@ p1 1_146", "4_17");
        scene("4_84;4_81 p1 1_146", "1105_1", "1220_114");
        scene("site p1 1_11+1_17", "8_62");
        scene("1_139 p1 1_10", "9_49");
        scene("here p1 1_30", "9_52");
        scene("here p1 1_10", "9_54");
        scene("here p1 2_14+1_5", "6_60");
        scene("site p1 1_30>1_152", "200_34", "601_232", "12_66");
        scene("1_123 p3 1_168", "200_40", "601_235", "1103_9");
        scene("stack", "200_39", "701_39", "1110_2", "1220_121", "2220_121", "2220_1121");
        scene("site p1 1283_15>@", "1283_29");
        scene("7_169", "13_22");
        scene("site p1 1_179>@", "208_41");
        scene("clear;site p1 8_102;site p1 8_102", "8_131");
        scene("clear;site p1 1_30;site p1 1_30", "8_38");
        scene("site p1 1_194>1_312", "12_148", "200_114", "601_194");
        scene("1_289 p1 1_302;6_170 p1 1_178", "9_96");
        scene("1_127 p1 1_146;6_86 p1 1_10", "9_1");
        scene("1_296>@;1_298 p1 1_194;1_297 p1 1_194", "7_237");
        scene("5_164>@;5_169 p1 1_194;5_171 p1 1_194", "7_223");
        scene("stack", "200_109", "701_109", "1110_9", "1210_38", "2210_38");
        scene("clear;site p1 1_168+9_109", "211_12");
        scene("site p1 @", "200_12", "601_224");
        scene("site p1 @+1_171", "214_10");
        scene("1_289 p1 1_302;6_170 p1 5_103", "221_32");
        scene("here p3 2_5!", "207_20", "200_24", "215_15", "3_14", "601_231");
        scene("6_171 p1 @", "6_127");
        scene("1_287 p1 1_178", "1_250");
        scene("site>1_62 p1 @", "2_87");
        scene("here p1 5_99;here p3 1_11", "5_137");
        scene("12_76 p1 @", "12_4");
        scene("12_76 p1 @;site p1 14_25", "12_13", "12_14");
        scene("12_83 p1 @", "13_23");
        scene("11_94 p1 @", "13_71");
        scene("12_169;12_174 p1 14_69", "14_98");
        scene("2_143>@;1_281 p1 1_302;2_61 p1 1_302", "200_113", "1102_32", "1210_53");
        scene("here p1 1_171;here p2 1_11;here p3 1_11", "1103_41", "1210_65");
        scene("site p1 1_196+1_196", "1_275");
        scene("clear;site p1 1_194", "221_18");
        scene("site p1 3_90", "3_132");
        scene("12_167 p1 @+12_98", "12_126");
        scene("12_167 p1 @+12_126;12_169;12_174 p1 1_194", "12_98");
        scene("12_167 p1 @+12_126+12_98;1_289 p1 1_302;site p1 1_194", "12_15");
        scene("12_167 p1 12_126+12_98", "12_162");
        scene("12_75 p1 12_8+12_11+12_28", "12_71");
        scene("site p1 5_5", "1107_3", "1220_144");
        scene("1_289 p1 1_302<@", "1291_4");
        scene("site p1 1_11", "110_4_BACK");
        scene("9_147 p1 1_168+9_109;9_147 p3 1_19", "9_151_BACK");
        scene("here p1 1_19;here p3 1_168", "9_61_BACK");
        scene("12_167 p1 12_126+12_98", "12_179_BACK");
        scene("12_75 p1 12_8+12_11+12_28", "12_88_BACK");
        scene("site p1 14_25", "14_52_BACK");
        scene("3_63 p1 1_19+3_69;3_62 p1 1_11", "1104_11_BACK", "1220_163_BACK", "2220_163_BACK");
        scene("3_148 p1 3_91", "222_14_BACK", "222_30_BACK");
        scene("12_178 p1 11_65;11_93 p1 1_194", "12_180_BACK");
        scene("clear;site p1 1_19", "208_25_BACK");
        scene("@ p1 4_92+6_126", "1272_12");
        scene("site p1 1_171&1_19", "204_50");
        scene("site p1 2_93>@+1_171&1_19", "2_112");
        scene("clear;1_127 p1 12_90<12_27;12_78 p1 12_90<12_28", "14_33");
        scene("clear;1_289 p1 12_185<1_194;12_169 p1 12_185<1_194", "14_95");
        scene("poor", "11_38");
        scene("won;site p1 221_46", "221_59");
        scene("completed 1_52", "10_9");
        scene("1_294>@;target 1_19", "7_226");
        scene("211_27>211_11 p1 211_60", "211_26_BACK");
        scene("clear;here p1 1_11;here p2 1_194;here p3 1_194", "213_50");
        scene("1_127 p1 1_140<@", "1273_23", "2273_23");
        scene("8_70>@ p1 1_19", "8_43", "8_43o");
    }

    private static void scene(String scene, String... ids) {
        for (String id : ids)
            SCENES.put(id, scene);
    }

    @Test
    public void EveryCardWhosePlayerChoosesAnOpponent() throws Exception {
        //test1: by hand only; writes one line for each action of each card
        String file = System.getProperty("seats.sweep");
        Assume.assumeNotNull(file);
        Set<String> ids = new LinkedHashSet<>();
        String only = System.getProperty("seats.sweepIds");
        if (only != null)
            ids.addAll(Arrays.asList(only.split(",")));
        else
            ids.addAll(cardsWhosePlayerChooses());
        List<String> lines = new ArrayList<>();
        lines.add("id;title;action;result;details");
        for (String id : ids) {
            List<String> results = new ArrayList<>();
            try {
                sweep(id, results);
            } catch (Throwable e) {
                results.add(";ERROR;" + e + " at " + (e.getStackTrace().length > 0 ? e.getStackTrace()[0] : ""));
            }
            if (results.isEmpty())
                results.add(";NOT SET UP;nothing of the card was offered");
            String title = LIBRARY.getSwccgoCardBlueprint(id.replace("_BACK", "")).getTitle();
            for (String result : results)
                lines.add(id + ";" + title + ";" + result.replace('\n', ' '));
            Files.write(Paths.get(file), lines);
        }
    }

    private static List<String> cardsWhosePlayerChooses() throws Exception {
        Path folder = Paths.get("").toAbsolutePath();
        while (!Files.exists(folder.resolve("docs/multiplayer-study/cards.csv")))
            folder = folder.getParent();
        List<String> rows = Files.readAllLines(folder.resolve("docs/multiplayer-study/cards.csv"));
        List<String> ids = new ArrayList<>();
        int column = Arrays.asList(rows.get(0).split(",")).indexOf("opponent_from");
        for (String row : rows.subList(1, rows.size())) {
            String[] fields = row.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
            if (Arrays.asList(fields[column].split("\\+")).contains("player"))
                ids.add(fields[0]);
        }
        return ids;
    }

    /** How the card gets on the table; several are tried until it has something to do. */
    private enum Place { HAND, SITE, SYSTEM, TABLE, ON_OWN, ON_OPPONENT, ON_SITE, LOCATION, DEPLOY }

    private static List<Place> places(SwccgCardBlueprint blueprint) {
        switch (blueprint.getCardCategory()) {
            case INTERRUPT:
                return Collections.singletonList(Place.HAND);
            case LOCATION:
                return Collections.singletonList(Place.LOCATION);
            case CHARACTER:
            case VEHICLE:
                return Arrays.asList(Place.SITE);
            case STARSHIP:
                return Collections.singletonList(Place.SYSTEM);
            case OBJECTIVE:
                return Collections.singletonList(Place.TABLE);
            case WEAPON:
            case DEVICE:
                return Arrays.asList(Place.ON_OWN, Place.ON_SITE);
            default:
                return Arrays.asList(Place.TABLE, Place.ON_OWN, Place.ON_OPPONENT, Place.ON_SITE, Place.HAND);
        }
    }

    private static void sweep(String id, List<String> results) throws Exception {
        String front = id.replace("_BACK", "");
        SwccgCardBlueprint blueprint = LIBRARY.getSwccgoCardBlueprint(front);
        Set<String> done = new LinkedHashSet<>();
        for (Place place : places(blueprint)) {
            // Each action of the card gets a table of its own
            int results0 = results.size();
            for (int run = 0; run < 6; run++) {
                String action = play(id, front, blueprint.getSide(), place, done, results);
                if (action == null)
                    break;
                done.add(action);
            }
            if (results.size() > results0)
                return;
        }
        for (Place place : places(blueprint)) {
            int results0 = results.size();
            for (int run = 0; run < 6; run++) {
                String action = respond(id, front, blueprint.getSide(), place, done, results);
                if (action == null)
                    break;
                done.add(action);
            }
            if (results.size() > results0)
                return;
        }
    }

    /** For cards that wait for something to happen: everybody drains and battles where they can, for two rounds. */
    private static String respond(String id, String front, Side side, Place place, Set<String> done, List<String> results) throws Exception {
        SeatsTable table = table(front, side);
        PhysicalCard card = put(table, id, front, place);
        fight(table);
        for (int i = 0; i < 2500 && !table.game.isFinished() && table.state().getPlayersLatestTurnNumber("p1") < 4; i++) {
            String player = new ArrayList<>(table.feedback.getUsersPendingDecision()).get(0);
            AwaitingDecision decision = table.feedback.getAwaitingDecision(player);
            // The simplest answers pay with cards from hand
            if (place == Place.HAND && !table.state().getHand("p1").contains(card) && table.state().getLostPile("p1").contains(card)) {
                table.state().removeCardsFromZone(Collections.singleton(card));
                table.state().addCardToZone(card, Zone.HAND, "p1");
            }
            if (table.state().getForcePile(player).size() < 5 && table.state().getReserveDeck(player).size() > 12)
                table.giveForce(player, 4);
            if (player.equals("p1")) {
                String action = tryAction(table, card, done, results, true);
                if (action != null)
                    return action;
                if (decision.getText().contains(": whom?") && decision.getText().contains(card.getBlueprint().getTitle())) {
                    results.add("by itself: " + decision.getText().replaceAll("<[^>]*>", "").replace(';', ',') + ";asked by a trigger;");
                    return "by itself";
                }
            }
            String[] texts = decision.getDecisionParameters().get("actionText");
            String fight = null;
            for (int each = 0; texts != null && each < texts.length; each++) {
                if (fight == null && texts[each].matches("(Force drain|Initiate battle).*"))
                    fight = String.valueOf(each);
            }
            eagerly(table, player, decision, fight);
        }
        return null;
    }

    /** Everybody alone at a site and with a ship at a shared system. */
    private static void fight(SeatsTable table) {
        for (String player : new String[]{"p1", "p2", "p3"}) {
            try {
                table.characterAt(player, table.site());
            } catch (IllegalStateException e) {
                // no more sites
            }
        }
        for (PhysicalCard system : new ArrayList<>(table.state().getReserveDeck("p1"))) {
            if (Filters.system.accepts(table.game, system) && table.canPlace("p1", system.getBlueprintId(true))) {
                table.location("p1", system.getBlueprintId(true));
                for (String player : table.plan.getPlayers()) {
                    for (PhysicalCard ship : new ArrayList<>(table.state().getReserveDeck(player))) {
                        if (ship.getBlueprint().getCardCategory() == CardCategory.STARSHIP) {
                            table.state().removeCardsFromZone(Collections.singleton(ship));
                            table.state().playCardToLocation(ship, system, player);
                        }
                    }
                }
                return;
            }
        }
    }

    private static String play(String id, String front, Side side, Place place, Set<String> done, List<String> results) throws Exception {
        SeatsTable table = table(front, side);
        PhysicalCard card = put(table, id, front, place);
        for (int round = 0; round < 2; round++) {
            for (String turn : new String[]{"p1", "p2"}) {
                for (Phase phase : PHASES) {
                    if (!table.playUntil(() -> table.state().getCurrentPlayerId().equals(turn) && table.state().getCurrentPhase() == phase && asksToAct(table), 400))
                        continue;
                    for (String player : table.plan.getPlayers()) {
                        if (table.state().getForcePile(player).size() < 9 && table.state().getReserveDeck(player).size() > 9)
                            table.giveForce(player, 9);
                    }
                    // The actions were gathered before there was enough Force: pass once more around when it is p1's phase
                    String action = tryAction(table, card, done, results, false);
                    if (action != null)
                        return action;
                }
            }
        }
        return null;
    }

    private static SeatsTable table(String front, Side side) {
        boolean dark = side != Side.LIGHT;
        Map<String, String> extra = new HashMap<>();
        extra.put("p1", front + "," + (dark ? DARK_HELP : LIGHT_HELP));
        extra.put("p2", dark ? LIGHT_HELP : DARK_HELP);
        extra.put("p3", dark ? LIGHT_HELP : DARK_HELP);
        Side own = dark ? Side.DARK : Side.LIGHT, other = dark ? Side.LIGHT : Side.DARK;
        SeatsTable table = SeatsTable.withCards(SeatPlan.Mode.FREE_FOR_ALL_3, "wc96", extra, own, other, other);
        table.game.startGame();
        table.playTo("p1", Phase.CONTROL);
        return table;
    }

    private static boolean asksToAct(SeatsTable table) {
        AwaitingDecision decision = table.feedback.getAwaitingDecision("p1");
        return decision != null && decision.getText().contains(" action or Pass");
    }

    private static PhysicalCard put(SeatsTable table, String id, String front, Place place) {
        PhysicalCard site = table.site(), second = table.site();
        List<PhysicalCard> people = new ArrayList<>();
        for (String player : new String[]{"p1", "p2", "p3"}) {
            people.add(table.characterAt(player, site));
            table.characterAt(player, site);
            table.characterAt(player, player.equals("p1") ? site : second);
            for (int i = 0; i < 4; i++) {
                PhysicalCard lost = table.state().getReserveDeck(player).get(0), used = table.state().getReserveDeck(player).get(1);
                table.state().removeCardsFromZone(Arrays.asList(lost, used));
                table.state().addCardToZone(lost, Zone.LOST_PILE, player);
                table.state().addCardToZone(used, Zone.USED_PILE, player);
            }
            table.giveForce(player, 9);
        }
        PhysicalCard onTable = null;
        for (PhysicalCard each : Filters.filterAllOnTable(table.game, Filters.owner("p1"))) {
            if (each.getBlueprintId(true).equals(front))
                onTable = each;
        }
        PhysicalCard card = place == Place.LOCATION ? onTableOrNew(table, front) : onTable != null ? onTable : place == Place.HAND ? table.inHand("p1", front) : table.takeFromAnywhere("p1", front);
        if (onTable == null && place != Place.LOCATION) {
            switch (place) {
                case SITE:
                    table.state().playCardToLocation(card, site, "p1");
                    break;
                case TABLE:
                    table.state().addCardToZone(card, Zone.SIDE_OF_TABLE, "p1");
                    break;
                case ON_OWN:
                    table.state().attachCard(card, people.get(0));
                    break;
                case ON_OPPONENT:
                    table.state().attachCard(card, people.get(2));
                    break;
                case ON_SITE:
                    table.state().attachCard(card, site);
                    break;
                default:
            }
        }
        if (id.endsWith("_BACK")) {
            card.setObjectiveDeploymentComplete(true);
            table.state().flipCard(table.game, card, true);
        }
        if (SCENES.containsKey(id)) {
            for (String part : SCENES.get(id).split(";"))
                setScene(table, part.split(" "), card, site);
        }
        return card;
    }

    private static void setScene(SeatsTable table, String[] part, PhysicalCard card, PhysicalCard here) {
        if (part[0].equals("stack")) {
            for (int i = 0; i < 2; i++)
                table.state().stackCard(table.create("p1", "1_30"), card, false, false, false);
            return;
        }
        if (part[0].equals("won")) {
            table.state().setPodraceWinner("p1");
            return;
        }
        if (part[0].equals("completed")) {
            table.game.getModifiersQuerying().completedUtinniEffect("p1", table.create("p1", part[1]));
            return;
        }
        if (part[0].equals("target")) {
            PhysicalCard target = table.create("p3", part[1]);
            table.state().playCardToLocation(target, here, "p3");
            card.setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, null, target, Filters.any);
            return;
        }
        if (part[0].equals("poor")) {
            for (String player : table.plan.getPlayers()) {
                while (table.state().getPlayerLifeForce(player) > 8 && !table.state().getReserveDeck(player).isEmpty()) {
                    PhysicalCard top = table.state().getReserveDeck(player).get(0);
                    table.state().removeCardsFromZone(Collections.singleton(top));
                    table.state().addCardToTopOfZone(top, Zone.LOST_PILE, player);
                }
                while (table.state().getPlayerLifeForce(player) > 8 && !table.state().getForcePile(player).isEmpty()) {
                    PhysicalCard top = table.state().getForcePile(player).get(0);
                    table.state().removeCardsFromZone(Collections.singleton(top));
                    table.state().addCardToTopOfZone(top, Zone.LOST_PILE, player);
                }
            }
            return;
        }
        if (part[0].equals("clear")) {
            for (PhysicalCard each : Filters.filterAllOnTable(table.game, Filters.character)) {
                if (each != card) {
                    table.state().removeCardsFromZone(Collections.singleton(each));
                    table.state().addCardToTopOfZone(each, Zone.LOST_PILE, each.getOwner());
                }
            }
            return;
        }
        // Without a place: a card on p1's side of the table
        if (part.length == 1 && !part[0].contains(">") && LIBRARY.getSwccgoCardBlueprint(part[0]).getCardCategory() != CardCategory.LOCATION) {
            if (LIBRARY.getSwccgoCardBlueprint(part[0]).getCardCategory() == CardCategory.CHARACTER)
                table.state().playCardToLocation(table.create("p1", part[0]), here, "p1");
            return;
        }
        String[] place = part[0].split(">");
        PhysicalCard location = place[0].equals("@") ? card : place[0].equals("here") ? here : place[0].equals("site") ? table.site() : onTableOrNew(table, place[0]);
        if (place.length > 1)
            attach(table, place[1].equals("@") ? card : table.create("p3", place[1]), location);
        if (part.length < 3)
            return;
        for (String each : part[2].split("\\+")) {
            String[] both = each.split("[<>&]");
            boolean undercover = both[0].endsWith("!");
            PhysicalCard someone = both[0].equals("@") ? card : table.create(part[1], both[0].replace("!", ""));
            if (someone.getZone() != null)
                table.state().removeCardsFromZone(Collections.singleton(someone));
            table.state().playCardToLocation(someone, location, part[1]);
            if (undercover)
                table.state().putUndercover(someone);
            if (each.contains("<")) {
                PhysicalCard pilot = both[1].equals("@") ? card : table.create(part[1], both[1]);
                if (pilot.getZone() != null)
                    table.state().removeCardsFromZone(Collections.singleton(pilot));
                table.state().attachCardInPilotCapacitySlot(pilot, someone);
            }
            else if (each.contains("&")) {
                PhysicalCard captive = table.create("p3", both[1]);
                table.state().playCardToLocation(captive, location, "p3");
                table.state().seizeCharacter(table.game, captive, someone);
            }
            else if (both.length > 1)
                attach(table, both[1].equals("@") ? card : table.create(part[1], both[1]), someone);
        }
    }

    /** The players may have started with the location. */
    private static PhysicalCard onTableOrNew(SeatsTable table, String blueprintId) {
        String title = LIBRARY.getSwccgoCardBlueprint(blueprintId).getTitle();
        for (PhysicalCard each : table.state().getTopLocations()) {
            if (each.getBlueprint().getTitle().equals(title))
                return each;
        }
        return table.newLocation("p1", blueprintId);
    }

    private static void attach(SeatsTable table, PhysicalCard card, PhysicalCard to) {
        if (card.getZone() != null)
            table.state().removeCardsFromZone(Collections.singleton(card));
        table.state().attachCard(card, to);
    }

    private static String tryAction(SeatsTable table, PhysicalCard card, Set<String> done, List<String> results, boolean response) throws Exception {
        AwaitingDecision decision = table.feedback.getAwaitingDecision("p1");
        String[] cardIds = decision.getDecisionParameters().get("cardId"), texts = decision.getDecisionParameters().get("actionText");
        for (int i = 0; cardIds != null && texts != null && i < cardIds.length; i++) {
            if (!cardIds[i].equals(String.valueOf(card.getCardId())) || done.contains(texts[i]))
                continue;
            String action = texts[i];
            // What every card can do
            if (action.matches("(Move |Embark|Disembark|Transfer|Take off|Land|Ship-?dock|Deploy|Play .).*") && !action.contains("Reserve Deck") && !action.contains("Pile")
                    && !action.toLowerCase().contains("opponent") && !action.matches(".*\\bp[23]\\b.*")) {
                done.add(action);
                continue;
            }
            String foe = table.state().isDuringBattle() ? table.state().getOpponent("p1") : null;
            Map<String, Map<String, Object>> before = states(table);
            StringBuilder asked = new StringBuilder();
            boolean changedBeforeQuestion = false, question = false, target = false;
            table.answers("p1", String.valueOf(i));
            int steps = 0;
            // Until p1 or somebody else is asked for an action of the phase again
            while (steps++ < 300 && !table.game.isFinished() && !(response ? isDone(table, card) : isOver(table))) {
                String player = new ArrayList<>(table.feedback.getUsersPendingDecision()).get(0);
                AwaitingDecision next = table.feedback.getAwaitingDecision(player);
                boolean forOpponent = next.getText().contains(": whom?") || next.getText().equals("Choose player");
                if (player.equals("p1") && forOpponent) {
                    question = true;
                    changedBeforeQuestion |= !states(table).get("p2").equals(before.get("p2")) || !states(table).get("p3").equals(before.get("p3"));
                    List<String> names = Arrays.asList(next.getDecisionParameters().get("results"));
                    asked.append("[").append(next.getText().replaceAll("<[^>]*>", "")).append(" ").append(names).append("]");
                    table.answers("p1", String.valueOf(names.contains("p3") ? names.indexOf("p3") : names.size() - 1));
                    continue;
                }
                String thirds = player.equals("p1") && !question ? cardOf(table, next, "p3") : null;
                if (thirds != null) {
                    target = true;
                    changedBeforeQuestion |= !states(table).get("p2").equals(before.get("p2")) || !states(table).get("p3").equals(before.get("p3"));
                }
                if (asked.length() < 600)
                    asked.append("[").append(player).append(": ").append(next.getText().replaceAll("<[^>]*>", "")).append("]");
                eagerly(table, player, next, thirds);
            }
            Map<String, Map<String, Object>> after = states(table);
            String second = changes(before.get("p2"), after.get("p2")), third = changes(before.get("p3"), after.get("p3")), self = changes(before.get("p1"), after.get("p1"));
            String result = changedBeforeQuestion ? "CHANGED BEFORE THE QUESTION"
                    : question ? (second.isEmpty() ? (third.isEmpty() ? "asked, nothing visible" : "asked, only the player chosen") : "ASKED, BUT P2 CHANGED TOO")
                    : target ? (second.isEmpty() ? (third.isEmpty() ? "target, nothing visible" : "target, only its owner") : "TARGET, BUT P2 CHANGED TOO")
                    : second.isEmpty() && third.isEmpty() ? "no question, no opponent changed"
                    : response && (second.isEmpty() || third.isEmpty()) && (foe == null || !changes(before.get(foe), after.get(foe)).isEmpty()) ? "response, only one changed" + (foe == null ? "" : ", the one in the battle") : "NO QUESTION, BUT AN OPPONENT CHANGED";
            results.add(action.replaceAll("<[^>]*>", "").replace(';', ',') + ";" + result + ";p1 " + self + " p2 " + second + " p3 " + third + " " + asked.toString().replace(';', ',') + (steps >= 300 ? " STILL GOING" : ""));
            return action;
        }
        return null;
    }

    private static boolean isDone(SeatsTable table, PhysicalCard card) {
        AwaitingDecision next = table.feedback.getAwaitingDecision("p1");
        return (next == null || !next.getText().contains(": whom?"))
                && table.game.getActionsEnvironment().getActionsInProgress().stream().noneMatch(action -> action.getActionSource() == card);
    }

    private static boolean isOver(SeatsTable table) {
        if (table.feedback.getUsersPendingDecision().isEmpty())
            return true;
        for (String player : table.feedback.getUsersPendingDecision()) {
            if (!table.feedback.getAwaitingDecision(player).getText().contains(" action or Pass"))
                return false;
        }
        return table.game.getActionsEnvironment().getActionsInProgress().isEmpty();
    }

    /** A selectable card of this player among those the decision offers. */
    private static String cardOf(SeatsTable table, AwaitingDecision decision, String owner) {
        if (decision.getDecisionType() != AwaitingDecisionType.CARD_SELECTION)
            return null;
        for (String cardId : decision.getDecisionParameters().get("cardId")) {
            PhysicalCard card = table.state().findCardById(Integer.parseInt(cardId));
            if (card != null && card.getOwner().equals(owner) && card.getBlueprint().getCardCategory() != CardCategory.LOCATION)
                return cardId;
        }
        return null;
    }

    /** Does something where the simplest answer would be to do nothing; optional responses are passed. */
    private static void eagerly(SeatsTable table, String player, AwaitingDecision decision, String preferredCard) throws Exception {
        List<String> answers = new ArrayList<>();
        Map<String, String[]> parameters = decision.getDecisionParameters();
        String[] cards = parameters.get("cardId"), selectable = parameters.get("selectable"), max = parameters.get("max");
        if (preferredCard != null)
            answers.add(preferredCard);
        switch (decision.getDecisionType()) {
            case CARD_SELECTION:
            case ARBITRARY_CARDS:
                boolean enough = Integer.parseInt(parameters.get("min")[0]) >= 1;
                for (int i = 0; !enough && Integer.parseInt(max[0]) > 0 && cards != null && i < cards.length; i++) {
                    if (selectable == null || Boolean.parseBoolean(selectable[i])) {
                        answers.add(cards[i]);
                        break;
                    }
                }
                break;
            case INTEGER:
                if (max != null)
                    answers.add(max[0]);
                break;
            default:
        }
        answers.addAll(ForcedAnswers.answers(decision));
        for (String answer : answers) {
            try {
                table.feedback.participantDecided(player);
                decision.decisionMade(answer);
                table.game.carryOutPendingActionsUntilDecisionNeeded();
                return;
            } catch (com.gempukku.swccgo.logic.decisions.DecisionResultInvalidException e) {
                table.feedback.sendAwaitingDecision(player, decision);
            }
        }
        throw new IllegalStateException("No answer to " + decision.getText());
    }

    /** What an opponent can lose or gain that everybody can see. */
    private static Map<String, Map<String, Object>> states(SeatsTable table) {
        Map<String, Map<String, Object>> states = new LinkedHashMap<>();
        for (String player : table.plan.getPlayers()) {
            Map<String, Object> state = new TreeMap<>();
            state.put("hand", table.state().getHand(player).size());
            state.put("reserve", table.state().getReserveDeck(player, false).size());
            state.put("force", table.state().getForcePile(player).size());
            state.put("used", table.state().getUsedPile(player).size());
            state.put("lost", table.state().getLostPile(player).size());
            state.put("out of play", table.state().getOutOfPlayPile(player).size());
            float power = 0;
            for (PhysicalCard card : Filters.filterAllOnTable(table.game, Filters.owner(player))) {
                state.put("card " + card.getTitle() + " " + card.getPermanentCardId(), card.getAtLocation() == null ? card.getZone().toString() : card.getAtLocation().getTitle());
                if (card.getBlueprint().getCardCategory() == CardCategory.CHARACTER)
                    power += table.game.getModifiersQuerying().getPower(table.state(), card);
            }
            state.put("power", power);
            states.put(player, state);
        }
        return states;
    }

    private static String changes(Map<String, Object> before, Map<String, Object> after) {
        List<String> changes = new ArrayList<>();
        Set<String> keys = new LinkedHashSet<>(before.keySet());
        keys.addAll(after.keySet());
        for (String key : keys) {
            if (!String.valueOf(before.get(key)).equals(String.valueOf(after.get(key))))
                changes.add(key + " " + before.get(key) + ">" + after.get(key));
        }
        return changes.isEmpty() ? "" : changes.toString().replace(';', ',');
    }
}
