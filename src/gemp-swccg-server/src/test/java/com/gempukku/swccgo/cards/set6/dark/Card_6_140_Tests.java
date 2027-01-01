package com.gempukku.swccgo.cards.set6.dark;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_140_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("pack", "6_140");
                    put("bossk", "4_92");
                    put("fett", "5_91");
                    put("jabba", "6_109");
                    put("trooper", "1_194");
                    put("cantina", "1_290");
                    put("docking", "1_291");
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
    public void JetPackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("pack").getBlueprint();

        assertEquals("Jet Pack", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private boolean DSOffered(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(card);
    }

    private float Landspeed(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getLandspeed(scn.gameState(), card);
    }

    @Test
    public void JetPackUsesThreeForceToDeployOnAlienExceptBobaFettOrJabba() {
        var scn = GetScenario();
        var pack = scn.GetDSCard("pack");
        var bossk = scn.GetDSCard("bossk");
        var fett = scn.GetDSCard("fett");
        var jabba = scn.GetDSCard("jabba");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bossk, fett, jabba, trooper);
        scn.MoveCardsToDSHand(pack);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(3);
        int force = scn.GetDSForcePileCount();
        assertEquals(1, Landspeed(scn, bossk), scn.epsilon);
        scn.DSDeployCard(pack);
        assertTrue(scn.DSHasCardChoicesNotAvailable(fett, jabba, trooper));
        scn.DSChooseCard(bossk);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(bossk, pack));
        assertEquals(force - 3, scn.GetDSForcePileCount());
        assertEquals(3, Landspeed(scn, bossk), scn.epsilon);
    }

    @Test
    public void JetPackMovesItsWearerAsReactToBattleForTwoForce() {
        var scn = GetScenario();
        var pack = scn.GetDSCard("pack");
        var bossk = scn.GetDSCard("bossk");
        var trooper = scn.GetDSCard("trooper");
        var cantina = scn.GetDSCard("cantina");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(site, trooper, luke);
        scn.MoveCardsToLocation(cantina, bossk);
        scn.AttachCardsTo(bossk, pack);
        scn.DSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.LSInitiateBattle(site);
        scn.DSUseCardAction(pack, "react");
        scn.PassAllResponses();
        assertAtLocation(site, bossk);
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertTrue(scn.IsParticipatingInBattle(bossk));
    }

    @Test
    public void JetPackReactRequiresTwoForce() {
        var scn = GetScenario();
        var pack = scn.GetDSCard("pack");
        var bossk = scn.GetDSCard("bossk");
        var trooper = scn.GetDSCard("trooper");
        var cantina = scn.GetDSCard("cantina");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(site, trooper, luke);
        scn.MoveCardsToLocation(cantina, bossk);
        scn.AttachCardsTo(bossk, pack);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DrainDSForcePileTo(1);
        scn.LSInitiateBattle(site);
        assertFalse(DSOffered(scn, pack));
    }
}
