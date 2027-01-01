package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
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

/** Rogue 2 */
public class Card_3_067_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_67"); // Rogue 2
                    put("zev", "3_27"); // Zev Senesca
                    put("pilot", "1_27"); // Rebel Pilot
                    put("seeker", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Rogue2StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Rogue 2", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getLandspeed(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
            add(Keyword.SNOWSPEEDER);
            add(Keyword.ROGUE_SQUADRON);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.ROGUE2);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.T_47);
        }});
    }

    @Test
    public void Rogue2ImmuneToAttritionLessThanThreeOnlyWithZevPiloting() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("pilot"));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("zev"));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("pilot"), scn.GetLSCard("zev")));
    }

    /** Rogue 2's crew forms a search party for a missing Rebel at Marketplace, alone or with a trooper who is not aboard. */
    private VirtualTableScenario GetSearch(boolean crewSearches, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(1), scn.GetLSCard("card"), scn.GetLSCard("seeker"));
        scn.MakeCardGoMissing(scn.GetLSFiller(1));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("zev"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "Form search party");
        scn.LSChooseCard(crewSearches ? scn.GetLSCard("zev") : scn.GetLSCard("seeker"));
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        return scn;
    }

    @Test
    public void Rogue2AddsTwoToSearchPartyDestinyWhenAllPilotsAreInParty() {
        var scn = GetSearch(true, 4);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Add 2 to search party destiny");
        scn.PassAllResponses();
        assertFalse(scn.GetLSFiller(1).isMissing());
    }

    @Test
    public void Rogue2SearchPartyDestinyUnchangedWhenDeclined() {
        var scn = GetSearch(true, 4);
        scn.PassAllResponses();
        assertTrue(scn.GetLSFiller(1).isMissing());
    }

    @Test
    public void Rogue2MayNotAddToSearchPartyDestinyWhenPilotIsNotInParty() {
        var scn = GetSearch(false, 4);
        assertFalse(scn.ActionAvailable(scn.LS, scn.GetLSCard("card"), "Add 2 to search party destiny"));
    }
}
