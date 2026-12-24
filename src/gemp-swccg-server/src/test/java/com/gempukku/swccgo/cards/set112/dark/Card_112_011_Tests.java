package com.gempukku.swccgo.cards.set112.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Hutt Influence */
public class Card_112_011_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("control", "4_48"); // Control
                    put("projection", "6_56"); // Projection Of A Skywalker
                    put("luke", "1_19"); // Luke Skywalker
                    put("mosEisley", "1_133"); // Tatooine: Mos Eisley
                }},
                new HashMap<>() {{
                    put("card", "112_11"); // Hutt Influence
                    put("defel1", "2_87"); // Defel
                    put("defel2", "2_87"); // Defel
                    put("abyssin", "6_91"); // Abyssin
                    put("evazan", "1_172"); // Dr. Evazan
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HuttInfluenceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Hutt Influence", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side drains at this site with these characters, and Hutt Influence is on table. */
    private VirtualTableScenario GetDrainScenario(boolean onTatooine, String... characters) {
        var scn = GetScenario();
        var site = onTatooine ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        for (var character : characters)
            scn.MoveCardsToLocation(site, scn.GetDSCard(character));
        scn.MoveCardsToLSHand(scn.GetLSCard("control"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        return scn;
    }

    private boolean ControlMayCancelDrain(boolean onTatooine, String... characters) {
        var scn = GetDrainScenario(onTatooine, characters);
        scn.LSExpectDecision("ptional responses");
        return scn.LSCardPlayAvailable(scn.GetLSCard("control"));
    }

    @Test
    public void HuttInfluenceForceDrainWithTwoDifferentAliensMayNotBeCanceled() {
        assertFalse(ControlMayCancelDrain(true, "defel1", "abyssin"));
        assertFalse(ControlMayCancelDrain(true, "defel1", "evazan"));
    }

    @Test
    public void HuttInfluenceForceDrainWithoutTwoDifferentAliensMayBeCanceled() {
        assertTrue(ControlMayCancelDrain(true, "defel1"));
        assertTrue(ControlMayCancelDrain(true, "defel1", "defel2"));
    }

    @Test
    public void HuttInfluenceForceDrainElsewhereThanTatooineMayBeCanceled() {
        assertTrue(ControlMayCancelDrain(false, "defel1", "abyssin"));
    }

    /** Dark Side drains with these characters at Mos Eisley, where Light Side deployed Projection Of A Skywalker. */
    private int GetDrainTotalWithProjection(String... characters) {
        var scn = GetScenario();
        var site = scn.GetLSCard("mosEisley");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        for (var character : characters)
            scn.MoveCardsToLocation(site, scn.GetDSCard(character));
        scn.MoveCardsToLSHand(scn.GetLSCard("projection"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("projection"), "site");
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(site, scn.GetLSCard("projection")));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void HuttInfluenceForceDrainWithTwoDifferentAliensMayNotBeModifiedByOpponent() {
        assertEquals(2 - 1, GetDrainTotalWithProjection("defel1"));
        assertEquals(2, GetDrainTotalWithProjection("defel1", "abyssin"));
    }

    /** Attrition against Dark Side after Light Side draws a 5 for battle destiny. */
    private int GetAttritionAgainstYou(String... characters) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        for (var character : characters)
            scn.MoveCardsToLocation(site, scn.GetDSCard(character));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.PrepareLSDestiny(5);
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(true);
        return scn.GetUnpaidDSAttrition();
    }

    @Test
    public void HuttInfluenceReducesAttritionAgainstYouWithTwoDifferentNonUniqueAliensInBattle() {
        assertEquals(5 - 2, GetAttritionAgainstYou("defel1", "abyssin"));
    }

    @Test
    public void HuttInfluenceDoesNotReduceAttritionWithoutTwoDifferentNonUniqueAliens() {
        assertEquals(5, GetAttritionAgainstYou("defel1", "defel2"));
        assertEquals(5, GetAttritionAgainstYou("defel1", "evazan"));
    }

    @Test
    public void HuttInfluenceDoesNotReduceAttritionAgainstOpponent() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("defel1"), scn.GetDSCard("abyssin"), scn.GetDSCard("evazan"), scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.PrepareDSDestiny(5);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(true);
        assertEquals(5, scn.GetUnpaidLSAttrition());
    }
}
