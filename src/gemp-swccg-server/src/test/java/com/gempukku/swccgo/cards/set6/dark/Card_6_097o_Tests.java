package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Beedo */
public class Card_6_097o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("card", "6_97o");
                    put("rodian", "2_104");
                    put("greedo", "2_89");
                    put("chamber", "6_162");
                    put("trooper", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void BeedoPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Beedo", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.RODIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.BEEDO);
        }});
    }

    @Test
    public void BeedoPrintedReplacesMaleRodianForFreeOrDeploysForThreeForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("greedo"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Deploy"));
        assertEquals(3, scn.GetDeployCost(scn.GetDSCard("card")));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "eplace");
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.DSChooseCard(scn.GetDSCard("greedo"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("greedo")));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void BeedoPrintedAddsTwoToPowerOfYourOtherRodiansButNotHisOwnWhileAtAudienceChamber() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("rodian"), scn.GetDSCard("trooper"));
        int rodian = scn.GetPower(scn.GetDSCard("rodian"));
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("card"));
        assertEquals(rodian + 2, scn.GetPower(scn.GetDSCard("rodian")));
        assertEquals(2, scn.GetPower(scn.GetDSCard("card")));
        assertEquals(1, scn.GetPower(scn.GetDSCard("trooper")));
    }

    /** Greedo 'threatens' Han with destiny 5 + ability 1, which is not more than 6; says whether Han is lost. */
    private boolean IsHanLost(boolean addTwo) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("greedo"), scn.GetLSCard("han"));
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("greedo"));
        scn.DSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        scn.LSChooseNo();
        for (int i = 0; i < 40 && !(scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSCardActionAvailable(scn.GetDSCard("card"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        if (addTwo)
            scn.DSUseCardAction(scn.GetDSCard("card"), "Add 2");
        else
            scn.DSPass();
        scn.PassAllResponses();
        return scn.GetLSLostPile().contains(scn.GetLSCard("han"));
    }

    @Test
    public void BeedoPrintedMayAddTwoToGreedosThreatenDestiny() {
        assertTrue(IsHanLost(true));
        assertFalse(IsHanLost(false));
    }
}
