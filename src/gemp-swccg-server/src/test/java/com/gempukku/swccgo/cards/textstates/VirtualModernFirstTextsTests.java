package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.cards.ModernTextStateSupport;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.GameUtils;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.PlaceCardOutOfPlayFromOffTableEffect;
import com.gempukku.swccgo.logic.effects.PlaceCardOutOfPlayFromTableEffect;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.stream.IntStream;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** First published texts of Virtual Modern cards that play differently from the current card (swccg-guild/work#257). */
public class VirtualModernFirstTextsTests extends ModernTextStateSupport {
    @Test
    public void FirstTextsAreTheSameCardsWithTheirOwnWords() {
        identity("200_15o", "Printed", "[Pilot] 2. For each of opponent's non-battleground locations on table, your Force generation is +1. Your leaders are deploy -2 to same site. Once per game, may [upload] an Immediate Effect.",
                Icon.ALIEN, Icon.PILOT, Icon.SPECIAL_EDITION, Icon.VIRTUAL_SET_0);
        identity("200_42o", "Printed", "Deploy on table. If your character in battle is about to be lost before the damage segment, it is instead lost at end of battle (if forfeited, forfeit for 0). Non-Jedi, non-[Permanent Weapon] characters may not have their deploy cost modified by Bad Feeling Have I. (Immune to Alter.)",
                Icon.EFFECT, Icon.VIRTUAL_SET_0);
        identity("200_78o", "Printed", "[Pilot] 3. While aboard a starship, it is immune to attrition < 5. During battle at same system (twice if with a Black Squadron pilot), may cumulatively subtract 2 from a just drawn destiny. Immune to attrition < 5.",
                Icon.IMPERIAL, Icon.PILOT, Icon.WARRIOR, Icon.VIRTUAL_SET_0);
        identity("200_127o", "Printed", "May add 1 pilot. During your deploy phase, may [upload] one Pride Of The Empire. All Wings Report In and Organized Attack are canceled. While DS-61-2 piloting, immune to attrition < 5.",
                Icon.STARSHIP, Icon.VIRTUAL_SET_0);
        identity("214_7o", "Printed", "[Pilot] 2. While piloting Bestoon Legacy, it is immune to attrition < 5. While [Episode VII] Emperor on table, your total power here is +3. If opponent's character was just placed out of play, opponent loses 1 Force.",
                Icon.SITH, Icon.PILOT, Icon.WARRIOR, Icon.EPISODE_VII, Icon.VIRTUAL_SET_14);
        for (String[] shields : new String[][]{{"200_35o", "Uncertain Is The Future"}, {"200_110o", "Recoil In Fear"}})
            identity(shields[0], "Printed", "Deploy on table with up to 15 cards from outside your deck face-down under here. Four times per game, may play a Defensive Shield from here (as if from hand). Unless canceling your Interrupt, opponent may not play " + shields[1] + " until the end of your first turn.",
                    Icon.EFFECT, Icon.DAGOBAH, Icon.VIRTUAL_SET_0);
    }

    @Test
    public void HarcSeffFirstTextMakesYourLeadersDeployMinusTwoToSameSite() {
        for (String id : List.of("200_15o", "200_15")) {
            // Leia (leader) and Luke (no leader); at another site nothing changes
            var scn = table(cards("harc=" + id, "leia=1_17", "luke=1_19", "cantina=1_128"), cards());
            scn.MoveLocationToTable(scn.GetLSCard("cantina"));
            var site = scn.GetLSStartingLocation();
            var leia = scn.GetLSCard("leia");
            var luke = scn.GetLSCard("luke");
            assertTrue(leia.getBlueprint().hasKeyword(Keyword.LEADER));
            assertFalse(luke.getBlueprint().hasKeyword(Keyword.LEADER));
            float leiaBefore = deployCost(scn, leia, site);
            float lukeBefore = deployCost(scn, luke, site);
            float elsewhere = deployCost(scn, leia, scn.GetLSCard("cantina"));
            scn.MoveCardsToLocation(site, scn.GetLSCard("harc"));
            assertEquals(leiaBefore - (id.equals("200_15o") ? 2 : 0), deployCost(scn, leia, site), E);
            assertEquals(lukeBefore, deployCost(scn, luke, site), E);
            assertEquals(elsewhere, deployCost(scn, leia, scn.GetLSCard("cantina")), E);
        }
    }

    @Test
    public void KlorslugFirstTextStopsBadFeelingHaveIForNonJedi() {
        for (String id : List.of("200_42o", "200_42")) {
            var scn = table(cards("slug=" + id, "luke=1_19", "obiwan=1_21"), cards("bfhi=4_116"));
            var site = scn.GetLSStartingLocation();
            float luke = deployCost(scn, scn.GetLSCard("luke"), site);
            float obiwan = deployCost(scn, scn.GetLSCard("obiwan"), site);
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("slug"));
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bfhi"));
            assertEquals(luke + (id.equals("200_42o") ? 0 : 2), deployCost(scn, scn.GetLSCard("luke"), site), E);
            assertEquals(obiwan + 2, deployCost(scn, scn.GetLSCard("obiwan"), site), E);
        }
    }

    @Test
    public void KlorslugFirstTextDoesNotSaveAStarfighter() {
        for (String id : List.of("200_42o", "200_42")) {
            var scn = table(cards("slug=" + id, "xwing=1_146", "kessel=1_126"), cards("tie=9_175", "cannon=7_324"));
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("slug"));
            scn.MoveLocationToTable(scn.GetLSCard("kessel"));
            scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
            scn.AttachCardsTo(scn.GetDSCard("tie"), scn.GetDSCard("cannon"));
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.EnsureDSForcePile(6);
            scn.PrepareDSDestiny(5);
            scn.DSInitiateBattle(scn.GetLSCard("kessel"));
            scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
            scn.DSChooseCard(scn.GetLSCard("xwing"));
            scn.DSDecided(3); // X
            scn.PassAllResponses();
            assertInZone(id.equals("200_42o") ? Zone.LOST_PILE : Zone.AT_LOCATION, scn.GetLSCard("xwing"));
        }
    }

    private int timesVaderSubtracts(String id) {
        var scn = table(cards("black1=211_28", "poe=204_8", "falcon=1_143"), cards("vader=" + id, "destroyer=1_302", "dantooine=1_282"));
        var system = scn.GetDSCard("dantooine");
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, scn.GetDSCard("destroyer"), scn.GetLSCard("black1"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
        scn.BoardAsPilot(scn.GetLSCard("black1"), scn.GetLSCard("poe"));
        stepTo(scn, DS, Phase.BATTLE);
        scn.DSInitiateBattle(system);
        int uses = 0;
        for (int i = 0; i < 80 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            if (offered(scn, DS, scn.GetDSCard("vader"), "Subtract 2")) {
                scn.DSUseCardAction(scn.GetDSCard("vader"), "Subtract 2");
                uses++;
            }
            else step(scn);
        }
        return uses;
    }

    @Test
    public void DarthVaderFirstTextCountsOpponentsBlackSquadronPilot() {
        assertEquals(2, timesVaderSubtracts("200_78o"));
        assertEquals(1, timesVaderSubtracts("200_78"));
    }

    /** Organized Attack in a battle at Dantooine while Black 2 is at Kessel. */
    private boolean canceledElsewhere(String id) {
        var scn = table(cards("attack=7_97", "xwing=1_146", "xwing2=1_146"), cards("black2=" + id, "pilot=1_174", "tie=1_304", "dantooine=1_282", "kessel=1_288"));
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("tie"), scn.GetLSCard("xwing"), scn.GetLSCard("xwing2"));
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetDSCard("black2"));
        scn.BoardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("pilot"));
        var attack = scn.GetLSCard("attack");
        scn.MoveCardsToLSHand(attack);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("dantooine"));
        passUntil(scn, LS, attack, "");
        int power = scn.GetPower(scn.GetLSCard("xwing"));
        scn.LSPlayCard(attack);
        for (int i = 0; i < 20 && !scn.GetLSUsedPile().contains(attack) && !scn.GetLSLostPile().contains(attack); i++) {
            if (mayChoose(scn, LS, scn.GetLSCard("xwing"))) scn.LSChooseCard(scn.GetLSCard("xwing"));
            else step(scn);
        }
        assertTrue(scn.GetLSUsedPile().contains(attack) || scn.GetLSLostPile().contains(attack));
        return scn.GetPower(scn.GetLSCard("xwing")) == power;
    }

    @Test
    public void Black2FirstTextCancelsInterruptsWithoutBeingInTheBattle() {
        assertTrue(canceledElsewhere("200_127o"));
        assertFalse(canceledElsewhere("200_127"));
    }

    private static StartingSetup shields(int count, int... numbers) {
        var map = new HashMap<String, String>();
        for (int i = 0; i < count; i++) map.put("s" + i, "13_" + numbers[i]);
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() { return map; }

            /** The Starting Effect asks which cards to stack if it may not take them all: take as many as allowed. */
            @Override
            public void Setup(VirtualTableScenario scn) {
                for (String player : List.of(DS, LS)) {
                    var decision = scn.GetAwaitingDecision(player);
                    if (decision == null || !decision.getText().contains("Choose cards to stack")) continue;
                    var parameters = scn.GetAwaitingDecisionParams(player);
                    scn.PlayerDecided(player, String.join(",", List.of(parameters.get("cardId")).subList(0, Integer.parseInt(parameters.get("max")[0]))));
                }
            }
        };
    }

    @Test
    public void OchiFirstTextDoesNotCountLostPile() {
        for (String id : List.of("214_7o", "214_7")) {
            for (boolean fromLostPile : new boolean[]{false, true}) {
                var scn = table(cards("luke=1_19"), cards("ochi=" + id, "vader=1_168"));
                var luke = scn.GetLSCard("luke");
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("ochi"));
                if (fromLostPile) scn.MoveCardsToTopOfOwnLostPile(luke);
                else scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
                scn.SkipToPhase(Phase.CONTROL);
                int life = scn.GetLSLifeForceRemaining();
                var action = new TopLevelGameTextAction(scn.GetDSCard("vader"), 1);
                scn.DSExecuteAdHocEffect(scn.GetDSCard("vader"), fromLostPile
                        ? new PlaceCardOutOfPlayFromOffTableEffect(action, luke) : new PlaceCardOutOfPlayFromTableEffect(action, luke));
                for (int i = 0; i < 8 && !scn.AwaitingDSControlPhaseActions() && !scn.AwaitingLSControlPhaseActions(); i++) step(scn);
                assertInZone(Zone.OUT_OF_PLAY, luke);
                assertEquals(fromLostPile && id.equals("214_7o") ? 0 : 1, life - scn.GetLSLifeForceRemaining());
            }
        }
    }

    @Test
    public void ViceAdmiralResdoxIsCaptainPeaveysFirstName() {
        var card = identity("208_37o", "Printed", "[Pilot] 3. Deploys -1 to Finalizer. While piloting Finalizer, it is immune to attrition < 8 (< 10 while with a Resistance character or [Resistance] starship).",
                Icon.FIRST_ORDER, Icon.EPISODE_VII, Icon.PILOT, Icon.VIRTUAL_SET_8);
        characterStats(card, 3, 2, 2, 5);
        assertEquals("Captain Peavey", card.getTitle());
        assertEquals("•Vice Admiral Resdox", "•" + GameUtils.getDisplayTitle(card));
        assertTrue(card.hasKeyword(Keyword.ADMIRAL));
        assertTrue(card.hasKeyword(Keyword.LEADER));
        assertFalse(card.hasKeyword(Keyword.CAPTAIN));
        assertFalse(LIBRARY.getSwccgoCardBlueprint("208_37").hasKeyword(Keyword.ADMIRAL));
    }

    @Test
    public void ViceAdmiralResdoxMayBeTakenByImperialCommandAndHelpsFinalizer() {
        var scn = table(cards(), cards("resdox=208_37o", "command=9_137", "other=1_194", "finalizer=204_54", "kessel=1_288"));
        PhysicalCardImpl resdox = scn.GetDSCard("resdox");
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetDSCard("kessel"), scn.GetDSCard("finalizer"));
        assertEquals("Finalizer", scn.GetDSCard("finalizer").getBlueprint().getTitle());
        assertEquals(2, querying(scn).getDeployCost(scn.gameState(), resdox, resdox, scn.GetDSCard("finalizer"), false, null, false, 0, null, false), E);
        scn.MoveCardsToDSHand(scn.GetDSCard("command"));
        stepTo(scn, DS, Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(resdox, scn.GetDSCard("other"));
        scn.DSPlayCard(scn.GetDSCard("command"), "Take");
        scn.PassAllResponses();
        assertTrue(mayChoose(scn, DS, resdox));
        assertFalse(mayChoose(scn, DS, scn.GetDSCard("other")));
        scn.DSChooseCard(resdox);
        scn.PassAllResponses();
        scn.BoardAsPilot(scn.GetDSCard("finalizer"), resdox);
        assertEquals(8, immunity(scn, scn.GetDSCard("finalizer")), E);
    }

    @Test
    public void KnowledgeAndDefenseFirstTextTakesAtMostFifteenCards() {
        int[] numbers = shieldNumbers(Side.DARK, 17);
        for (String id : List.of("200_110o", "200_110")) {
            var scn = new VirtualTableScenario(cards(), cards("card=" + id), 20, 20,
                    StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                    StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                    StartingSetup.NoLSShields, shields(17, numbers), VirtualTableScenario.Open);
            scn.StartGame();
            var card = scn.GetDSCard("card");
            assertTrue(scn.IsCardActive(card));
            assertEquals(id.equals("200_110o") ? 15 : 17, scn.GetStackedCards(card).size());
            scn.SkipToPhase(Phase.DEPLOY);
            assertTrue(scn.DSCardActionAvailable(card, "Play a card"));
        }
    }

    @Test
    public void AngerFearAggressionFirstTextTakesOneCardLessWithTheFirstJabbasPrize() {
        int[] numbers = shieldNumbers(Side.LIGHT, 16);
        for (String[] entry : new String[][]{{"200_35o", null, "15"}, {"200_35o", "701_16o", "14"}, {"200_35o", "701_16", "15"}, {"200_35", "701_16o", "16"}}) {
            var outside = shields(16, numbers);
            if (entry[1] != null) outside.Cards().put("prize", entry[1]);
            var scn = new VirtualTableScenario(cards("card=" + entry[0]), cards(), 20, 20,
                    StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                    StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                    outside, StartingSetup.NoDSShields, VirtualTableScenario.Open);
            scn.StartGame();
            assertTrue(scn.IsCardActive(scn.GetLSCard("card")));
            assertEquals(Integer.parseInt(entry[2]), scn.GetStackedCards(scn.GetLSCard("card")).size());
        }
    }

    /** Dark Side's second turn begins, with the Tatooine system (2 Light, 1 Dark Side Force icon) on table. */
    private VirtualTableScenario startOfTurn(String decree) {
        var scn = table(cards("system=1_127"), cards("decree=" + decree));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("decree"));
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSPass();
        scn.DSPass();
        return scn;
    }

    @Test
    public void ImperialDecreeFirstTextActivatesWithLightSideIconsAndHasNoBattleDestiny() {
        identity("200_108o", "Printed", "Deploy on table. At start of your turn, may lose 1 Force to activate this turn using [Light Side Force] instead of [Dark Side Force]. Whenever you lose Force (except from Force drains, battle damage, or your card), may reduce loss (to a minimum of 1) by the number of battlegrounds you occupy. (Immune to Alter.)",
                Icon.EFFECT, Icon.CLOUD_CITY, Icon.VIRTUAL_SET_0);
        var scn = startOfTurn("200_108");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("decree"), "Activate using Light Side icons"));
        scn = startOfTurn("200_108o");
        scn.PassAllResponses();
        int normal = scn.DSActivateMaxForceAndPass();
        scn = startOfTurn("200_108o");
        scn.DSUseCardAction(scn.GetDSCard("decree"), "Activate using Light Side icons");
        scn.PassAllResponsesUntil("Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(normal + 1, scn.DSActivateMaxForceAndPass());
        for (String id : List.of("200_108o", "200_108")) {
            scn = table(cards("trooper=1_28"), cards("decree=" + id, "storm=1_194"));
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("decree"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"), scn.GetLSCard("trooper"));
            stepTo(scn, DS, Phase.BATTLE);
            var decree = scn.GetDSCard("decree");
            var battle = scn;
            scn.DSInitiateBattle(scn.GetDSStartingLocation());
            assertEquals(id.equals("200_108"), offeredUntil(scn, DS, decree, "Place out of play", () -> !battle.IsActiveBattle() || battle.IsReachedDamageSegment()));
        }
    }

    /** Words that GEMP had differently from the current card image. */
    @Test
    public void CurrentCardsHaveTheWordsOfTheirImage() {
        for (String[] entry : new String[][]{
                {"200_105", "to a system within 3 parsecs"},
                {"201_10", "and/or [Theed Palace] leader"},
                {"204_19", "are in a battle together"},
                {"208_18", "Starfighter's game text (except"},
                {"209_45", "destiny + X > 8"},
                {"209_45", "'blown away' and"},
                {"209_46", "draws 2 battle destiny"},
                {"210_21", "-1 Force"},
                {"211_31", "with Executor there"},
                {"213_31", "exactly one [Dark Side Force]."},
                {"218_1", "(and if a moff in battle, your total battle destiny is +1)"},
                {"221_9", "If present at opponent's site, may add 1 to Force drain here."},
                {"221_61", "For remainder of turn, your clones are armor +2."},
                {"221_61", "add 1 to that destiny."},
                {"223_9", "[Special Edition] Bespin system."},
                {"223_9", "take any card into hand from Used Pile; reshuffle. [Immune to Alter.]"},
                {"223_22", "Cancel Path Of Least Resistance or Run Luke, Run! OR [Upload] [Set 0] Imperial Decree. OR"},
                {"223_22", "Plaza Corridor game text"},
                {"223_28", "Once during your turn, if C-3PO at a non-battleground, may"},
                {"223_28", "two cards of your Reserve"},
                {"223_37", "Once during your turn, if 4-LOM at a non-battleground, may"},
                {"223_37", "two cards of your Reserve"},
                {"223_33", "may add one destiny"},
                {"223_33", "Kazuda, Poe, or Rey"},
                {"223_43", "starship card (uses"},
                {"224_15", "During battle here or at same system as Ackbar, if you just played Critical Error Revealed, may retrieve 1 Force."},
                {"225_11", "character or vehicle. Draw destiny. Add 1 if at an [Episode VII] site. If total destiny +1 > defense value, target hit, its forfeit is cumulatively -3 and, if during battle, opponent's characters and vehicles there are cumulatively power -1."},
                {"225_26", "During battle at a site related to a system your dreadnaught or Star Destroyer occupies, add 1 to your total battle destiny. If you also control that system (or occupy it with Fulminatrix), add 2 instead"},
                {"225_31", "character about to be"},
                {"225_37", "If your [Skywalker] Epic"},
                {"225_37", "Once per turn, may relocate"},
                {"226_3", "three battlegrounds and"},
                {"226_6", "(limit +2)"},
                {"226_25", "a Tatooine site, or a docking bay,"},
                {"226_25", "with Grogu, a Jawa, or a landed starfighter"},
                {"227_11", "[Clone Army] system not"}}) {
            String text = LIBRARY.getSwccgoCardBlueprint(entry[0]).getGameText();
            assertTrue(entry[0] + ": " + text, text.contains(entry[1]));
        }
    }

    /** Numbers of that many Defensive Shields of Reflections III (13_x) of one side. */
    private static int[] shieldNumbers(Side side, int count) {
        return IntStream.rangeClosed(1, 120).filter(i -> {
            var card = LIBRARY.getSwccgoCardBlueprint("13_" + i);
            return card != null && card.getSide() == side && card.getCardCategory() == CardCategory.DEFENSIVE_SHIELD;
        }).limit(count).toArray();
    }
}
