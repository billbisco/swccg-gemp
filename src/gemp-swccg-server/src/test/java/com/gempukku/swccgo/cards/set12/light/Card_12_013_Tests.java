package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_12_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mace", "12_13");
                    put("chamber", "12_76");
                    put("amidala", "14_25");
                    put("amidala2", "12_22");
                }},
                new HashMap<>() {{
                    put("maul", "11_54");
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
    public void MaceWinduStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("mace").getBlueprint();

        assertEquals("Mace Windu", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{ add(Persona.MACE); }});
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.JEDI_MASTER);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_COUNCIL_MEMBER);
        }});
    }

    private int ForceUsedToDeployTo(boolean toChamber) {
        var scn = GetScenario();
        var mace = scn.GetLSCard("mace");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        scn.MoveCardsToLSHand(mace);
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(mace, toChamber ? scn.GetLSCard("chamber") : scn.GetDSStartingLocation());
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void MaceWinduDeploysPlusThreeExceptToJediCouncilChamber() {
        assertEquals(6, ForceUsedToDeployTo(true));
        assertEquals(6 + 3, ForceUsedToDeployTo(false));
    }

    @Test
    public void MaceWinduIsImmuneToAttritionOnlyAtJediCouncilChamber() {
        var scn = GetScenario();
        var mace = scn.GetLSCard("mace");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        scn.MoveCardsToLocation(scn.GetLSCard("chamber"), mace);
        assertTrue(scn.IsImmuneToAttrition(mace));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), mace);
        assertFalse(scn.IsImmuneToAttrition(mace));
    }

    private VirtualTableScenario LSControlPhase(boolean maceAtChamber, boolean amidalaAtBattleground, boolean maul) {
        var scn = GetScenario();
        var chamber = scn.GetLSCard("chamber");
        var battleground = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(maceAtChamber ? chamber : scn.GetLSStartingLocation(), scn.GetLSCard("mace"));
        scn.MoveCardsToLocation(amidalaAtBattleground ? battleground : chamber, scn.GetLSCard("amidala"));
        if (maul)
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("maul"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        return scn;
    }

    @Test
    public void MaceWinduMakesOpponentLoseTwoForceOnceDuringYourControlPhase() {
        var scn = LSControlPhase(true, true, false);
        var mace = scn.GetLSCard("mace");
        int lost = scn.GetDSLostPileCount();
        scn.LSUseCardAction(mace);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetDSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(mace));
    }

    @Test
    public void MaceWinduNeedsJediCouncilChamberAmidalaAtBattlegroundSiteAndNoMaul() {
        //test1: Mace elsewhere; test2: Amidala not at a battleground; test3: Maul on table
        assertFalse(LSOffered(LSControlPhase(false, true, false))); //test1
        assertFalse(LSOffered(LSControlPhase(true, false, false))); //test2
        assertFalse(LSOffered(LSControlPhase(true, true, true))); //test3
    }

    private boolean LSOffered(VirtualTableScenario scn) {
        return scn.LSCardActionAvailable(scn.GetLSCard("mace"));
    }
}
