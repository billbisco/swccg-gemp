package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_124_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("tt6", "14_124");
                    put("other", "1_293");
                    put("oom9", "14_83");
                    put("infantry", "14_71");
                    put("aat", "14_121");
                    put("stap", "14_123");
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
    public void TT6StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("tt6").getBlueprint();

        assertEquals("TT-6", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.MTT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.VEHICLE);
            add(Icon.PILOT);
            add(Icon.PRESENCE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
    }

    @Test
    public void TT6HasRoomForSevenPassengersAndPermanentPilot() {
        var scn = GetScenario();
        var tt6 = scn.GetDSCard("tt6");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, tt6);
        assertEquals(7, scn.GetPassengerCapacity(tt6));
        assertEquals(2, scn.GetPower(tt6)); // an unpiloted vehicle has no power
    }

    @Test
    public void TT6DeploysBattleDroidLeaderToSameSiteFromReserveDeckOncePerTurn() {
        var scn = GetScenario();
        //test1: only a battle droid that is a leader
        //test2: to the same site, once this turn
        //test3: again next turn
        var tt6 = scn.GetDSCard("tt6");
        var other = scn.GetDSCard("other");
        var oom9 = scn.GetDSCard("oom9");
        var infantry = scn.GetDSCard("infantry");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(other);
        scn.MoveCardsToLocation(dsLocation, tt6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(6);
        scn.MoveCardsToTopOfDSReserveDeck(oom9, infantry);
        scn.DSUseCardAction(tt6);
        assertEquals(1, scn.DSGetSelectableCount()); //test1
        scn.DSChooseCard(oom9);
        assertFalse(scn.DSHasCardChoiceAvailable(other));
        scn.DSChooseCard(dsLocation);
        scn.PassAllResponses();
        assertAtLocation(dsLocation, oom9); //test2
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(tt6));
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(tt6)); //test3
    }

    @Test
    public void TT6IsImmuneToAttritionLessThanThreeOrFiveIfYourAATOrSTAPPresent() {
        var scn = GetScenario();
        //test1: less than 3 alone, also with one at another site
        //test2: less than 5 with an AAT
        //test3: less than 5 with a STAP
        var tt6 = scn.GetDSCard("tt6");
        var aat = scn.GetDSCard("aat");
        var stap = scn.GetDSCard("stap");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, tt6);
        scn.MoveCardsToLocation(lsLocation, aat, stap);
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), tt6), scn.epsilon); //test1
        scn.MoveCardsToLocation(dsLocation, aat);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), tt6), scn.epsilon); //test2
        scn.MoveCardsToLocation(lsLocation, aat);
        scn.MoveCardsToLocation(dsLocation, stap);
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), tt6), scn.epsilon); //test3
    }
}
