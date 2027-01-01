package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/** I'm With You Too */
public class Card_9_035_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_35"); // I'm With You Too
                    put("luke", "1_19"); // Luke Skywalker
                    put("han", "1_11"); // Han Solo
                    put("chewie", "2_3"); // Chewbacca
                    put("leia", "1_17"); // Leia Organa
                    put("one", "8_41"); // That's One
                    put("count", "8_37"); // Count Me In
                    put("cocky", "1_76"); // Don't Get Cocky
                    put("obi", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ImWithYouTooStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("I'm With You Too", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(7, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private VirtualTableScenario GetDeployPhase(String... effects) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetLSCard("chewie"), scn.GetLSCard("han"));
        for (String name : effects)
            scn.AttachCardsTo(scn.GetLSCard(name.equals("one") ? "chewie" : "leia"), scn.GetLSCard(name));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void ImWithYouTooDeploysOnLukeForFreeIfThatsOneAndCountMeInAreOnTable() {
        var scn = GetDeployPhase("one", "count");
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("leia"), scn.GetLSCard("chewie"), scn.GetLSCard("han")));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("card")));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void ImWithYouTooRequiresBothOtherEffects() {
        var scn = GetDeployPhase("one");
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
        scn = GetDeployPhase("count");
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }

    /** Your battle phase: Luke, who has the Effect if wanted, and the given characters battle Vader. */
    private VirtualTableScenario GetBattle(boolean withEffect, String... companions) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        for (String name : companions)
            scn.MoveCardsToLocation(site, scn.GetLSCard(name));
        if (withEffect)
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("cocky"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.PrepareLSDestiny(3);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void ImWithYouTooMayDoubleTotalBattleDestinyOncePerBattle() {
        var scn = GetBattle(true, "han", "chewie", "leia");
        scn.LSUseCardAction(scn.GetLSCard("card"), "Double");
        scn.PassAllResponses();
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Double"));
        scn.LSPass();
        scn.SkipToDamageSegment(true);
        FinishDestinyDraws(scn);
        assertEquals(6, scn.GetLSTotalDestiny());
    }

    @Test
    public void ImWithYouTooDoesNotDoubleWhenNotUsed() {
        var scn = GetBattle(true, "han", "chewie", "leia");
        scn.SkipToDamageSegment(true);
        FinishDestinyDraws(scn);
        assertEquals(3, scn.GetLSTotalDestiny());
    }

    @Test
    public void ImWithYouTooMayNotDoubleWhenOneOfTheFourIsMissing() {
        for (String[] companions : new String[][] {{"han", "chewie"}, {"han", "leia"}, {"chewie", "leia"}}) {
            var scn = GetBattle(true, companions);
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Double"));
            assertNotEquals(Float.MAX_VALUE, GetImmunity(scn, "luke"), scn.epsilon);
        }
    }

    private float GetImmunity(VirtualTableScenario scn, String name) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard(name));
    }

    @Test
    public void ImWithYouTooMakesTheFourButNobodyElseImmuneToAttritionInSameBattle() {
        var scn = GetBattle(true, "han", "chewie", "leia", "obi");
        for (String name : new String[] {"luke", "han", "chewie", "leia"})
            assertEquals(Float.MAX_VALUE, GetImmunity(scn, name), scn.epsilon);
        assertEquals(5, GetImmunity(scn, "obi"), scn.epsilon);
    }

    private Zone GetZoneOfDontGetCockyAfterPlaying(boolean withEffect) {
        var scn = GetBattle(withEffect, "han");
        scn.LSPlayCard(scn.GetLSCard("cocky"));
        scn.PassAllResponses();
        return scn.GetLSCard("cocky").getZone();
    }

    @Test
    public void ImWithYouTooMakesDontGetCockyAUsedInterrupt() {
        assertEquals(Zone.TOP_OF_USED_PILE, GetZoneOfDontGetCockyAfterPlaying(true));
        assertEquals(Zone.TOP_OF_LOST_PILE, GetZoneOfDontGetCockyAfterPlaying(false));
    }

    /** Han does not use his game text on your battle destiny, and Vader draws none. */
    private void FinishDestinyDraws(VirtualTableScenario scn) {
        scn.PassAllResponses();
        scn.DSChooseNo();
        scn.PassAllResponses();
    }
}
