package com.gempukku.swccgo.cards.set2261.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import com.gempukku.swccgo.logic.effects.ReleaseCaptiveEffect;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static org.junit.Assert.assertTrue;

/** Jabba's Prize original version of 1261_67. */
public class Card_2261_067_Tests {
    private VirtualTableScenario fixture(boolean darkStartsPrize) { return fixture(darkStartsPrize, true); }

    private VirtualTableScenario fixture(boolean darkStartsPrize, boolean startingEffect) {
        var light = new HashMap<>(Map.of("maintenance", "13_21", "regularFalcon", "1_143",
                "space", "6_87", "effect", "13_5", "lsPresence", "1_146", "pilot", "1_19", "falconPilot", "1_11"));
        if (!startingEffect) light.remove("effect");
        StartingSetup darkStart = darkStartsPrize ? new StartingSetup() {
            @Override public HashMap<String, String> Cards() {
                return new HashMap<>(Map.of("cct", "7_296", "chamber", "5_166", "console", "5_107",
                        "tower", "5_172", "darkPrize", "10_42"));
            }
            @Override public void Setup(VirtualTableScenario scn) {
                for (int i = 0; i < 20 && scn.GetCurrentDecision() != null; i++) {
                    var prompt = scn.GetCurrentDecision().getText();
                    if (prompt.contains("On which side of")) scn.DSChooseOption("Left");
                    else if (prompt.startsWith("Choose a location to deploy")) scn.DSChooseCard(scn.GetDSCard("chamber"));
                    else if (prompt.contains("Choose Carbonite Chamber Console")) scn.DSChooseCard(scn.GetDSCard("console"));
                    else if (prompt.contains("Choose Carbonite Chamber to deploy")) scn.DSChooseCard(scn.GetDSCard("chamber"));
                    else if (prompt.contains("Choose Security Tower to deploy")) scn.DSChooseCard(scn.GetDSCard("tower"));
                    else if (prompt.contains("Choose Jabba's Prize to deploy")) scn.DSChooseCard(scn.GetDSCard("darkPrize"));
                    else if (prompt.startsWith("Verify ") || prompt.toLowerCase().contains("optional response")) {
                        scn.PlayerPass(scn.GetDecidingPlayer());
                    } else break;
                }
            }
        } : StartingSetup.DefaultDSGroundLocation;
        var outside = new StartingSetup() {
            @Override public HashMap<String, String> Cards() { return new HashMap<>(Map.of("prize", "2261_67")); }
            @Override public void Setup(VirtualTableScenario scn) {}
        };
        return new VirtualTableScenario(light, new HashMap<>(Map.of("spacePresence", "1_299", "darkPilot", "1_173", "vader", "1_168", "audience", "6_162")), 40, 40, darkStartsPrize ? StartingSetup.DefaultLSGroundLocation : StartingSetup.DefaultLSSpaceSystem,
                darkStart, StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                outside, StartingSetup.NoDSShields, "legacy");
    }

    @Test public void JabbasPrizeLightJabbasPrizeHasOnePlayableFaceAndExactPrintedIdentity() {
        var scn = fixture(false); var b = scn.GetLSCard("prize").getBlueprint();
        assertEquals(Title.Jabbas_Prize, b.getTitle()); assertEquals(Side.LIGHT, b.getSide());
        assertEquals(0, b.getDestiny(), scn.epsilon); assertEquals(0, b.getAbility(), scn.epsilon);
        assertEquals(0, b.getPower(), scn.epsilon); assertEquals(0, b.getDeployCost(), scn.epsilon);
        assertEquals(0, b.getForfeit(), scn.epsilon); assertEquals(Uniqueness.UNIQUE, b.getUniqueness());
        assertTrue(b.hasVirtualSuffix()); assertFalse(scn.GetLSCard("prize").isDoubleSided());
        assertTrue(b.isDoesNotCountTowardDeckLimit()); assertTrue(b.isMayNotBePlacedInReserveDeck());
        assertEquals(Rarity.V, b.getRarity()); assertEquals(ExpansionSet.VIRTUAL_BLOCK_6_1, b.getExpansionSet());
        scn.BlueprintCardTypeCheck(b, new ArrayList<>(List.of(CardType.REBEL)));
        scn.BlueprintPersonaCheck(b, new ArrayList<>(List.of(Persona.CORRAN_HORN)));
        scn.BlueprintIconCheck(b, new ArrayList<>(List.of(Icon.REBEL, Icon.REFLECTIONS_II, Icon.LEGACY_BLOCK_6)));
        scn.BlueprintKeywordCheck(b, new ArrayList<>());
        assertFalse(Filters.Corran_Horn.accepts(scn.game(), scn.GetLSCard("prize")));
    }

