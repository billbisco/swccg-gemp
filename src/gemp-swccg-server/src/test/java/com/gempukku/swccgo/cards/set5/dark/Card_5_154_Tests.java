package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_154_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("vane", "5_30");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("sliding", "5_154");
                    put("darkvane", "5_127");
                    put("trooper", "1_194");
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SlipSlidingAwayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sliding").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void SlipSlidingAwayUsesThreeForceToMakeCharacterAtWeatherVaneLost() {
        var scn = GetScenario();
        //test1: either player's Weather Vane and character may be chosen
        //test2: the character is lost for 3 Force, the other stays
        var vane = scn.GetLSCard("vane");
        var luke = scn.GetLSCard("luke");
        var sliding = scn.GetDSCard("sliding");
        var darkvane = scn.GetDSCard("darkvane");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(vane);
        scn.StackCardsOn(vane, luke);
        scn.MoveCardsToDSSideOfTable(darkvane);
        scn.StackCardsOn(darkvane, trooper);
        scn.MoveCardsToDSHand(sliding);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        int force = scn.GetDSForcePileCount();

        scn.DSPlayCard(sliding, "Make character");
        assertTrue(scn.DSHasCardChoicesAvailable(luke, trooper)); //test1
        scn.DSChooseCard(luke);
        scn.PassAllResponses();

        assertInZone(Zone.TOP_OF_LOST_PILE, luke); //test2
        assertTrue(scn.IsStackedOn(darkvane, trooper));
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void SlipSlidingAwayCannotMakeCharacterLostWithoutThreeForceOrACharacterAtWeatherVane() {
        var scn = GetScenario();
        var vane = scn.GetLSCard("vane");
        var luke = scn.GetLSCard("luke");
        var sliding = scn.GetDSCard("sliding");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(vane);
        scn.MoveCardsToDSHand(sliding);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        assertFalse(scn.DSCardPlayAvailable(sliding, "Make character"));

        scn.StackCardsOn(vane, luke);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(sliding, "Make character"));
        scn.DrainDSForcePileTo(2);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.DSCardPlayAvailable(sliding, "Make character"));
    }
}
