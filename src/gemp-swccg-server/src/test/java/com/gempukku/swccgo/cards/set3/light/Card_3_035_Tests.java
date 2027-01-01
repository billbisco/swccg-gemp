package com.gempukku.swccgo.cards.set3.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("effect", "3_35");
                    put("warroom", "1_139");
                    put("echo", "3_57");
                    put("hoth", "3_55");
                    put("generators", "3_61");
                    put("cannon", "3_78");
                    put("transport", "3_65");
                    put("away", "3_65");
                }},
                new HashMap<>() {{
                    put("deathstarroom", "1_287");
                    put("destroyer", "1_302");
                    put("victory", "2_155");
                }},
                10, 10,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void EvacuationControlStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("effect").getBlueprint();

        assertEquals("Evacuation Control", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("'Give the evacuation code signal...and get to your transports!'", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
    }

    private VirtualTableScenario controlAtEchoBase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hoth"));
        scn.MoveLocationToTable(scn.GetLSCard("echo"));
        scn.MoveLocationToTable(scn.GetLSCard("generators"));
        scn.AttachCardsTo(scn.GetLSCard("echo"), scn.GetLSCard("effect"));
        scn.MoveCardsToLocation(scn.GetLSCard("hoth"), scn.GetLSCard("transport"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("away"));
        return scn;
    }

    @Test
    public void EvacuationControlDeploysOnlyOnYourWarRoom() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("warroom"));
        scn.MoveLocationToTable(scn.GetDSCard("deathstarroom"));
        scn.MoveCardsToLSHand(scn.GetLSCard("effect"));
        scn.SkipToLSTurn(Phase.DEPLOY);

        scn.LSDeployCard(scn.GetLSCard("effect"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("deathstarroom")));
        scn.LSChooseCard(scn.GetLSCard("warroom"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("warroom"), scn.GetLSCard("effect")));
    }

    @Test
    public void EvacuationControlAddsHyperspeedAndImmunityToTransportsAtSamePlanetOnly() {
        var scn = controlAtEchoBase();
        assertEquals(6, scn.GetHyperspeed(scn.GetLSCard("transport")));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("transport")), scn.epsilon);
        assertEquals(4, scn.GetHyperspeed(scn.GetLSCard("away")));
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("away")), scn.epsilon);
    }

    @Test
    public void EvacuationControlLetsTransportsAtSamePlanetMoveForFree() {
        var scn = controlAtEchoBase();
        var transport = scn.GetLSCard("transport");
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(transport, "hyperspeed");
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), transport);
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void EvacuationControlFiresPlanetDefenderIonCannonOncePerMovePhase() {
        var scn = controlAtEchoBase();
        var effect = scn.GetLSCard("effect");
        var destroyer = scn.GetDSCard("destroyer");
        scn.AttachCardsTo(scn.GetLSCard("generators"), scn.GetLSCard("cannon"));
        scn.MoveCardsToLocation(scn.GetLSCard("hoth"), destroyer, scn.GetDSCard("victory"));
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(effect));
        scn.SkipToPhase(Phase.MOVE);
        assertEquals(8, scn.GetPower(destroyer));

        scn.PrepareLSDestiny(4);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(effect, "Fire Planet Defender Ion Cannon");
        scn.LSChooseCard(scn.GetLSCard("cannon"));
        scn.LSChooseCard(destroyer);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertEquals(0, scn.GetPower(destroyer));
        assertEquals(0, scn.GetHyperspeed(destroyer));

        scn.DSPass();
        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertFalse(scn.LSCardActionAvailable(effect));
    }
}
