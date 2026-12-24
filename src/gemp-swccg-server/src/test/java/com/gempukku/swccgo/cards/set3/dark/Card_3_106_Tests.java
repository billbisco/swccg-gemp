package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Imperial Domination */
public class Card_3_106_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("imperialDomination", "3_106");
                    put("storm", "1_194"); // Stormtrooper
                }},
                20, 20,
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
    public void ImperialDominationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("imperialDomination").getBlueprint();
        
        assertEquals("Imperial Domination", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    private float GetForceGenerationHere(VirtualTableScenario scn) {
        var dstart = scn.GetDSStartingLocation();
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), dstart, scn.LS);
    }

    @Test
    public void ImperialDominationDeploysOnALocation() {
        var scn = GetScenario();
        var imperialDomination = scn.GetDSCard("imperialDomination");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(imperialDomination);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(imperialDomination);
        scn.DSChooseCard(dstart);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(dstart, imperialDomination));
    }

    @Test
    public void ImperialDominationOpponentGeneratesNoForceHereOnNextTurnIfYouControlButDoNotForceDrain() {
        var scn = GetScenario();
        //test1: during your turn opponent still would
        //test2: opponent's next turn
        //test3: only that turn
        var imperialDomination = scn.GetDSCard("imperialDomination");
        var storm = scn.GetDSCard("storm");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(dstart, imperialDomination);
        scn.MoveCardsToLocation(dstart, storm);
        float before = GetForceGenerationHere(scn);
        assertTrue(before > 0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(before, GetForceGenerationHere(scn), scn.epsilon); //test1
        scn.SkipToLSTurn(Phase.ACTIVATE);
        assertEquals(0, GetForceGenerationHere(scn), scn.epsilon); //test2
        scn.MoveCardsToDSHand(storm);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        assertEquals(before, GetForceGenerationHere(scn), scn.epsilon); //test3
    }

    @Test
    public void ImperialDominationOpponentGeneratesForceIfYouForceDrainHere() {
        var scn = GetScenario();
        var imperialDomination = scn.GetDSCard("imperialDomination");
        var storm = scn.GetDSCard("storm");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(dstart, imperialDomination);
        scn.MoveCardsToLocation(dstart, storm);
        float before = GetForceGenerationHere(scn);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(dstart);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.ACTIVATE);
        assertEquals(before, GetForceGenerationHere(scn), scn.epsilon);
    }

    @Test
    public void ImperialDominationOpponentGeneratesForceIfYouDoNotControlTheLocation() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var imperialDomination = scn.GetDSCard("imperialDomination");
        var storm = scn.GetDSCard("storm");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(dstart, imperialDomination);
        scn.MoveCardsToLocation(dstart, storm, trooper);
        float before = GetForceGenerationHere(scn);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        assertEquals(before, GetForceGenerationHere(scn), scn.epsilon);
    }
}
