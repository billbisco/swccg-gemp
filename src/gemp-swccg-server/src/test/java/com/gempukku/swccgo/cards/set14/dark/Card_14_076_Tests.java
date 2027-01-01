package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_076_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alter", "1_71");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("dofine", "14_76");
                    put("flagship", "14_114");
                    put("destroyer", "1_302");
                    put("tie", "1_303");
                    put("activate", "14_93");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CaptainDaultayDofineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("dofine").getBlueprint();

        assertEquals("Captain Daultay Dofine", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(Species.NEIMOIDIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.DOFINE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
            add(Icon.REPUBLIC);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CAPTAIN);
        }});
    }

    private float ImmuneToAttritionLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void CaptainDaultayDofineAddsThreeToPowerOfCapitalStarshipHePilots() {
        var scn = GetScenario();
        var dofine = scn.GetDSCard("dofine");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), destroyer);
        scn.BoardAsPilot(destroyer, dofine);
        assertEquals(destroyer.getBlueprint().getPower().intValue() + 3, scn.GetPower(destroyer));
    }

    @Test
    public void CaptainDaultayDofineDoesNotAddToPowerOfStarfighterHePilots() {
        var scn = GetScenario();
        var dofine = scn.GetDSCard("dofine");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), tie);
        scn.BoardAsPilot(tie, dofine);
        assertEquals(tie.getBlueprint().getPower().intValue(), scn.GetPower(tie));
    }

    @Test
    public void CaptainDaultayDofineTakesActivateTheDroidsIntoHandOncePerGame() {
        var scn = GetScenario();
        //test1: taken into hand
        //test2: only once, also on a later turn
        var dofine = scn.GetDSCard("dofine");
        var activate = scn.GetDSCard("activate");

        scn.StartGame();
        scn.MoveCardsToBottomOfDSReserveDeck(activate);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), dofine);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(dofine, "Take card into hand from Reserve Deck");
        scn.DSChooseCard(activate);
        scn.PassAllResponses();
        assertInHand(activate); //test1
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(dofine)); //test2
    }

    @Test
    public void CaptainDaultayDofineMakesBlockadeFlagshipImmuneToAttritionLessThanFiveWhileAboard() {
        var scn = GetScenario();
        var dofine = scn.GetDSCard("dofine");
        var flagship = scn.GetDSCard("flagship");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), flagship);
        scn.BoardAsPilot(flagship, dofine);
        assertEquals(5, ImmuneToAttritionLessThan(scn, flagship), scn.epsilon);
    }

    @Test
    public void CaptainDaultayDofineDoesNotMakeBlockadeFlagshipImmuneToAttritionWhileNotAboard() {
        var scn = GetScenario();
        var dofine = scn.GetDSCard("dofine");
        var flagship = scn.GetDSCard("flagship");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), flagship);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), dofine);
        assertEquals(0, ImmuneToAttritionLessThan(scn, flagship), scn.epsilon);
    }

    @Test
    public void CaptainDaultayDofineDoesNotMakeAnotherStarshipImmuneToAttrition() {
        var scn = GetScenario();
        var dofine = scn.GetDSCard("dofine");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), destroyer);
        scn.BoardAsPilot(destroyer, dofine);
        assertEquals(0, ImmuneToAttritionLessThan(scn, destroyer), scn.epsilon);
    }

    /** Light Side may play Alter with Activate The Droids on Blockade Flagship. Dofine is aboard or at a site. */
    private boolean AlterAvailable(VirtualTableScenario scn, boolean aboard) {
        var flagship = scn.GetDSCard("flagship");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), flagship);
        scn.AttachCardsTo(flagship, scn.GetDSCard("activate"));
        if (aboard) {
            scn.BoardAsPilot(flagship, scn.GetDSCard("dofine"));
        }
        else {
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("dofine"));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        return scn.LSCardPlayAvailable(scn.GetLSCard("alter"));
    }

    @Test
    public void CaptainDaultayDofineMakesActivateTheDroidsImmuneToAlterWhileAboardBlockadeFlagship() {
        var scn = GetScenario();

        assertFalse(AlterAvailable(scn, true));
    }

    @Test
    public void CaptainDaultayDofineDoesNotMakeActivateTheDroidsImmuneToAlterWhileNotAboard() {
        var scn = GetScenario();

        assertTrue(AlterAvailable(scn, false));
    }
}
