package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_12_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mace", "12_14");
                    put("chamber", "12_76");
                    put("amidala", "14_25");
                }},
                new HashMap<>() {{
                    put("maul", "11_54");
                    put("vader", "1_168");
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
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.MACE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JEDI_MASTER);
            add(Icon.WARRIOR);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.JEDI_COUNCIL_MEMBER);
        }});
    }

    private static final String LOSE_FORCE = "Make opponent lose 2 Force";

    @Test
    public void MaceWinduDeploysPlusThreeExceptToJediCouncilChamber() {
        for (boolean toChamber : new boolean[]{true, false}) {
            var scn = GetScenario();
            var mace = scn.GetLSCard("mace");
            var chamber = scn.GetLSCard("chamber");
            scn.MoveCardsToLSHand(mace);
            scn.StartGame();
            scn.MoveLocationToTable(chamber);
            scn.LSActivateForceCheat(10);
            scn.SkipToLSTurn(Phase.DEPLOY);
            int force = scn.GetLSForcePileCount();
            scn.LSDeployCardAndPassResponses(mace, toChamber ? chamber : scn.GetLSStartingLocation());
            assertEquals(force - (toChamber ? 6 : 9), scn.GetLSForcePileCount());
        }
    }

    @Test
    public void MaceWinduIsImmuneToAttritionOnlyAtJediCouncilChamber() {
        var scn = GetScenario();
        var mace = scn.GetLSCard("mace");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        scn.MoveCardsToLocation(scn.GetLSCard("chamber"), mace);
        assertEquals(Float.MAX_VALUE, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), mace), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), mace);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), mace), scn.epsilon);
    }

    private VirtualTableScenario startedGame(boolean maceAtChamber, String amidalaSite, boolean maulOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        scn.MoveCardsToLocation(maceAtChamber ? scn.GetLSCard("chamber") : scn.GetLSStartingLocation(), scn.GetLSCard("mace"));
        scn.MoveCardsToLocation(amidalaSite.equals("chamber") ? scn.GetLSCard("chamber") : scn.GetDSStartingLocation(), scn.GetLSCard("amidala"));
        if (maulOnTable) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"));
        }
        return scn;
    }

    private VirtualTableScenario lightControlPhase(boolean maceAtChamber, String amidalaSite, boolean maulOnTable) {
        var scn = startedGame(maceAtChamber, amidalaSite, maulOnTable);
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void MaceWinduMakesOpponentLoseTwoForceOnceDuringYourControlPhase() {
        var scn = lightControlPhase(true, "battleground", false);
        var mace = scn.GetLSCard("mace");
        int lost = scn.GetDSLostPileCount();
        scn.LSUseCardAction(mace, LOSE_FORCE);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetDSLostPileCount());
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(mace, LOSE_FORCE));
        scn.LSPass();
        scn.DSPass();
        assertEquals(lost + 2, scn.GetDSLostPileCount());
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }

    @Test
    public void MaceWinduForceLossHappensAtEndOfControlPhaseIfNotUsedBefore() {
        var scn = lightControlPhase(true, "battleground", false);
        int lost = scn.GetDSLostPileCount();
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetDSLostPileCount());
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }

    @Test
    public void MaceWinduForceLossNeedsAmidalaAtBattlegroundSiteMaulNotOnTableAndMaceAtChamber() {
        var amidalaElsewhere = lightControlPhase(true, "chamber", false);
        assertFalse(amidalaElsewhere.LSCardActionAvailable(amidalaElsewhere.GetLSCard("mace"), LOSE_FORCE));
        var maulOnTable = lightControlPhase(true, "battleground", true);
        assertFalse(maulOnTable.LSCardActionAvailable(maulOnTable.GetLSCard("mace"), LOSE_FORCE));
        var maceElsewhere = lightControlPhase(false, "battleground", false);
        assertFalse(maceElsewhere.LSCardActionAvailable(maceElsewhere.GetLSCard("mace"), LOSE_FORCE));
    }

    @Test
    public void MaceWinduCausesNoForceLossDuringOpponentsControlPhase() {
        var scn = startedGame(true, "battleground", false);
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("mace"), LOSE_FORCE));
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertEquals(lost, scn.GetDSLostPileCount());
    }
}