    @Test public void JabbasPrizePrizeIsOutOfPlayWithoutTheOpponentFrozenPrizeAndFalconRestrictionPersists() {
        var scn = fixture(false); scn.StartGame(); var prize = scn.GetLSCard("prize");
        assertEquals(scn.GetCurrentDecision().getText(), Zone.OUT_OF_PLAY, prize.getZone());
        assertFalse(Filters.Corran_Horn.accepts(scn.game(), prize));
        var space = scn.GetLSStartingLocation(); var normal = scn.GetLSCard("regularFalcon"); var maintenance = scn.GetLSCard("maintenance");
        scn.MoveCardsToLocation(space, scn.GetDSCard("spacePresence"), scn.GetLSCard("lsPresence"));
        scn.BoardAsPilot(scn.GetLSCard("lsPresence"), scn.GetLSCard("pilot"));
        scn.BoardAsPilot(scn.GetDSCard("spacePresence"), scn.GetDSCard("darkPilot"));
        scn.MoveCardsToLSHand(normal, maintenance, scn.GetLSCard("falconPilot"));
        scn.LSActivateForceCheat(12); scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.GetCurrentDecision().getText() + " " + scn.GetLSAvailableActions(), scn.LSDeployAvailable(normal));
        assertFalse(scn.LSDeployAvailable(maintenance));
    }

    @Test public void JabbasPrizeReplacesActualDarkJabbasPrizeAtCarbonChamberTestingSetup() {
        var scn = fixture(true); scn.StartGame();
        var prize = scn.GetLSCard("prize");
        assertTrue(Filters.imprisonedIn(scn.GetDSCard("tower")).accepts(scn.game(), prize));
        assertTrue(Filters.frozenCaptive.accepts(scn.game(), prize));
        assertTrue(Filters.Corran_Horn.accepts(scn.game(), prize));
        assertEquals(Zone.OUT_OF_PLAY, scn.GetDSCard("darkPrize").getZone());
    }
    private void leavesTable(boolean release) {
        var scn = fixture(true); scn.StartGame();
        var prize = scn.GetLSCard("prize");
        assertTrue(Filters.frozenCaptive.accepts(scn.game(), prize));
        scn.SkipToLSTurn(Phase.DEPLOY);
        var site = scn.GetLSStartingLocation();
        var action = new TopLevelGameTextAction(site, scn.LS, site.getCardId());
        if (release) action.appendEffect(new ReleaseCaptiveEffect(action, prize));
        else action.appendEffect(new LoseCardFromTableEffect(action, prize));
        scn.carryOutEffectInPhaseActionByPlayer(scn.LS, action);
        scn.PassAllResponses();
        assertEquals(Zone.OUT_OF_PLAY, prize.getZone());
        assertFalse(Filters.Corran_Horn.accepts(scn.game(), prize));
        assertFalse(scn.GetLSLostPile().contains(prize));
    }

    @Test public void JabbasPrizeNativeReleasePlacesPrizeOutOfPlayInsteadOfKeepingCorran() { leavesTable(true); }
    @Test public void JabbasPrizeNativeLossPlacesTheCaptiveOutOfPlayInsteadOfInLostPile() { leavesTable(false); }

    private void audienceBattle(boolean atAudience) {
        var scn = fixture(true); scn.StartGame();
        var prize = scn.GetLSCard("prize"); var audience = scn.GetDSCard("audience");
        scn.MoveLocationToTable(audience);
        scn.gameState().imprisonCharacter(scn.game(), prize, audience);
        assertTrue(Filters.imprisonedIn(audience).accepts(scn.game(), prize));
        assertTrue(Filters.frozenCaptive.accepts(scn.game(), prize));
        var site = atAudience ? audience : scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("pilot"), scn.GetDSCard("vader"));
        scn.LSActivateForceCheat(8); scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PrepareLSDestiny(3); scn.PrepareDSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(3, scn.GetLSTotalDestiny());
        assertEquals(atAudience ? 5 : 4, scn.GetDSTotalDestiny());
    }

    @Test public void JabbasPrizeCaptiveAddsOneToTheOpponentsActualAudienceChamberBattleDraw() { audienceBattle(true); }
    @Test public void JabbasPrizeCaptiveDoesNotAddToAnActualBattleDrawAtADifferentSite() { audienceBattle(false); }
    @Test public void JabbasPrizeRealStartingEffectPubliclyRevealsTheLightPrize() {
        var scn = fixture(false); scn.StartGame();
        assertTrue(scn.IsCardActive(scn.GetLSCard("effect")));
        assertTrue(scn.gameState().getLastMessages().toString(), scn.gameState().getLastMessages().stream()
                .anyMatch(msg -> msg.contains("reveals") && msg.contains("2261_67")));
        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("prize").getZone());
    }

    @Test public void JabbasPrizeWithoutAStartingEffectThereIsNoPrizeReveal() {
        var scn = fixture(false, false); scn.StartGame();
        assertFalse(scn.gameState().getLastMessages().stream()
                .anyMatch(msg -> msg.contains("reveals") && msg.contains("2261_67")));
        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("prize").getZone());
    }

    private int offeredMax = -1;

    /** Light starts N copies of A Close Race outside the deck with the 13_5 Starting Effect (up to 10 shields). */
    private VirtualTableScenario capacityFixture(boolean withPrize, int shields) {
        var light = new HashMap<>(Map.of("effect", "13_5"));
        var outside = new StartingSetup() {
            @Override public HashMap<String, String> Cards() {
                var cards = new HashMap<String, String>();
                if (withPrize) cards.put("prize", "2261_67");
                for (int i = 0; i < shields; i++) cards.put("shield" + i, "13_1");
                return cards;
            }
            @Override public void Setup(VirtualTableScenario scn) {
                //: a pool bigger than the Starting Effect takes is legal; the player picks up to its number
                var d = scn.LSGetDecision();
                if (d != null && d.getText().contains("to stack under")) {
                    offeredMax = Integer.parseInt(scn.LSGetADParamAsList("max").getFirst());
                    var chosen = new com.gempukku.swccgo.game.PhysicalCardImpl[offeredMax];
                    for (int i = 0; i < offeredMax; i++) chosen[i] = scn.GetLSCard("shield" + i);
                    scn.LSChooseCards(chosen);
                }
            }
        };
        return new VirtualTableScenario(light, new HashMap<>(), 40, 40, StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation, StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                outside, StartingSetup.NoDSShields, "legacy");
    }

    private int stackedUnderEffect(VirtualTableScenario scn) {
        var effect = scn.GetLSCard("effect");
        assertTrue(scn.IsCardActive(effect));
        return scn.GetStackedCards(effect).size();
    }

    @Test public void JabbasPrizePrizeSubtractsOneFromTheCardsStartedUnderTheStartingEffect() {
        var scn = capacityFixture(true, 9); scn.StartGame();
        assertEquals(9, stackedUnderEffect(scn));
        assertFalse(scn.GetStackedCards(scn.GetLSCard("effect")).contains(scn.GetLSCard("prize")));
    }

    @Test public void JabbasPrizeWithThePrizeTenShieldsOfferAChoiceOfNine() {
        var scn = capacityFixture(true, 10); scn.StartGame();
        assertEquals(9, offeredMax);
        assertEquals(9, stackedUnderEffect(scn));
    }

    @Test public void JabbasPrizeWithoutThePrizeTheStartingEffectStillHoldsTen() {
        var scn = capacityFixture(false, 10); scn.StartGame();
        assertEquals(10, stackedUnderEffect(scn));
    }

    @Test public void JabbasPrizePrizeDeclaresAStartingEffectCapacityReductionOfOne() {
        assertEquals(1, capacityFixture(true, 0).GetLSCard("prize").getBlueprint().getStartingEffectCapacityReduction());
    }


    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(new HashMap<>(Map.of("v", "2261_67", "current", "1261_67")), new HashMap<>(Map.of()),
                10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void JabbasPrizeIdentityAndVersionInfo() {
        var scn = scenario();
        assertLegacyVersion(scn.GetLSCard("v").getBlueprint(), scn.GetLSCard("current").getBlueprint(), "1261_67", "",
                LocalDate.of(2009, 9, 4), LocalDate.of(2012, 7, 21),
                "Jabba's Prize is a Light Side card and does not count towards your deck limit (but subtracts one from the number of cards you may place under your Starting Effect). Reveal to opponent when deploying your Starting Effect. For remainder of game, you may not deploy [Maintenance] Falcon. Deploys only at start of game if Jabba's Prize is at Security Tower (replaces opponent's Jabba's Prize imprisoned in Security Tower); otherwise place out of play. May not be placed in Reserve Deck. Jabba's Prize is a persona of Corran Horn only while on table. If Jabba's Prize was just released or leaves table, place it out of play. While Jabba's Prize is at Audience Chamber, opponent's battle destiny draws there are +1.");
    }
}
