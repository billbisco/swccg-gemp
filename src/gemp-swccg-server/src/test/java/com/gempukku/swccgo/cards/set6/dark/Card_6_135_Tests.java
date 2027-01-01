package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_135_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("wittin", "6_135");
                    put("pack", "1_219");
                    put("pack2", "1_219");
                    put("jawa", "1_182");
                    put("camp", "1_292");
                    put("chamber", "6_162");
                }},
                30, 30,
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
    public void WittinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("wittin").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.MALE);
        }});
        assertEquals(Species.JAWA, card.getSpecies());
    }

        private void DeployPack(VirtualTableScenario scn, PhysicalCardImpl pack) {
            scn.DSDeployCard(pack);
            scn.PassAllResponses();
        }

    @Test
    public void WittinDeploysOnlyOnTatooine() {
        var scn = GetScenario();
        var wittin = scn.GetDSCard("wittin");

        scn.StartGame();
        scn.MoveCardsToDSHand(wittin);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSFiller(1));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        scn.DSDeployCard(wittin);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
    }

    @Test
    public void WittinLetsYourJawaPackDeployFreeAndNotUniqueAndDoublesItCumulatively() {
        var scn = GetScenario();
        //test1: Jawa Pack deploys free
        //test2: a doubled Jawa Pack makes your Jawas forfeit +2
        //test3: a second Jawa Pack may deploy and its bonus is cumulative
        //test4: when Wittin leaves, one pack goes to Used Pile and the other gives +1
        var wittin = scn.GetDSCard("wittin");
        var pack = scn.GetDSCard("pack");
        var pack2 = scn.GetDSCard("pack2");
        var jawa = scn.GetDSCard("jawa");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, wittin, jawa);
        scn.MoveCardsToDSHand(pack, pack2);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DrainLSForcePileTo(0);
        int force = scn.GetDSForcePileCount();
        DeployPack(scn, pack);
        assertEquals(force, scn.GetDSForcePileCount()); //test1
        assertEquals(3, scn.GetForfeit(jawa)); //test2
        assertEquals(5, scn.GetForfeit(wittin));
        scn.LSPass();
        DeployPack(scn, pack2);
        assertInZone(Zone.SIDE_OF_TABLE, pack, pack2);
        assertEquals(5, scn.GetForfeit(jawa)); //test3

        scn.MoveCardsToDSHand(wittin);
        scn.LSPass();
        scn.DSPass();
        scn.DSChooseAction("Required response");
        scn.PassAllResponses();
        assertEquals(2, scn.GetForfeit(jawa)); //test4
    }

    @Test
    public void WittinLetsYourJawaPackDeployForSixForceFromEachPlayer() {
        var scn = GetScenario();
        var wittin = scn.GetDSCard("wittin");
        var pack = scn.GetDSCard("pack");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), wittin);
        scn.MoveCardsToDSHand(pack);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(6);
        scn.EnsureLSForcePile(6);
        int dark = scn.GetDSForcePileCount();
        int light = scn.GetLSForcePileCount();
        scn.DSDeployCard(pack);
        scn.DSChooseYes();
        scn.PassAllResponses();

        assertInZone(Zone.SIDE_OF_TABLE, pack);
        assertEquals(dark - 6, scn.GetDSForcePileCount());
        assertEquals(light - 6, scn.GetLSForcePileCount());
    }

    @Test
    public void WittinJawaPackCostsThreeForceFromEachPlayerWithoutWittin() {
        var scn = GetScenario();
        var pack = scn.GetDSCard("pack");
        var jawa = scn.GetDSCard("jawa");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jawa);
        scn.MoveCardsToDSHand(pack);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(3);
        int dark = scn.GetDSForcePileCount();
        int light = scn.GetLSForcePileCount();
        DeployPack(scn, pack);

        assertEquals(dark - 3, scn.GetDSForcePileCount());
        assertEquals(light - 3, scn.GetLSForcePileCount());
        assertEquals(2, scn.GetForfeit(jawa));
    }

    @Test
    public void WittinAddsTwoToPowerOfYourOtherJawasWhileAtAudienceChamberOrJawaCamp() {
        var scn = GetScenario();
        //test1: at another Tatooine site there is no bonus
        //test2: at Audience Chamber, for a Jawa anywhere, not for himself
        //test3: at Jawa Camp
        var wittin = scn.GetDSCard("wittin");
        var jawa = scn.GetDSCard("jawa");
        var camp = scn.GetDSCard("camp");
        var chamber = scn.GetDSCard("chamber");

        scn.StartGame();
        scn.MoveLocationToTable(camp);
        scn.MoveLocationToTable(chamber);
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, wittin, jawa);
        assertEquals(1, scn.GetPower(jawa)); //test1
        scn.MoveCardsToLocation(chamber, wittin);
        assertEquals(3, scn.GetPower(jawa)); //test2
        assertEquals(2, scn.GetPower(wittin));
        scn.MoveCardsToLocation(camp, wittin);
        assertEquals(3, scn.GetPower(jawa)); //test3
    }
}
