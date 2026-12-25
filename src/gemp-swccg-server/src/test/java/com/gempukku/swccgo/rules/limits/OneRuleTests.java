package com.gempukku.swccgo.rules.limits;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.AddsBattleDestinyModifier;
import org.junit.Test;

import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.offered;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.stepUntil;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.zone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Advanced Rulebook, "The One Rule": a card on table that allows a singular action ("one", "a", "an") during a time frame
 * (a turn, a phase, a battle) allows it once in that time frame. Cards whose action answers something that may happen more
 * than once in the time frame.
 */
public class OneRuleTests {
    private static final String LS = VirtualTableScenario.LS;
    private static final String DS = VirtualTableScenario.DS;

    /** Uses the action each time it is offered until the end; returns how often that was. */
    private static int uses(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        int uses = 0;
        for (int i = 0; i < 20 && !end.getAsBoolean(); ++i) {
            stepUntil(scn, () -> offered(scn, player, card, text) || end.getAsBoolean());
            if (!end.getAsBoolean()) {
                if (player.equals(DS)) scn.DSUseCardAction(card, text);
                else scn.LSUseCardAction(card, text);
                chooseFirstCard(scn, player);
                uses++;
            }
        }
        assertTrue(end.getAsBoolean());
        return uses;
    }

    /** Chooses a card where the action asks for one that it needs (choosing none would cancel the action). */
    private static void chooseFirstCard(VirtualTableScenario scn, String player) {
        var decision = scn.GetAwaitingDecision(player);
        if (decision != null && decision.getText().contains("to cancel"))
            scn.PlayerDecided(player, scn.GetADParamAsList(player, "cardId").getFirst());
    }

    private static void addBattleDestiny(VirtualTableScenario scn, PhysicalCardImpl card) {
        scn.ApplyAdHocModifier(new AddsBattleDestinyModifier(card, 1));
    }

