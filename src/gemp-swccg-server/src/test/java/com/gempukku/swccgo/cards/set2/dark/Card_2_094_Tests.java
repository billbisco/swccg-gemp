package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

public class Card_2_094_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("doikk", "2_7");
                    put("camp", "1_131");
                }},
                new HashMap<>() {{
                    put("lirin", "2_94");
                    put("mor", "2_105");
                    put("stormtrooper", "1_194");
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
    public void LirinCarnStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("lirin").getBlueprint();

        assertEquals("Lirin Car'n", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.BITH, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MERCENARY);
            add(Keyword.MUSICIAN);
        }});
    }

    private VirtualTableScenario Cantina(String...musicians) {
        var scn = GetScenario();
        var lirin = scn.GetDSCard("lirin");
        var camp = scn.GetLSCard("camp");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLocation(site, lirin);
        for (var name : musicians) scn.MoveCardsToLocation(site, name.equals("mor") ? scn.GetDSCard(name) : scn.GetLSCard(name));
        return scn;
    }

    /** What Rebel Trooper (deploy 1) uses to deploy to Lirin's site. */
    private int TrooperDeployCost(String...musicians) {
        var scn = Cantina(musicians);
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(trooper);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(trooper, site);
        assertAtLocation(site, trooper);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void LirinCarnAddsCoverChargeOfOneToDeployForEachOtherMusicianPresent() {
        assertEquals(1, TrooperDeployCost());
        assertEquals(2, TrooperDeployCost("mor"));
        assertEquals(3, TrooperDeployCost("mor", "doikk"));
    }

    @Test
    public void LirinCarnAddsCoverChargeToOwnersCharactersToo() {
        var scn = Cantina("mor");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(stormtrooper);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(stormtrooper, site);
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void LirinCarnAddsCoverChargeToMoveToSameSite() {
        var scn = Cantina("mor");
        var trooper = scn.GetLSCard("trooper");
        var camp = scn.GetLSCard("camp");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(camp, trooper);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(trooper, site);
        scn.PassAllResponses();
        assertAtLocation(site, trooper);
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }
}
