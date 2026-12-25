package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Anakin Skywalker */
public class Card_213_049_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "213_49");
                    put("conflict", "9_34");
                    put("leia", "8_8");
                    put("luke", "4_1");
                    put("jedi", "9_24");
                    put("oldluke", "1_19");
                }},
                new HashMap<>() {{
                    put("guard", "1_194");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AnakinSkywalkerVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Anakin Skywalker", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AnakinSkywalkerVTakesEndorLeiaOrDagobahLukeIntoHandInAnyMovePhaseWithIFeelTheConflict() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToBottomOfOwnReserveDeck(scn.GetLSCard("leia"), scn.GetLSCard("luke"), scn.GetLSCard("oldluke"), scn.GetLSCard("jedi"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("conflict"));
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSPass();
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("leia"), scn.GetLSCard("luke"), scn.GetLSCard("oldluke"), scn.GetLSCard("jedi"));
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("leia"));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("card")));
    }

    /** This Luke battles Vader and a stormtrooper; Light Side may play the Interrupt in the weapons segment. */
    private VirtualTableScenario GetBattle(String luke) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(luke), scn.GetDSCard("guard"), scn.GetDSCard("vader"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void AnakinSkywalkerVAddsDestinyToAttritionInBattleWithDeathStarIILuke() {
        var scn = GetBattle("jedi");
        scn.LSPlayCard(scn.GetLSCard("card"), "attrition");
        scn.PassAllResponses();
        assertEquals(1, scn.game().getModifiersQuerying().getNumDestinyDrawsToAttritionOnly(scn.game().getGameState(), scn.LS, false, false));
        assertFalse(GetBattle("oldluke").LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void AnakinSkywalkerVCancelsGameTextOfCharacterOfAbilityLessThanFour() {
        var scn = GetBattle("jedi");
        scn.LSPlayCard(scn.GetLSCard("card"), "game text");
        if (scn.LSDecisionAvailable("Choose character"))
            scn.LSChooseCard(scn.GetDSCard("guard"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("guard").isGameTextCanceled());
        assertFalse(scn.GetDSCard("vader").isGameTextCanceled());
    }
}