    @Test
    public void ADestinyJustDrawnDuringBattleIsRedrawnOncePerBattle() {
        for (String[] card : new String[][]{
                {"1105_49", "Lose destiny card"}, {"1220_47", "Lose destiny card"},
                {"1220_39", "Take Imperial into hand"}, {"201_30o", "Take destiny card into hand"},
                {"701_201030", "Take destiny card into hand"}}) {
            var scn = scenario("L:luke=1_19", "L:leia=1_17", "D:effect=" + card[0], "D:vader=1_168", "D:tarkin=1_179",
                    "D:a=1_194", "D:b=1_194", "D:c=1_194", "D:d=1_194");
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("effect"));
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("tarkin"), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
            addBattleDestiny(scn, scn.GetDSCard("vader"));
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            // every destiny is an Imperial
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("a"), scn.GetDSCard("b"), scn.GetDSCard("c"), scn.GetDSCard("d"));
            assertEquals(card[0], 1, uses(scn, DS, scn.GetDSCard("effect"), card[1], () -> !scn.IsActiveBattle()));
        }
    }

    @Test
    public void VaderUsesOneInterruptInsteadOfADestinyPerBattle() {
        for (String id : new String[]{"1110_12", "1210_27"}) {
            var scn = scenario("L:luke=1_19", "L:leia=1_17", "D:vader=" + id, "D:a=1_244", "D:b=1_244");
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
            scn.MoveCardsToDSHand(scn.GetDSCard("a"), scn.GetDSCard("b"));
            addBattleDestiny(scn, scn.GetDSCard("vader"));
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSInitiateBattle(site);
            assertEquals(id, 1, uses(scn, DS, scn.GetDSCard("vader"), "Substitute destiny", () -> !scn.IsActiveBattle()));
        }
    }

    @Test
    public void TwoBattleDestinyAreDrawnInsteadOfOneOncePerBattle() {
        for (String id : new String[]{"1261_109", "201_20o", "1291_36", "1113_8", "1250_43"}) {
            boolean pilot = id.equals("1113_8") || id.equals("1250_43");
            var scn = scenario("L:card=" + id, "L:other=3_69", "L:ship=12_92", "L:luke=1_19", "L:system=1_127",
                    "D:vader=1_168", "D:devastator=1_301");
            var card = scn.GetLSCard("card");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            var place = pilot ? scn.GetLSCard("system") : site;
            if (pilot) {
                scn.MoveLocationToTable(place);
                scn.MoveCardsToLocation(place, scn.GetLSCard("ship"), scn.GetDSCard("devastator"));
                scn.BoardAsPilot(scn.GetLSCard("ship"), card);
            } else {
                scn.MoveCardsToLocation(place, card, scn.GetLSCard("other"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            }
            addBattleDestiny(scn, card);
            addBattleDestiny(scn, card);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(4);
            scn.SkipToPhase(Phase.BATTLE);
            scn.LSInitiateBattle(place);
            assertEquals(id, 1, uses(scn, LS, card, "Draw two battle destiny", () -> !scn.IsActiveBattle()));
        }
    }

    @Test
    public void ChewbaccaRestoresTheForfeitOfOneJustHitCharacterPerBattle() {
        for (String id : new String[]{"1281_26", "2281_26"}) {
            var scn = scenario("L:chewie=" + id, "L:a=1_28", "L:b=1_28",
                    "D:vader=1_168", "D:saber=1_324", "D:mara=110_10", "D:marasaber=1281_25");
            var chewie = scn.GetLSCard("chewie");
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, chewie, scn.GetLSCard("a"), scn.GetLSCard("b"), scn.GetDSCard("vader"), scn.GetDSCard("mara"));
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
            scn.AttachCardsTo(scn.GetDSCard("mara"), scn.GetDSCard("marasaber"));
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.EnsureDSForcePile(6);
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            int restored = 0;
            for (String[] shot : new String[][]{{"saber", "a"}, {"marasaber", "b"}}) {
                var target = scn.GetLSCard(shot[1]);
                scn.PrepareDSDestiny(6);
                scn.PrepareDSDestiny(6);
                scn.DSUseCardAction(scn.GetDSCard(shot[0]));
                scn.DSChooseCard(target);
                stepUntil(scn, () -> offered(scn, LS, chewie, "Restore") || scn.AwaitingLSWeaponsSegmentActions());
                assertTrue(target.isHit());
                assertEquals(0, scn.GetForfeit(target));
                if (offered(scn, LS, chewie, "Restore")) {
                    scn.LSUseCardAction(chewie, "Restore");
                    chooseFirstCard(scn, LS);
                    restored++;
                    stepUntil(scn, scn::AwaitingLSWeaponsSegmentActions);
                    assertEquals(target.getBlueprint().getForfeit(), scn.GetForfeit(target), scn.epsilon);
                }
                scn.LSPass();
            }
            assertEquals(id, 1, restored);
        }
    }

    @Test
    public void AWeaponIsDeployedOnOneJustDeployedStarshipPerDeployPhase() {
        for (String id : new String[]{"1230_35", "1109_39", "1230_94", "1109_19"}) {
            boolean dark = id.equals("1230_35") || id.equals("1109_39");
            String side = dark ? "D:" : "L:";
            String ship = dark ? "1_304" : "1_146";
            String weapon = dark ? "2_158" : "1_158";
            var scn = scenario("L:system=1_127", side + "effect=" + id, side + "ship1=" + ship, side + "ship2=" + ship,
                    side + "weapon1=" + weapon, side + "weapon2=" + weapon, dark ? "L:x=1_28" : "D:x=1_194");
            String player = dark ? DS : LS;
            var effect = card(scn, dark, "effect");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("system"));
            if (dark) scn.MoveCardsToDSSideOfTable(effect);
            else scn.MoveCardsToLSSideOfTable(effect);
            if (dark) scn.MoveCardsToDSHand(card(scn, true, "ship1"), card(scn, true, "ship2"));
            else scn.MoveCardsToLSHand(card(scn, false, "ship1"), card(scn, false, "ship2"));
            scn.SkipToNextTurn(player);
            scn.SkipToPhase(Phase.CONTROL);
            scn.EnsureForcePile(player, 12);
            scn.SkipToPhase(Phase.DEPLOY);
            int uses = 0;
            for (int turn = 1; turn <= 2; ++turn) {
                var starship = card(scn, dark, "ship" + turn);
                if (dark) scn.DSDeployCard(starship);
                else scn.LSDeployCard(starship);
                scn.ChooseCards(player, scn.GetLSCard("system"));
                String opponent = dark ? LS : DS;
                uses += uses(scn, player, effect, "Deploy a weapon", () -> starship.getZone() == Zone.AT_LOCATION
                        && scn.GetDecidingPlayer().equals(opponent)
                        && scn.GetAwaitingDecision(opponent).getText().contains("Deploy action"));
                scn.PlayerPass(opponent);
            }
            assertEquals(id, 1, uses);
        }
    }

    private static PhysicalCardImpl card(VirtualTableScenario scn, boolean dark, String name) {
        return dark ? scn.GetDSCard(name) : scn.GetLSCard(name);
    }

    @Test
    public void WhereAreYouTakingThemPlacesOneInterruptInLostPilePerControlPhase() {
        for (String id : new String[]{"1272_7", "2272_7"}) {
            var scn = scenario("L:x=1_28", "D:effect=" + id, "D:a=1_262", "D:b=1_262");
            var effect = scn.GetDSCard("effect");
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(effect);
            scn.MoveCardsToDSHand(scn.GetDSCard("a"), scn.GetDSCard("b"));
            scn.SkipToDSTurn(Phase.CONTROL);
            int uses = 0;
            for (String name : new String[]{"a", "b"}) {
                var interrupt = scn.GetDSCard(name);
                scn.DSPlayCard(interrupt);
                uses += uses(scn, DS, effect, "Coruscant?", scn::AwaitingLSControlPhaseActions);
                assertEquals(id, name.equals("a") ? Zone.LOST_PILE : Zone.USED_PILE, zone(interrupt));
                scn.LSPass();
            }
            assertEquals(id, 1, uses);
        }
    }

    /** "May use 3 Force to peek at opponent's hand or place a Political Effect": one of the two, once. */
    @Test
    public void PeekingAtOpponentsHandOrPlacingAPoliticalEffectIsOneActionPerMovePhase() {
        for (String id : new String[]{"1103_20", "1210_138", "1103_34", "1210_37"}) {
            for (String first : new String[]{"Peek", "Political Effect"}) {
                boolean dark = id.equals("1103_34") || id.equals("1210_37");
                var scn = scenario((dark ? "D:" : "L:") + "effect=" + id, "L:lx=1_28", "D:dx=1_194",
                        dark ? "L:a=12_40" : "D:a=12_127", dark ? "L:b=12_43" : "D:b=12_137");
                String player = dark ? DS : LS;
                String opponent = dark ? LS : DS;
                var effect = card(scn, dark, "effect");
                scn.StartGame();
                if (dark) {
                    scn.MoveCardsToDSSideOfTable(effect);
                    scn.MoveCardsToLSSideOfTable(scn.GetLSCard("a"), scn.GetLSCard("b"));
                    scn.MoveCardsToLSHand(scn.GetLSCard("lx"));
                } else {
                    scn.MoveCardsToLSSideOfTable(effect);
                    scn.MoveCardsToDSSideOfTable(scn.GetDSCard("a"), scn.GetDSCard("b"));
                    scn.MoveCardsToDSHand(scn.GetDSCard("dx"));
                }
                scn.EnsureForcePile(player, 9);
                scn.SkipToNextTurn(opponent);
                scn.SkipToPhase(Phase.MOVE);
                scn.PlayerPass(opponent);
                assertTrue(id, offered(scn, player, effect, "Peek") && offered(scn, player, effect, "Political Effect"));
                if (dark) scn.DSUseCardAction(effect, first);
                else scn.LSUseCardAction(effect, first);
                stepUntil(scn, () -> scn.GetDecidingPlayer().equals(opponent) && scn.GetAwaitingDecision(opponent).getText().contains("Move action"));
                scn.PlayerPass(opponent);
                assertEquals(id, false, offered(scn, player, effect, "Peek") || offered(scn, player, effect, "Political Effect"));
            }
        }
    }

    /** Ruling for this card in the Advanced Rulebook: "may defuse any number of mines per turn". It goes before the general rule. */
    @Test
    public void LinV8KAndLinV8MDefuseAnyNumberOfMinesPerTurn() {
        for (String id : new String[]{"1_18", "1_18o", "1_186", "1_186o"}) {
            boolean dark = id.startsWith("1_186");
            var scn = scenario((dark ? "D:" : "L:") + "lin=" + id, "L:a=1_162", "L:b=1_162", "D:c=1_322", "D:d=1_322");
            String player = dark ? DS : LS;
            var lin = card(scn, dark, "lin");
            var site = scn.GetDSStartingLocation();
            var mines = dark ? new PhysicalCardImpl[]{scn.GetLSCard("a"), scn.GetLSCard("b")} : new PhysicalCardImpl[]{scn.GetDSCard("c"), scn.GetDSCard("d")};
            scn.StartGame();
            scn.MoveCardsToLocation(site, lin);
            scn.SkipToNextTurn(player);
            scn.EnsureForcePile(player, 2);
            scn.MoveCardsToLocation(site, mines);
            scn.SkipToPhase(Phase.CONTROL);
            for (var mine : mines) {
                assertTrue(id, offered(scn, player, lin, "'Defuse' mine"));
                if (dark) scn.DSUseCardAction(lin, "'Defuse' mine");
                else scn.LSUseCardAction(lin, "'Defuse' mine");
                scn.PlayerDecided(player, String.valueOf(mine.getCardId()));
                String opponent = dark ? LS : DS;
                stepUntil(scn, () -> scn.GetDecidingPlayer().equals(opponent) && scn.GetAwaitingDecision(opponent).getText().contains("Control action"));
                assertEquals(id, Zone.LOST_PILE, zone(mine));
                scn.PlayerPass(opponent);
            }
        }
    }

    @Test
    public void BrightHopeCancelsOneBattleDestinyPerBattle() {
        var scn = scenario("L:hope=1106_5o", "L:corvette=1_140", "L:system=1_127", "D:devastator=1_301", "D:vader=1_168");
        var system = scn.GetLSCard("system");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetLSCard("hope"), scn.GetLSCard("corvette"), scn.GetDSCard("devastator"));
        scn.BoardAsPilot(scn.GetDSCard("devastator"), scn.GetDSCard("vader"));
        addBattleDestiny(scn, scn.GetDSCard("vader"));
        addBattleDestiny(scn, scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        assertEquals(1, uses(scn, LS, scn.GetLSCard("hope"), "Cancel battle destiny", () -> !scn.IsActiveBattle()));
    }
}
