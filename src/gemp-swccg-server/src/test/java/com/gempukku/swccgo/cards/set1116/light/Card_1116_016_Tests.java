package com.gempukku.swccgo.cards.set1116.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.*;

public class Card_1116_016_Tests {
    private static final String DRAW = "Draw from Reserve Deck for Wookiee sites";

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(new HashMap<>() {{
            put("forest", "1116_16"); put("haven", "1116_17"); put("wookiee", "7_50"); put("chewie", "2_3");
            put("luke", "1_19"); put("droid", "1_18"); put("other", "1_60");
            put("wookiee2", "7_50"); put("twin1", "1_28"); put("twin2", "1_28");
        }}, new HashMap<>() {{ put("trooper", "1_194"); put("mosep", "2_97"); put("monnok", "2_135"); put("dshand", "1_195"); }}, 35, 35,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void KashyyykSacredForestHasTwoIconsForEachSideAndForestKeyword() {
        var s = scenario(); var bp = s.GetLSCard("forest").getBlueprint();
        assertEquals("Kashyyyk: Sacred Forest", bp.getTitle()); assertFalse(bp.hasVirtualSuffix());
        assertEquals(Title.Kashyyyk, bp.getSystemName()); assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, bp.getExpansionSet()); assertEquals(CardSubtype.SITE, bp.getCardSubtype());
        s.BlueprintCardTypeCheck(bp, new ArrayList<>(List.of(CardType.LOCATION)));
        s.BlueprintIconCheck(bp, new ArrayList<>(List.of(Icon.LIGHT_FORCE, Icon.DARK_FORCE, Icon.EXTERIOR_SITE,
                Icon.PLANET, Icon.EPISODE_I, Icon.ENDOR)));
        s.BlueprintKeywordCheck(bp, new ArrayList<>(List.of(Keyword.FOREST)));
        assertEquals(2, bp.getIconCount(Icon.LIGHT_FORCE)); assertEquals(2, bp.getIconCount(Icon.DARK_FORCE));
    }

    private boolean offered(VirtualTableScenario s, String name) {
        return s.GetADParam(s.LS, "cardId") != null && s.GetADParam(s.LS, "actionText") != null
                && s.LSCardActionAvailable(s.GetLSCard("forest"), name);
    }

    private VirtualTableScenario drawSetup(boolean forestAbility, boolean mixedHaven) {
        var s = scenario(); s.StartGame();
        var forest = s.GetLSCard("forest"); var haven = s.GetLSCard("haven");
        s.MoveLocationToTable(forest); s.MoveLocationToTable(haven);
        if (forestAbility) s.MoveCardsToLocation(forest, s.GetLSCard("wookiee"));
        s.MoveCardsToLocation(forest, s.GetLSCard("droid"), s.GetDSCard("trooper"));
        s.MoveCardsToLocation(haven, s.GetLSCard("chewie"));
        s.MoveCardsToLocation(mixedHaven ? haven : s.GetLSStartingLocation(), s.GetLSCard("luke"));
        s.SkipToPhase(Phase.DRAW);
        assertFalse(offered(s, DRAW));
        s.MoveCardsToTopOfLSReserveDeck(s.GetLSCard("other"), s.GetLSCard("twin1"));
        for (int i = 0; i < 30 && !offered(s, DRAW)
                && !(s.GetCurrentPlayer().equals(s.LS) && s.GetCurrentPhase() == Phase.ACTIVATE); i++) {
            String prompt = s.GetCurrentDecision().getText();
            assertTrue(prompt, prompt.contains("action or Pass") || prompt.contains("Optional responses")
                    || prompt.contains("RECIRCULATED"));
            s.PlayerPass(s.GetDecidingPlayer());
        }
        return s;
    }

    @Test
    public void KashyyykSacredForestActualStartOfTurnDrawTakesTheTopTwoForTwoWookieeSites() {
        var s = drawSetup(true, false); var expected = s.GetLSReserveDeck().stream().limit(2).toList();
        int initial = s.GetLSHandCount(); assertTrue(offered(s, DRAW));
        s.LSUseCardAction(s.GetLSCard("forest"), DRAW); s.PassAllResponses();
        assertTrue(s.GetLSHand().containsAll(expected)); assertEquals(initial + 2, s.GetLSHandCount());
    }

    @Test
    public void KashyyykSacredForestOneMixedAbilitySiteLeavesOnlyOneDraw() {
        var s = drawSetup(true, true); var expected = s.GetTopOfLSReserveDeck();
        int initial = s.GetLSHandCount(); assertTrue(offered(s, DRAW));
        s.LSUseCardAction(s.GetLSCard("forest"), DRAW); s.PassAllResponses();
        assertTrue(s.GetLSHand().contains(expected)); assertEquals(initial + 1, s.GetLSHandCount());
    }

    @Test
    public void KashyyykSacredForestZeroAbilityAndMixedAbilitySitesDoNotOfferDraw() {
        var s = drawSetup(false, true);
        assertEquals(s.LS, s.GetCurrentPlayer()); assertFalse(offered(s, DRAW)); assertEquals(0, s.GetLSHandCount());
    }

    /** Dark side Force drains at the Forest; returns the scenario at Light's first "Choose Force to lose" decision. */
    private VirtualTableScenario dsDrainsAtForest(boolean lsHand, boolean mosep) {
        var s = scenario(); s.StartGame(); var forest = s.GetLSCard("forest");
        s.MoveLocationToTable(forest);
        s.MoveCardsToLocation(forest, s.GetDSCard("trooper"));
        if (mosep) s.MoveCardsToLocation(s.GetDSStartingLocation(), s.GetDSCard("mosep"));
        if (lsHand) s.MoveCardsToLSHand(s.GetLSCard("other"), s.GetLSCard("droid"));
        s.DSActivateForceCheat(2);
        s.SkipToDSTurn(Phase.CONTROL);
        s.DSForceDrainAt(forest);
        s.PassForceDrainStartResponses();
        assertTrue(s.LSDecisionAvailable("Choose Force to lose"));
        return s;
    }

