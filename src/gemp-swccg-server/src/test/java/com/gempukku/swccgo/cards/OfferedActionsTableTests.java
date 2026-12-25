package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * One table for the rule of {@link OfferedActionsTests}: each row plays a card up to the moment its action could be
 * offered, once while the action can be carried out and once while it can not (Decipher Glossary Supplement, "actions -
 * step 1", "empty hand", "empty deck or pile"). The action must be offered the first time only.
 */
public class OfferedActionsTableTests {
    private static final String LS = VirtualTableScenario.LS, DS = VirtualTableScenario.DS;

    /** Plays up to the moment; "possible" tells whether the action can be carried out. */
    private interface Play {
        void upTo(VirtualTableScenario scn, boolean possible);
    }

    private final List<String> wrong = new ArrayList<>();

    /** The card with the action is named "card" in the deck of the player. */
    private void row(String id, String player, String action, HashMap<String, String> own, HashMap<String, String> opponents, Play play) {
        for (boolean possible : new boolean[]{true, false}) {
            HashMap<String, String> mine = new HashMap<>(own), theirs = new HashMap<>(opponents);
            mine.put("card", id);
            theirs.put("spare", player.equals(LS) ? "1_194" : "1_28");
            var scn = new VirtualTableScenario(player.equals(LS) ? mine : theirs, player.equals(LS) ? theirs : mine, 20, 20,
                    StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                    StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                    StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
            try {
                scn.StartGame();
                play.upTo(scn, possible);
                boolean offered = comesUp(scn, player, get(scn, player, "card"), action);
                if (offered != possible)
                    wrong.add(id + " \"" + action + "\" " + (offered ? "offered although it can not be carried out" : "not offered although it can be carried out"));
            } catch (RuntimeException | AssertionError exp) {
                wrong.add(id + " \"" + action + "\" possible=" + possible + ": " + exp + " at " + (scn.GetCurrentDecision() == null ? "" : scn.GetCurrentDecision().getText()));
            }
        }
    }

    private void check() {
        assertEquals("", String.join("\n", wrong));
    }

    private static HashMap<String, String> cards(String... namesAndIds) {
        var cards = new HashMap<String, String>();
        for (int i = 0; i < namesAndIds.length; i += 2)
            cards.put(namesAndIds[i], namesAndIds[i + 1]);
        return cards;
    }

    private static PhysicalCardImpl get(VirtualTableScenario scn, String player, String name) {
        return player.equals(LS) ? scn.GetLSCard(name) : scn.GetDSCard(name);
    }

    /** Passes until the action is offered (true), or play has come back to a phase action without it (false). */
    private static boolean comesUp(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40; i++) {
            var mine = scn.GetAwaitingDecision(player);
            if (mine != null) {
                String[] ids = mine.getDecisionParameters().get("cardId"), texts = mine.getDecisionParameters().get("actionText");
                for (int j = 0; ids != null && texts != null && j < ids.length; j++)
                    if (ids[j].equals(String.valueOf(card.getCardId())) && texts[j].contains(text))
                        return true;
            }
            var decision = scn.GetCurrentDecision();
            if (decision == null || decision.getText().contains("action or Pass") || decision.getText().contains("action to play or Pass"))
                return false;
            // a loss of Force or cards that comes first is paid with any card
            String[] ids = decision.getDecisionParameters().get("cardId"), min = decision.getDecisionParameters().get("min");
            boolean mustChoose = ids != null && min != null && Integer.parseInt(min[0]) > 0;
            scn.PlayerDecided(scn.GetDecidingPlayer(), mustChoose ? ids[0] : "");
        }
        throw new IllegalStateException("no end: " + scn.GetCurrentDecision().getText());
    }

    private static PhysicalCardImpl site(VirtualTableScenario scn, String player) {
        return player.equals(LS) ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
    }

    private static void turn(VirtualTableScenario scn, String player, Phase phase) {
        if (player.equals(LS))
            scn.SkipToLSTurn(phase);
        else
            scn.SkipToDSTurn(phase);
    }

    private static void toTable(VirtualTableScenario scn, String player, PhysicalCardImpl... cards) {
        if (player.equals(LS))
            scn.MoveCardsToLSSideOfTable(cards);
        else
            scn.MoveCardsToDSSideOfTable(cards);
    }

    private static void toHand(VirtualTableScenario scn, String player, PhysicalCardImpl... cards) {
        if (player.equals(LS))
            scn.MoveCardsToLSHand(cards);
        else
            scn.MoveCardsToDSHand(cards);
    }

    private static void force(VirtualTableScenario scn, String player, int amount) {
        if (player.equals(LS)) {
            scn.EnsureLSForcePile(amount);
            scn.DrainLSForcePileTo(amount);
        }
        else {
            scn.EnsureDSForcePile(amount);
            scn.DrainDSForcePileTo(amount);
        }
    }

    private static void toLostPile(VirtualTableScenario scn, String player, List<?> cards) {
        for (Object card : new ArrayList<>(cards))
            if (player.equals(LS))
                scn.MoveCardsToTopOfLSLostPile((PhysicalCardImpl) card);
            else
                scn.MoveCardsToTopOfDSLostPile((PhysicalCardImpl) card);
    }

    private static void emptyHand(VirtualTableScenario scn, String player) {
        toLostPile(scn, player, scn.gameState().getHand(player));
    }

    private static void emptyReserveDeck(VirtualTableScenario scn, String player) {
        toLostPile(scn, player, scn.gameState().getReserveDeck(player));
    }

    private static void deploy(VirtualTableScenario scn, String player, PhysicalCardImpl card, PhysicalCardImpl where) {
        if (player.equals(LS)) {
            scn.LSDeployCard(card);
            scn.LSChooseCard(where);
        }
        else {
            scn.DSDeployCard(card);
            scn.DSChooseCard(where);
        }
    }

    @Test
    public void CharactersPlayNoDefensiveShieldThatIsAlreadyOnTableWhenDeployed() {
        String[][] rows = {{"1116_36", LS}, {"1116_36o", LS}, {"1240_74", LS}, {"1116_58", DS}, {"1116_58o", DS}, {"1240_11", DS}, {"1240_14", DS}};
        for (String[] each : rows) {
            String player = each[1], shield = player.equals(LS) ? "13_1" : "13_81";
            row(each[0], player, "Play a Defensive Shield", cards("starting", player.equals(LS) ? "13_5" : "13_69", "shield", shield, "same", shield), cards(), (scn, possible) -> {
                toTable(scn, player, get(scn, player, "starting"));
                scn.StackCardsOn(get(scn, player, "starting"), get(scn, player, "shield"));
                if (!possible)
                    toTable(scn, player, get(scn, player, "same"));
                toHand(scn, player, get(scn, player, "card"));
                turn(scn, player, Phase.CONTROL);
                force(scn, player, 8);
                scn.SkipToPhase(Phase.DEPLOY);
                deploy(scn, player, get(scn, player, "card"), site(scn, player));
            });
        }
        check();
    }

    @Test
    public void EffectsThatAreCanceledDeployNoCardThatIsAlreadyOnTable() {
        String[][] rows = {{"6_53", LS, "6_25", "aliens"}, {"7_61", LS, "1_19", "Rebels"}, {"7_73", LS, "1_143", "starfighters"},
                {"6_143", DS, "4_100", "aliens"}, {"7_227", DS, "1_300", "starfighters"}, {"7_242", DS, "1_179", "Imperials"}, {"702_204048", DS, "204_39", "characters"}};
        for (String[] each : rows) {
            String player = each[1];
            boolean light = player.equals(LS);
            row(each[0], player, "Deploy stacked " + each[3], cards("unique", each[2], "same", each[2], "bay", light ? "1_129" : "1_291"),
                    cards("alter", light ? "1_234" : "1_71", "leader", light ? "1_168" : "1_19"), (scn, possible) -> {
                String opponent = light ? DS : LS;
                var card = get(scn, player, "card");
                var leader = get(scn, opponent, "leader");
                scn.MoveLocationToTable(get(scn, player, "bay"));
                toTable(scn, player, card);
                scn.StackCardsOn(card, get(scn, player, "unique"));
                if (!possible)
                    scn.MoveCardsToLocation(each[3].equals("starfighters") ? get(scn, player, "bay") : site(scn, player), get(scn, player, "same"));
                scn.MoveCardsToLocation(site(scn, opponent), leader);
                toHand(scn, opponent, get(scn, opponent, "alter"));
                turn(scn, opponent, Phase.CONTROL);
                if (light) {
                    scn.PrepareDSDestiny(1);
                    scn.DSPlayCard(get(scn, opponent, "alter"));
                    scn.DSChooseCard(card);
                    if (scn.DSHasCardChoiceAvailable(leader))
                        scn.DSChooseCard(leader);
                }
                else {
                    scn.PrepareLSDestiny(1);
                    scn.LSPlayCard(get(scn, opponent, "alter"));
                    scn.LSChooseCard(card);
                    if (scn.LSHasCardChoiceAvailable(leader))
                        scn.LSChooseCard(leader);
                }
            });
        }
        check();
    }

    @Test
    public void EjectEjectPlaysNoDefensiveShieldThatIsAlreadyOnTable() {
        row("1240_81", LS, "Play a Defensive Shield", cards("starting", "13_5", "shield", "13_1", "same", "13_1"), cards("garrison", "13_87"), (scn, possible) -> {
            var eject = scn.GetLSCard("card");
            var garrison = scn.GetDSCard("garrison");
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("starting"));
            scn.StackCardsOn(scn.GetLSCard("starting"), scn.GetLSCard("shield"));
            if (!possible)
                scn.MoveCardsToLSSideOfTable(scn.GetLSCard("same"));
            scn.MoveCardsToLSHand(eject);
            scn.MoveCardsToDSHand(garrison);
            scn.SkipToPhase(Phase.CONTROL);
            scn.EnsureDSForcePile(12);
            scn.SkipToPhase(Phase.DEPLOY);
            deploy(scn, DS, garrison, scn.GetDSStartingLocation());
            for (int i = 0; i < 8 && !(scn.LSGetDecision() != null && scn.LSCardPlayAvailable(eject)); i++)
                scn.PlayerPass(scn.GetDecidingPlayer());
            scn.LSPlayCard(eject);
            scn.LSChooseCard(garrison);
        });
        check();
    }

    @Test
    public void CardsDeployNoStackedCardWithoutAPlaceOrTheForce() {
        row("1104_41", DS, "Deploy card from under Starting Effect", cards("starting", "13_69", "wampa", "3_93", "cave", "3_150"), cards(), (scn, possible) -> {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("starting"), scn.GetDSCard("card"));
            scn.StackCardsOn(scn.GetDSCard("starting"), scn.GetDSCard("wampa"));
            if (possible)
                scn.MoveLocationToTable(scn.GetDSCard("cave"));
            scn.EnsureDSForcePile(6);
            scn.SkipToPhase(Phase.DEPLOY);
        });
        row("1112_2", LS, "Deploy a Jedi Test", cards("starting", "13_5", "test", "4_77", "hut", "4_89", "jungle", "4_86", "yoda", "1220_107", "luke", "1_19"), cards(), (scn, possible) -> {
            scn.MoveLocationToTable(scn.GetLSCard("hut"));
            scn.MoveLocationToTable(scn.GetLSCard("jungle"));
            scn.AttachCardsTo(scn.GetLSCard("hut"), scn.GetLSCard("card"));
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("starting"));
            scn.StackCardsOn(scn.GetLSCard("starting"), scn.GetLSCard("test"));
            if (possible)
                scn.MoveCardsToLocation(scn.GetLSCard("jungle"), scn.GetLSCard("yoda"), scn.GetLSCard("luke"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.EnsureLSForcePile(2);
        });
        row("1115_52", DS, "Play a Defensive Shield", cards("shield", "13_81", "same", "13_81"), cards(), (scn, possible) -> {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
            scn.StackCardsOn(scn.GetDSCard("card"), scn.GetDSCard("shield"));
            if (!possible)
                scn.MoveCardsToDSSideOfTable(scn.GetDSCard("same"));
            scn.SkipToPhase(Phase.CONTROL);
        });
        row("1272_5", DS, "Deploy weapon on a participating card", cards("rifle", "1_312", "trooper", "1_194"), cards("luke", "1_19"), (scn, possible) -> {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
            scn.StackCardsOn(scn.GetDSCard("card"), scn.GetDSCard("rifle"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
            scn.SkipToPhase(Phase.BATTLE);
            force(scn, DS, possible ? 6 : 1); // the battle uses 1
            scn.DSInitiateBattle(scn.GetDSStartingLocation());
        });
        for (String id : new String[]{"1273_30", "2273_30"})
            row(id, LS, "Deploy Disruptor Pistol from hand", cards("pistol", "7_157"), cards("disarmed", "1_214"), (scn, possible) -> {
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
                if (!possible)
                    scn.AttachCardsTo(scn.GetLSCard("card"), scn.GetDSCard("disarmed"));
                scn.MoveCardsToLSHand(scn.GetLSCard("pistol"));
                scn.SkipToLSTurn(Phase.DEPLOY);
            });
        check();
    }

    @Test
    public void ElomPrintedOffersNoPlastoidArmorWithoutAnotherCharacterForIt() {
        row("6_12o", LS, "Deploy Plastoid Armor", cards("armor", "1_59", "rebel", "1_28"), cards(), (scn, possible) -> {
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
            if (possible)
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("rebel"));
            scn.MoveCardsToLSHand(scn.GetLSCard("armor"));
            scn.SkipToLSTurn(Phase.DEPLOY);
        });
        check();
    }

    @Test
    public void SwillaCoreyStealsNoDeviceOfYourOwn() {
        row("2_126", DS, "Steal device", cards("trooper", "1_194", "belt", "1_207"), cards("rebel", "1_28", "belt", "1_40"), (scn, possible) -> {
            var corey = scn.GetDSCard("card");
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));
            scn.AttachCardsTo(scn.GetDSCard("trooper"), corey, scn.GetDSCard("belt"));
            corey.setPlayCardOptionId(com.gempukku.swccgo.common.PlayCardOptionId.PLAY_CARD_OPTION_1);
            if (possible)
                scn.AttachCardsTo(scn.GetLSCard("rebel"), scn.GetLSCard("belt"));
            scn.SkipToPhase(Phase.CONTROL);
        });
        check();
    }

    @Test
    public void CardsLookAtNoEmptyHand() {
        for (String id : new String[]{"1210_37", "1103_34"})
            row(id, DS, "Peek at opponent's hand", cards(), cards(), (scn, possible) -> {
                scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
                scn.SkipToLSTurn(Phase.BATTLE);
                scn.EnsureDSForcePile(3);
                if (possible)
                    scn.MoveCardsToLSHand(scn.GetLSCard("spare"));
                else
                    emptyHand(scn, LS);
                scn.SkipToPhase(Phase.MOVE);
                scn.LSPass();
            });
        row("601_84", DS, "Peek at opponent's hand", cards("blizzard2", "3_155", "plains", "3_148"), cards(), (scn, possible) -> {
            scn.MoveLocationToTable(scn.GetDSCard("plains"));
            scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("blizzard2"));
            scn.BoardAsPilot(scn.GetDSCard("blizzard2"), scn.GetDSCard("card"));
            if (possible)
                scn.MoveCardsToLSHand(scn.GetLSCard("spare"));
            else
                emptyHand(scn, LS);
            scn.SkipToPhase(Phase.CONTROL);
        });
        row("2_152", DS, "Peek at opponent's hand", cards("system", "1_289"), cards("falcon", "1_143", "han", "1_11"), (scn, possible) -> {
            var system = scn.GetDSCard("system");
            scn.MoveLocationToTable(system);
            scn.MoveCardsToLocation(system, scn.GetDSCard("card"), scn.GetLSCard("falcon"));
            scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
            if (possible)
                scn.MoveCardsToLSHand(scn.GetLSCard("spare"));
            else
                emptyHand(scn, LS);
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(system);
        });
        check();
    }

    @Test
    public void CardsDrawOrPeekAtNoCardOfAnEmptyReserveDeck() {
        row("1_35", LS, "Peek at top card of Reserve Deck", cards("luke", "1_19"), cards(), (scn, possible) -> {
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("card"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(4);
            if (!possible)
                emptyReserveDeck(scn, LS);
            scn.SkipToPhase(Phase.DEPLOY);
        });
        for (String[] each : new String[][]{{"12_38", LS}, {"12_133", DS}})
            row(each[0], each[1], "Place in Used Pile", cards(), cards(), (scn, possible) -> {
                String player = each[1];
                scn.AttachCardsTo(site(scn, player.equals(LS) ? DS : LS), get(scn, player, "card"));
                turn(scn, player, Phase.CONTROL);
                if (!possible)
                    emptyReserveDeck(scn, player);
                scn.SkipToPhase(Phase.DEPLOY);
            });
        for (String id : new String[]{"200_8", "601_221"})
            row(id, LS, "Draw top card of Reserve Deck", cards("zev", "3_27"), cards(), (scn, possible) -> {
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
                scn.MoveCardsToLSHand(scn.GetLSCard("zev"));
                scn.SkipToLSTurn(Phase.CONTROL);
                scn.EnsureLSForcePile(6);
                if (!possible)
                    emptyReserveDeck(scn, LS);
                scn.SkipToPhase(Phase.DEPLOY);
                deploy(scn, LS, scn.GetLSCard("zev"), scn.GetLSStartingLocation());
            });
        row("211_37", LS, "Draw top card of Reserve Deck", cards("castle", "211_38"), cards(), (scn, possible) -> {
            scn.MoveLocationToTable(scn.GetLSCard("card"));
            scn.MoveCardsToLSHand(scn.GetLSCard("castle"));
            scn.SkipToLSTurn(Phase.CONTROL);
            if (!possible)
                emptyReserveDeck(scn, LS);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.LSPlayCard(scn.GetLSCard("castle"));
            if (scn.LSDecisionAvailable("On which side"))
                scn.LSChoose("Left");
        });
        check();
    }

    @Test
    public void MazsCastleUsesForceThatIsThere() {
        row("211_38", LS, "Maz's Castle site from Reserve Deck", cards(), cards("trooper", "1_194"), (scn, possible) -> {
            scn.MoveLocationToTable(scn.GetLSCard("card"));
            scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("trooper"));
            scn.SkipToLSTurn(Phase.CONTROL);
            force(scn, LS, possible ? 1 : 0);
            scn.SkipToPhase(Phase.DEPLOY);
        });
        check();
    }
}
