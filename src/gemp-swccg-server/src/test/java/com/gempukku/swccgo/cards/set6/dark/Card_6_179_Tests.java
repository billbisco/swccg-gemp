package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_6_179_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("beru", "1_2");
                    put("pops", "1_23");
                }},
                new HashMap<>() {{
                    put("detonator", "6_179");
                    put("ig88", "109_11");
                    put("fett", "5_91");
                    put("greedo", "2_89");
                    put("vader", "1_168");
                    put("bounty", "5_113");
                    put("prison", "1_284");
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
    public void ThermalDetonatorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("detonator").getBlueprint();

        assertEquals("Thermal Detonator", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ThermalDetonatorDeploysOnBountyHunterForThreeForce() {
        var scn = GetScenario();
        var detonator = scn.GetDSCard("detonator");
        var fett = scn.GetDSCard("fett");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, fett, vader);
        scn.MoveCardsToDSHand(detonator);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(detonator);
        assertTrue(scn.DSHasCardChoiceNotAvailable(vader));
        scn.DSChooseCard(fett);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(fett, detonator));
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    /** What Dark Side retrieves when IG-88 seizes Luke, who has a Bounty on him, and delivers him to a prison. */
    private int BountyRetrieval(boolean armed) {
        var scn = GetScenario();
        var detonator = scn.GetDSCard("detonator");
        var ig88 = scn.GetDSCard("ig88");
        var bounty = scn.GetDSCard("bounty");
        var prison = scn.GetDSCard("prison");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveLocationToTable(prison);
        scn.MoveCardsToLocation(prison, ig88, luke);
        if (armed) scn.AttachCardsTo(ig88, detonator);
        scn.AttachCardsTo(luke, bounty);
        scn.DSStartBattleAndSkipToWeaponsSegment(prison);
        scn.PrepareDSDestiny(7);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(ig88, "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        scn.DSChoose("Seize");
        scn.PassAllResponses();
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFillerRange(12).toArray(new PhysicalCardImpl[0]));
        int lost = scn.GetDSLostPileCount();
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(ig88, "Deliver captive to prison");
        scn.PassAllResponses();
        return lost - scn.GetDSLostPileCount();
    }

    @Test
    public void ThermalDetonatorAddsThreeToForceRetrievedForBounty() {
        assertEquals(BountyRetrieval(false) + 3, BountyRetrieval(true));
    }

    @Test
    public void ThermalDetonatorDetonatesAndLosesCardsWithDrawnDestinyNumbersAtSameSite() {
        var scn = GetScenario();
        var detonator = scn.GetDSCard("detonator");
        var fett = scn.GetDSCard("fett");
        var greedo = scn.GetDSCard("greedo");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");
        var beru = scn.GetLSCard("beru");
        var pops = scn.GetLSCard("pops");
        var site = scn.GetDSStartingLocation();
        var elsewhere = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, fett, greedo, vader, luke, beru);
        scn.MoveCardsToLocation(elsewhere, pops);
        scn.AttachCardsTo(fett, detonator);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(2);
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(detonator);
        scn.PassAllResponses();
        scn.DSChooseCard(greedo);
        scn.PassAllResponses();
        // Greedo, Beru Lars and Pops are destiny 2, the others destiny 1
        assertInZone(Zone.LOST_PILE, greedo, beru, detonator);
        assertAtLocation(site, fett, vader, luke);
        assertAtLocation(elsewhere, pops);
    }
}
