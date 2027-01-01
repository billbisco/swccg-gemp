package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_3_097_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("cards1", "1_28");
                    put("cards2", "1_28");
                    put("cards3", "1_28");
                    put("cards4", "1_28");
                    put("cards5", "1_28");
                    put("threepio", "1_5");
                }},
                new HashMap<>() {{
                    put("antennae", "3_97");
                    put("probe", "3_90");
                    put("r1", "1_192");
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
    public void ProbeAntennaeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("antennae").getBlueprint();

        assertEquals("Probe Antennae", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("A probe droid encodes and scrambles messages before using its telescoping antennae to transmit information through hyperspace.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
    }

    private VirtualTableScenario deployOn(String droid, int cost) {
        var scn = GetScenario();
        var antennae = scn.GetDSCard("antennae");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(antennae);
        scn.MoveCardsToLSHand(scn.GetLSCard("cards1"), scn.GetLSCard("cards2"), scn.GetLSCard("cards3"), scn.GetLSCard("cards4"), scn.GetLSCard("cards5"));
        scn.MoveCardsToLocation(site, scn.GetDSCard(droid), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("threepio"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(antennae);
        System.out.println("NOIF 3 "+(scn.DSDecisionAvailable("Choose where to deploy")));
        if(scn.DSDecisionAvailable("Choose where to deploy")) {
            assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("trooper"), scn.GetLSCard("threepio")));
            scn.DSChooseCard(scn.GetDSCard(droid));
        }
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard(droid), antennae));
        assertEquals(force - cost, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void ProbeAntennaeDeploysFreeOnProbeDroidAndAddsTwoToX() {
        var scn = deployOn("probe", 0);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("antennae")));
        int icons = scn.GetLSIconsOnLocation(scn.GetLSStartingLocation());
        scn.DSUseCardAction(scn.GetDSCard("probe"));
        scn.PassAllResponses();
        assertEquals(icons + 2, scn.DSGetBPChoices().size());
    }

    @Test
    public void ProbeAntennaeDeploysForOneForceOnOtherDroidWhichMayPeekAtOneCardOncePerControlPhase() {
        var scn = deployOn("r1", 1);
        var antennae = scn.GetDSCard("antennae");
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(antennae, "Peek");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetBPChoices().size());
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(antennae));
    }

    @Test
    public void ProbeAntennaeDoesNotPeekAtSiteYouDoNotControl() {
        var scn = deployOn("r1", 1);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("antennae")));
    }
}