    @Test
    public void KashyyykSacredForestDarkDrainLossHereMustComeFromLightsHand() {
        var s = dsDrainsAtForest(true, false);
        var other = s.GetLSCard("other"); var droid = s.GetLSCard("droid");
        assertTrue(s.LSHasCardChoicesAvailable(other, droid));
        assertFalse(s.LSHasCardChoiceAvailable(s.GetTopOfLSReserveDeck()));
        s.LSChooseCard(other); s.PassForceDrainPendingResponses();
        assertTrue(s.LSDecisionAvailable("Choose Force to lose"));
        assertFalse(s.LSHasCardChoiceAvailable(s.GetTopOfLSReserveDeck()));
        s.LSChooseCard(droid); s.PassForceDrainEndResponses();
        assertTrue(s.GetLSLostPile().containsAll(List.of(other, droid)));
        assertEquals(0, s.GetLSHandCount());
    }

    @Test
    public void KashyyykSacredForestEmptyHandFallsBackToNormalDrainLoss() {
        var s = dsDrainsAtForest(false, false);
        assertEquals(0, s.GetLSHandCount());
        var top = s.GetTopOfLSReserveDeck();
        assertTrue(s.LSHasCardChoiceAvailable(top));
        s.LSChooseCard(top);
        assertTrue(s.GetLSLostPile().contains(top));
    }

    @Test
    public void KashyyykSacredForestMosepOnTableLiftsTheHandRequirement() {
        var s = dsDrainsAtForest(true, true);
        var top = s.GetTopOfLSReserveDeck();
        assertTrue(s.LSHasCardChoiceAvailable(top));
        s.LSChooseCard(top);
        assertTrue(s.GetLSLostPile().contains(top));
    }

    @Test
    public void KashyyykSacredForestLightDrainHereDoesNotForceDarkToLoseFromHand() {
        var s = scenario(); s.StartGame(); var forest = s.GetLSCard("forest");
        s.MoveLocationToTable(forest);
        s.MoveCardsToLocation(forest, s.GetLSCard("wookiee"));
        s.MoveCardsToDSHand(s.GetDSCard("dshand"));
        s.LSActivateForceCheat(2);
        s.SkipToLSTurn(Phase.CONTROL);
        s.LSForceDrainAt(forest);
        s.PassForceDrainStartResponses();
        assertTrue(s.DSDecisionAvailable("Choose Force to lose"));
        var top = s.GetTopOfDSReserveDeck();
        assertTrue(s.DSHasCardChoiceAvailable(top));
        s.DSChooseCard(top);
        assertTrue(s.GetDSLostPile().contains(top));
    }

    @Test
    public void KashyyykSacredForestStartOfTurnDrawIsOptional() {
        var s = drawSetup(true, false); int initial = s.GetLSHandCount();
        assertTrue(offered(s, DRAW));
        s.LSPass(); s.PassAllResponses();
        assertEquals(initial, s.GetLSHandCount());
    }

    /** Dark plays Monnok, which makes duplicates in Light's hand lost, with the given number of cards in Light's hand. */
    private VirtualTableScenario monnokPlayed(boolean forest, int cardsInHand) {
        var s = scenario(); s.StartGame();
        if (forest) s.MoveLocationToTable(s.GetLSCard("forest"));
        s.MoveCardsToLSHand(s.GetLSCard("wookiee"), s.GetLSCard("wookiee2"), s.GetLSCard("twin1"), s.GetLSCard("twin2"));
        s.MoveCardsToDSHand(s.GetDSCard("monnok"));
        s.SkipToDSTurn(Phase.CONTROL);
        int filler = 1;
        while (s.GetLSHandCount() < cardsInHand) s.MoveCardsToLSHand(s.GetLSFiller(filler++));
        assertEquals(cardsInHand, s.GetLSHandCount());
        s.EnsureDSForcePile(4);
        s.SkipToPhase(Phase.DEPLOY);
        s.DSPlayCard(s.GetDSCard("monnok"), "Reveal opponent's hand");
        for (int i = 0; i < 12; i++) {
            s.PassAllResponses();
            for (String key : List.of("wookiee", "wookiee2", "twin1", "twin2")) {
                if (s.LSHasCardChoiceAvailable(s.GetLSCard(key))) {
                    s.LSChooseCard(s.GetLSCard(key));
                    break;
                }
            }
            if (s.DSDecisionAvailable("hand")) s.DSDismissRevealedCards();
        }
        return s;
    }

    @Test
    public void KashyyykSacredForestMakesWookieesImmuneToMonnokWhileOpponentHasFewerThanThirteenCardsInHand() {
        var without = monnokPlayed(false, 12);
        assertTrue(without.GetLSLostPile().contains(without.GetLSCard("wookiee")));
        var with = monnokPlayed(true, 12);
        assertTrue(with.GetLSHand().containsAll(List.of(with.GetLSCard("wookiee"), with.GetLSCard("wookiee2"))));
        assertTrue(with.GetLSLostPile().containsAll(List.of(with.GetLSCard("twin1"), with.GetLSCard("twin2"))));
        var thirteen = monnokPlayed(true, 13);
        assertTrue(thirteen.GetLSLostPile().contains(thirteen.GetLSCard("wookiee")));
    }
}
